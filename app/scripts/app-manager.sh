#!/usr/bin/env bash
# 用 sh 執行時（Ubuntu 的 sh 是 dash，不支援 bash 的語法），自動改用 bash 重新執行
if [ -z "${BASH_VERSION:-}" ]; then exec bash "$0" "$@"; fi
# =============================================================================
# app-manager.sh：管理 /opt 底下所有 jar 和對應的 systemd 服務
#
# 放在伺服器的 /opt/app-manager.sh，用 root 執行
# （也可以打 sh /opt/app-manager.sh 或 bash /opt/app-manager.sh，效果一樣）：
#   /opt/app-manager.sh                         進入選單
#   /opt/app-manager.sh status                  只印出總覽
#   /opt/app-manager.sh restart 服務名稱         直接重啟
#   /opt/app-manager.sh help                    列出所有用法
#
# 對應規則：/opt/服務名稱.jar ↔ /etc/systemd/system/服務名稱.service
# 哪些 service 算 app：service 檔的 ExecStart 有 java 或 .jar
# =============================================================================

# ---------- 可以調整的設定 ----------
APP_DIR="/opt"                     # jar 放的資料夾
SERVICE_DIR="/etc/systemd/system"  # service 檔放的資料夾
LOG_DIR="/logs"                    # log 放的資料夾（檔名：服務名稱.log）
STOP_TIMEOUT=30                    # 停止時最多等幾秒，超過就問要不要強制停止
START_TIMEOUT=90                   # 啟動後最多等幾秒讓 port 開始監聽
LOG_LINES=100                      # 看 log 時顯示最後幾行
FAIL_LOG_LINES=20                  # 啟動失敗時顯示最後幾行 log
# -----------------------------------

# 用 UTF-8 處理中文，讓計算字寬正確
export LC_ALL=C.UTF-8

# 顏色（輸出不是終端機時不加顏色）
if [[ -t 1 ]]; then
    C_GREEN=$'\e[32m'; C_RED=$'\e[31m'; C_YELLOW=$'\e[33m'
    C_GRAY=$'\e[90m'; C_BOLD=$'\e[1m'; C_RESET=$'\e[0m'
else
    C_GREEN=''; C_RED=''; C_YELLOW=''; C_GRAY=''; C_BOLD=''; C_RESET=''
fi

# 所有 app 服務名稱（不含 .service），由 load_apps 填入
APPS=()

# =============================================================================
# 共用小工具
# =============================================================================

# 印出訊息
info() { echo "${C_BOLD}▶${C_RESET} $*"; }
ok()   { echo "${C_GREEN}✅ $*${C_RESET}"; }
warn() { echo "${C_YELLOW}⚠ $*${C_RESET}"; }
err()  { echo "${C_RED}❌ $*${C_RESET}"; }

# 問 y/N，輸入 y 或 Y 才回傳成功
confirm() {
    local ans
    read -r -p "$1 (y/N) " ans
    [[ $ans == [yY] ]]
}

