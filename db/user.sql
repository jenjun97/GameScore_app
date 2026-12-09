-- =============================================================
-- GameScore 後端專用的資料庫帳號
--
-- 執行方式：用有管理權限的帳號（例如 root）執行，而且要在 ddl.sql 之後執行
--
-- 為什麼不用 root：
--   root 可以刪除資料表、甚至整個資料庫。這個系統只需要查詢、新增、修改
--  （刪除場次是軟刪除，也就是 UPDATE is_deleted = 1），所以只給這 3 種權限。
--   就算程式有漏洞，也沒辦法用這個帳號刪掉資料或資料表。
-- =============================================================

-- -------------------------------------------------------------
-- 帳號和密碼在哪裡？
--
-- 1. 帳號名稱：下面 CREATE USER 後面的 'game_score_app'
--    密碼    ：IDENTIFIED BY 後面的字串
--    （MySQL 有開密碼強度檢查：至少 8 字元，要有大寫、小寫、數字、特殊符號，
--      不符合會出現 Error 1819 Your password does not satisfy the current policy requirements）
--
-- 2. 後端程式用的帳號密碼寫在設定檔，要和這裡一致：
--      backend/src/main/resources/application-dev.properties
--      backend/src/main/resources/application-prod.properties
--    裡面的 spring.datasource.username 和 spring.datasource.password
--
-- 3. 執行後，MySQL 會把帳號存在系統資料表 mysql.user。
--    密碼存的是加密後的結果，查不到原本的密碼。查詢帳號：
--      SELECT user, host FROM mysql.user WHERE user = 'game_score_app';
--
-- 4. 要改密碼：兩個帳號都要改，並且同步修改上面的設定檔
--      ALTER USER 'game_score_app'@'localhost' IDENTIFIED BY '新密碼';
--      ALTER USER 'game_score_app'@'127.0.0.1' IDENTIFIED BY '新密碼';
--
-- 注意：CREATE USER IF NOT EXISTS 遇到帳號已經存在時會直接跳過，
--       不會改密碼。要改密碼請用第 4 點的 ALTER USER。
-- -------------------------------------------------------------

-- -------------------------------------------------------------
-- 為什麼要建兩個帳號（localhost 和 127.0.0.1）？
--
-- MySQL 的帳號是「使用者名稱@從哪裡連進來」，兩部分都要符合才能登入。
-- 這兩個帳號都只接受「從資料庫那台機器自己」連進來，適用於：
--   - 本機開發透過 SSH 通道連 Linode SIT（MySQL 看到的來源是 127.0.0.1）
--   - 後端 jar 和 MySQL 部署在同一台主機
-- MySQL 有時會把 127.0.0.1 當成 localhost，有時不會（看 skip_name_resolve 設定），
-- 兩個都建立就不用管這個設定。
--
-- 因為只接受本機連線，MySQL 的 3306 不需要對外開放，外面的人連不進來。
-- -------------------------------------------------------------
CREATE USER IF NOT EXISTS 'game_score_app'@'localhost' IDENTIFIED BY 'Cu8sp5dM_arSFjTTw@8';
CREATE USER IF NOT EXISTS 'game_score_app'@'127.0.0.1' IDENTIFIED BY 'Cu8sp5dM_arSFjTTw@8';

-- 只給 game_score 資料庫的查詢、新增、修改權限
GRANT SELECT, INSERT, UPDATE ON `game_score`.* TO 'game_score_app'@'localhost';
GRANT SELECT, INSERT, UPDATE ON `game_score`.* TO 'game_score_app'@'127.0.0.1';

-- 執行後檢查：應該看到兩個帳號，各有 SELECT, INSERT, UPDATE
SHOW GRANTS FOR 'game_score_app'@'localhost';
SHOW GRANTS FOR 'game_score_app'@'127.0.0.1';
