-- =============================================================
-- GameScore 資料庫 DDL
-- 資料庫：MySQL 8
-- 時區：Asia/Taipei（DATETIME 存台灣時間）
-- 命名規則：
--   表名           t_<單字>
--   外鍵欄位       fk_<參照表>_id
--   一般索引       idx_<表>_<欄位>
--   唯一索引       uk_<表>_<欄位>
--   外鍵約束       fk_<表>_<參照表>
-- =============================================================

CREATE DATABASE IF NOT EXISTS `game_score`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE `game_score`;

-- -------------------------------------------------------------
-- 場次
-- -------------------------------------------------------------
CREATE TABLE `t_session` (
  `id`            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '場次ID',
  `session_name`  VARCHAR(50)     NOT NULL COMMENT '場次名稱（遊戲名稱或地點）',
  `is_deleted`    TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '是否刪除：0=否，1=是',
  `created_at`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
  `updated_at`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
  PRIMARY KEY (`id`),
  KEY `idx_session_deleted_created` (`is_deleted`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='遊戲場次';

-- -------------------------------------------------------------
-- 玩家（屬於某一場次）
-- -------------------------------------------------------------
CREATE TABLE `t_player` (
  `id`             BIGINT UNSIGNED  NOT NULL AUTO_INCREMENT COMMENT '玩家ID',
  `fk_session_id`  BIGINT UNSIGNED  NOT NULL COMMENT '所屬場次ID',
  `seat_no`        TINYINT UNSIGNED NOT NULL COMMENT '座位順序（1～8，決定顯示順序）',
  `player_name`    VARCHAR(20)      NOT NULL COMMENT '玩家名稱',
  `created_at`     DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
  `updated_at`     DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
  PRIMARY KEY (`id`),
  KEY `idx_player_session` (`fk_session_id`),
  CONSTRAINT `fk_player_session` FOREIGN KEY (`fk_session_id`) REFERENCES `t_session` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='場次玩家';

-- -------------------------------------------------------------
-- 分數（每局每位玩家一筆）
-- 新增一局時：先 SELECT ... FOR UPDATE 鎖住 t_session 該列，
-- 再取 MAX(round_no)+1，避免連按兩下時算出相同局數。
-- 不建唯一索引（使用者決定只保留主鍵），由後端的鎖和前端鎖按鈕防止重複。
-- -------------------------------------------------------------
CREATE TABLE `t_score` (
  `id`             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '分數ID',
  `fk_session_id`  BIGINT UNSIGNED NOT NULL COMMENT '所屬場次ID',
  `fk_player_id`   BIGINT UNSIGNED NOT NULL COMMENT '玩家ID',
  `round_no`       INT UNSIGNED    NOT NULL COMMENT '局數（從1開始）',
  `score`          INT             NOT NULL COMMENT '分數（贏為正、輸為負）',
  `created_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
  `updated_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
  PRIMARY KEY (`id`),
  KEY `idx_score_session_round` (`fk_session_id`, `round_no`),
  KEY `idx_score_player` (`fk_player_id`),
  CONSTRAINT `fk_score_session` FOREIGN KEY (`fk_session_id`) REFERENCES `t_session` (`id`),
  CONSTRAINT `fk_score_player`  FOREIGN KEY (`fk_player_id`)  REFERENCES `t_player` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='每局分數';