# 計算字串在終端機上的寬度（中文字算 2 格）
str_width() {
    local s=$1
    local ascii=${s//[^[:ascii:]]/}
    echo $(( ${#s} * 2 - ${#ascii} ))
}

# 把字串補空白到指定寬度（中文也能對齊）
pad() {
    local s=$1 w=$2 sw
    sw=$(str_width "$s")
    printf '%s%*s' "$s" $(( w > sw ? w - sw : 0 )) ''
}

# 秒數轉成「天 時:分:秒」，例如 1d 02:03:04
format_seconds() {
    local t=$1 d h m s
    d=$(( t / 86400 )); h=$(( t % 86400 / 3600 )); m=$(( t % 3600 / 60 )); s=$(( t % 60 ))
    if (( d > 0 )); then
        printf '%dd %02d:%02d:%02d' "$d" "$h" "$m" "$s"
    else
        printf '%02d:%02d:%02d' "$h" "$m" "$s"
    fi
}

# =============================================================================
# 讀取資料
# =============================================================================

# 找出所有 app 服務：service 檔的 ExecStart 有 java 或 .jar
load_apps() {
    local f name
    APPS=()
    for f in "$SERVICE_DIR"/*.service; do
        [[ -f $f ]] || continue
        if grep -qE '^[[:space:]]*ExecStart=.*(java|\.jar)' "$f"; then
            name=$(basename "$f" .service)
            APPS+=("$name")
        fi
    done
}

# 判斷名稱是不是 app 服務
is_app() {
    local a
    for a in "${APPS[@]}"; do [[ $a == "$1" ]] && return 0; done
    return 1
}

# 讀取服務狀態，結果放在 P_ACTIVE、P_SUB、P_ENABLED、P_PID、P_RELOAD
get_props() {
    local k v
    P_ACTIVE=''; P_SUB=''; P_ENABLED=''; P_PID=0; P_RELOAD=''
    while IFS='=' read -r k v; do
        case $k in
            ActiveState)      P_ACTIVE=$v ;;
            SubState)         P_SUB=$v ;;
            UnitFileState)    P_ENABLED=$v ;;
            MainPID)          P_PID=$v ;;
            NeedDaemonReload) P_RELOAD=$v ;;
        esac
    done < <(systemctl show "$1.service" -p ActiveState -p SubState -p UnitFileState -p MainPID -p NeedDaemonReload)
}

# 服務是否還有程式在跑（執行中、啟動中、停止中都算）
is_running() {
    local state
    state=$(systemctl is-active "$1.service" 2>/dev/null)
    [[ $state == active || $state == activating || $state == deactivating || $state == reloading ]]
}

# 找出某個 PID 正在監聽的 port（多個用逗號分隔）
get_ports() {
    ss -ltnpH 2>/dev/null | grep "pid=$1," | awk '{print $4}' | sed 's/.*://' | sort -un | paste -sd, -
}

# 狀態轉成中文和顏色，結果放在 S_LABEL、S_COLOR
status_label() {
    case "$P_ACTIVE/$P_SUB" in
        active/*)            S_LABEL='執行中'; S_COLOR=$C_GREEN ;;
        activating/auto-restart) S_LABEL='重啟中'; S_COLOR=$C_YELLOW ;;
        activating/*)        S_LABEL='啟動中'; S_COLOR=$C_YELLOW ;;
        deactivating/*)      S_LABEL='停止中'; S_COLOR=$C_YELLOW ;;
        failed/*)            S_LABEL='失敗';   S_COLOR=$C_RED ;;
        *)                   S_LABEL='停止';   S_COLOR=$C_GRAY ;;
    esac
}

# =============================================================================
# 總覽畫面
# =============================================================================

# 系統概況：磁碟、記憶體、負載
show_system() {
    local disk mem load
    disk=$(df -h --output=used,size,pcent "$APP_DIR" | tail -1 | awk '{print $1"/"$2" ("$3")"}')
    mem=$(free -m | awk '/^Mem:/{print "剩 "$7"M/"$2"M"}')
    load=$(cut -d' ' -f1-3 /proc/loadavg)
    echo "磁碟 $disk   記憶體 $mem   負載 $load"
}

# 服務狀態表格
show_table() {
    local i name w_name=4 rss cpu etimes user ports enabled
    for name in "${APPS[@]}"; do (( ${#name} > w_name )) && w_name=${#name}; done

    # 表頭
    echo "${C_BOLD}$(pad '#' 3)$(pad '名稱' $((w_name + 2)))$(pad '狀態' 8)$(pad '開機' 6)$(pad 'PID' 9)$(pad '執行時間' 13)$(pad '記憶體' 8)$(pad 'CPU' 7)$(pad 'port' 12)帳號${C_RESET}"

    for i in "${!APPS[@]}"; do
        name=${APPS[$i]}
        get_props "$name"
        status_label

        case $P_ENABLED in
            enabled) enabled='是' ;;
            disabled) enabled='否' ;;
            *) enabled='-' ;;
        esac

        if (( P_PID > 0 )) && read -r rss cpu etimes user < <(ps -o rss=,pcpu=,etimes=,user= -p "$P_PID" 2>/dev/null); then
            rss="$(( rss / 1024 ))M"
            cpu="$cpu%"
            etimes=$(format_seconds "$etimes")
            ports=$(get_ports "$P_PID"); ports=${ports:--}
        else
            P_PID='-'; rss='-'; cpu='-'; etimes='-'; ports='-'; user='-'
        fi

        printf '%s%s%s%s%s%s%s%s%s%s\n' \
            "$(pad "$((i + 1))" 3)" "$(pad "$name" $((w_name + 2)))" \
            "$S_COLOR$(pad "$S_LABEL" 8)$C_RESET" "$(pad "$enabled" 6)" \
            "$(pad "$P_PID" 9)" "$(pad "$etimes" 13)" "$(pad "$rss" 8)" \
            "$(pad "$cpu" 7)" "$(pad "$ports" 12)" "$user"
    done
}

# 對照清單：有 jar 沒 service、有 service 沒 jar
show_mismatch() {
    local f name no_service=() no_jar=()
    for f in "$APP_DIR"/*.jar; do
        [[ -f $f ]] || continue
        name=$(basename "$f" .jar)
        [[ -f $SERVICE_DIR/$name.service ]] || no_service+=("$name.jar")
    done
    for name in "${APPS[@]}"; do
        [[ -f $APP_DIR/$name.jar ]] || no_jar+=("$name")
    done

    if (( ${#no_jar[@]} > 0 )); then
        warn "有 service 沒 jar：$(IFS='、'; echo "${no_jar[*]}")"
    else
        echo "${C_GREEN}✔${C_RESET} 有 service 沒 jar：無"
    fi
    if (( ${#no_service[@]} > 0 )); then
        warn "有 jar 沒 service：$(IFS='、'; echo "${no_service[*]}")"
    else
        echo "${C_GREEN}✔${C_RESET} 有 jar 沒 service：無"
    fi
}

# 野生 java 程式：不是 systemd 服務管理的 java（通常是有人手動 java -jar 跑起來的）
show_wild_java() {
    local pid found=0
    for pid in $(pgrep -x java); do
        # 由 systemd 服務啟動的程式，cgroup 會在 system.slice/xxx.service 底下
        grep -qE 'system\.slice/[^/]+\.service' "/proc/$pid/cgroup" 2>/dev/null && continue
        if (( found == 0 )); then
            warn "野生 java 程式（不是 systemd 管理的）："
            found=1
        fi
        echo "   PID $pid：$(ps -o args= -p "$pid" | cut -c1-100)"
    done
    (( found == 0 )) && echo "${C_GREEN}✔${C_RESET} 野生 java 程式：無"
}

# 完整總覽
show_overview() {
    echo "${C_BOLD}================ app-manager  $(date '+%Y-%m-%d %H:%M') ================${C_RESET}"
    show_system
    echo
    if (( ${#APPS[@]} == 0 )); then
        warn "在 $SERVICE_DIR 找不到任何 ExecStart 有 java 或 .jar 的 service"
    else
        show_table
    fi
    echo
    show_mismatch
    show_wild_java
}

# =============================================================================
# 動作
# =============================================================================

# service 檔改過但還沒重新載入時，自動執行 daemon-reload
reload_if_needed() {
    get_props "$1"
    if [[ $P_RELOAD == yes ]]; then
        info "$1.service 改過了，先重新載入設定（systemctl daemon-reload）"
        systemctl daemon-reload
    fi
}

# 啟動後的健康檢查：等到程式開始監聽 port
health_check() {
    local name=$1 t=0 ports
    while (( t < START_TIMEOUT )); do
        get_props "$name"
        if [[ $P_ACTIVE == failed || $P_SUB == auto-restart ]]; then
            echo
            err "$name 啟動失敗（程式自己結束了），最後 $FAIL_LOG_LINES 行 log："
            show_log_tail "$name" "$FAIL_LOG_LINES"
            return 1
        fi
        if [[ $P_ACTIVE == active ]] && (( P_PID > 0 )); then
            ports=$(get_ports "$P_PID")
            if [[ -n $ports ]]; then
                echo
                ok "$name 已啟動，port $ports，PID $P_PID（$t 秒）"
                return 0
            fi
        fi
        printf '\r  等待 port 開始監聽 ... %d 秒' "$t"
        sleep 1
        (( t++ ))
    done
    echo
    err "$START_TIMEOUT 秒內 port 沒有開始監聽，最後 $FAIL_LOG_LINES 行 log："
    show_log_tail "$name" "$FAIL_LOG_LINES"
    return 1
}

# 啟動或重啟一個服務（$2 是 start 或 restart）
do_start() {
    local name=$1 action=$2 word='啟動'
    [[ $action == restart ]] && word='重啟'

    if [[ ! -f $APP_DIR/$name.jar ]]; then
        err "找不到 $APP_DIR/$name.jar，無法$word $name"
        return 1
    fi
    reload_if_needed "$name"

    if [[ $action == start ]] && is_running "$name"; then
        ok "$name 已經在執行中，不用啟動"
        return 0
    fi

    info "$word $name ..."
    if ! systemctl "$action" "$name.service"; then
        err "systemctl $action $name 執行失敗"
        return 1
    fi
    health_check "$name"
}

# 強制停止：先要求停止（避免 systemd 自動重啟），再直接砍掉程式
force_kill() {
    local name=$1 t=0
    info "強制停止 $name ..."
    systemctl stop --no-block "$name.service"
    systemctl kill -s SIGKILL "$name.service" 2>/dev/null
    while (( t < 10 )) && is_running "$name"; do sleep 1; (( t++ )); done
    if is_running "$name"; then
        err "$name 強制停止後仍在執行，請用 systemctl status $name 檢查"
        return 1
    fi
    systemctl reset-failed "$name.service" 2>/dev/null
    ok "已強制停止 $name"
}

# 停止一個服務，等太久就問要不要強制停止
do_stop() {
    local name=$1 t=0
    if ! is_running "$name"; then
        ok "$name 已經是停止狀態"
        return 0
    fi

    info "停止 $name ...（最多等 $STOP_TIMEOUT 秒）"
    systemctl stop --no-block "$name.service"
    while (( t < STOP_TIMEOUT )) && is_running "$name"; do
        printf '\r  等待停止 ... %d 秒' "$t"
        sleep 1
        (( t++ ))
    done
    (( t > 0 )) && echo

    if ! is_running "$name"; then
        ok "已停止 $name"
        return 0
    fi

    get_props "$name"
    warn "$STOP_TIMEOUT 秒後還沒停止（PID $P_PID）"
    if confirm "要強制停止嗎？"; then
        force_kill "$name"
    else
        warn "沒有強制停止，$name 還在停止中"
        return 1
    fi
}

# 顯示 log 最後幾行（沒有 log 檔就改看 systemd 的紀錄）
show_log_tail() {
    local name=$1 lines=$2 file="$LOG_DIR/$1.log"
    if [[ -f $file ]]; then
        tail -n "$lines" "$file"
    else
        warn "找不到 $file，改顯示 systemd 的紀錄（journalctl）"
        journalctl -u "$name.service" -n "$lines" --no-pager
    fi
}

# 即時追蹤 log，按 Ctrl+C 離開
follow_log() {
    local name=$1 file="$LOG_DIR/$1.log"
    info "即時追蹤 $name 的 log，按 Ctrl+C 離開"
    # 讓 Ctrl+C 只結束追蹤，不會結束整個腳本
    trap ':' INT
    if [[ -f $file ]]; then
        tail -n 20 -F "$file"
    else
        warn "找不到 $file，改追蹤 systemd 的紀錄（journalctl）"
        journalctl -u "$name.service" -n 20 -f
    fi
    trap - INT
    echo
}

# 開機自動啟動：開或關（$2 是 enable 或 disable）
do_enable() {
    local name=$1 action=$2
    reload_if_needed "$name"
    if systemctl "$action" "$name.service" 2>/dev/null; then
        if [[ $action == enable ]]; then ok "$name 已設定開機自動啟動"; else ok "$name 已取消開機自動啟動"; fi
    else
        err "systemctl $action $name 執行失敗"
        return 1
    fi
}

# 對單一服務或全部（all）執行動作；全部時會先問 y/N
run_action() {
    local action=$1 target=$2 name rc=0 list=()

    if [[ $target == all ]]; then
        case $action in
            start|restart)
                for name in "${APPS[@]}"; do [[ -f $APP_DIR/$name.jar ]] && list+=("$name"); done ;;
            stop|kill)
                for name in "${APPS[@]}"; do is_running "$name" && list+=("$name"); done ;;
        esac
        if (( ${#list[@]} == 0 )); then
            ok "沒有需要處理的服務"
            return 0
        fi
        echo "要處理的服務：$(IFS='、'; echo "${list[*]}")"
        confirm "確定要對全部 ${#list[@]} 個服務執行 $action？" || { echo "已取消"; return 0; }
    else
        list=("$target")
        case $action in
            stop) confirm "確定要停止 $target？" || { echo "已取消"; return 0; } ;;
            kill) confirm "確定要強制停止 $target？" || { echo "已取消"; return 0; } ;;
        esac
    fi

    for name in "${list[@]}"; do
        case $action in
            start)   do_start "$name" start   || rc=1 ;;
            restart) do_start "$name" restart || rc=1 ;;
            stop)    do_stop "$name"          || rc=1 ;;
            kill)    force_kill "$name"       || rc=1 ;;
        esac
    done
    return $rc
}

# =============================================================================
# 選單模式
# =============================================================================

# 請使用者輸入服務編號；$1=1 時允許輸入 0（全部）。結果放在 PICKED
pick_service() {
    local allow_all=$1 prompt n
    PICKED=''
    prompt='請輸入服務編號'
    [[ $allow_all == 1 ]] && prompt+='（0 = 全部）'
    read -r -p "$prompt：" n
    if [[ $allow_all == 1 && $n == 0 ]]; then
        PICKED='all'
    elif [[ $n =~ ^[0-9]+$ ]] && (( n >= 1 && n <= ${#APPS[@]} )); then
        PICKED=${APPS[$((n - 1))]}
    else
        err "沒有這個編號：$n"
        return 1
    fi
}

menu_loop() {
    local choice
    while true; do
        load_apps
        clear
        show_overview
        echo '-----------------------------------------------------------'
        echo ' 1 啟動   2 重啟   3 停止   4 強制停止'
        echo " 5 看 log（最後 $LOG_LINES 行）   6 即時追蹤 log"
        echo ' 7 開機自動啟動 開/關'
        echo ' r 重新整理   q 離開'
        read -r -p '請選擇功能：' choice
        case $choice in
            1) pick_service 1 && run_action start "$PICKED" ;;
            2) pick_service 1 && run_action restart "$PICKED" ;;
            3) pick_service 1 && run_action stop "$PICKED" ;;
            4) pick_service 1 && run_action kill "$PICKED" ;;
            5) pick_service 0 && show_log_tail "$PICKED" "$LOG_LINES" ;;
            6) pick_service 0 && follow_log "$PICKED" ;;
            7) if pick_service 0; then
                   get_props "$PICKED"
                   if [[ $P_ENABLED == enabled ]]; then
                       confirm "$PICKED 目前會開機自動啟動，要取消嗎？" && do_enable "$PICKED" disable
                   else
                       confirm "$PICKED 目前不會開機自動啟動，要開啟嗎？" && do_enable "$PICKED" enable
                   fi
               fi ;;
            r|R) continue ;;
            q|Q) exit 0 ;;
            *) err "沒有這個功能：$choice" ;;
        esac
        echo
        read -r -p '按 Enter 回到選單' _
    done
}

# =============================================================================
# 參數模式
# =============================================================================

show_help() {
    cat <<EOF
用法：$0 [指令] [服務名稱]

不加任何參數：進入選單

指令：
  status                 只印出總覽
  start   服務名稱|all    啟動（啟動後會等 port 開始監聽）
  restart 服務名稱|all    重啟（啟動後會等 port 開始監聽）
  stop    服務名稱|all    停止（會先問 y/N；等 $STOP_TIMEOUT 秒還沒停會問要不要強制停止）
  kill    服務名稱|all    強制停止（會先問 y/N）
  log     服務名稱        看 log 最後 $LOG_LINES 行
  follow  服務名稱        即時追蹤 log（Ctrl+C 離開）
  enable  服務名稱        開啟開機自動啟動
  disable 服務名稱        取消開機自動啟動
  help                   顯示這個說明

範例：
  $0 restart gamescore-backend
  $0 stop all
EOF
}

main() {
    if [[ $EUID -ne 0 ]]; then
        err "請用 root 執行（目前是 $(whoami)）"
        exit 1
    fi

    load_apps

    # 沒有參數：選單模式
    if (( $# == 0 )); then
        menu_loop
    fi

    local cmd=$1 name=${2:-}
    case $cmd in
        status) show_overview; exit 0 ;;
        help|-h|--help) show_help; exit 0 ;;
        start|restart|stop|kill|log|follow|enable|disable) ;;
        *) err "不認得的指令：$cmd"; echo; show_help; exit 1 ;;
    esac

    # 以下指令都需要服務名稱
    if [[ -z $name ]]; then
        err "請在指令後面加上服務名稱，例如：$0 $cmd gamescore-backend"
        exit 1
    fi
    if [[ $name == all && $cmd =~ ^(start|restart|stop|kill)$ ]]; then
        :
    elif ! is_app "$name"; then
        err "找不到服務：$name"
        echo "可用的服務：$(IFS='、'; echo "${APPS[*]}")"
        exit 1
    fi

    case $cmd in
        start|restart|stop|kill) run_action "$cmd" "$name"; exit $? ;;
        log)     show_log_tail "$name" "$LOG_LINES" ;;
        follow)  follow_log "$name" ;;
        enable|disable) do_enable "$name" "$cmd"; exit $? ;;
    esac
}

main "$@"
