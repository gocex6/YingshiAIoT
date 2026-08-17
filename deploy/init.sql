-- MySQL init script for ezviz_aiot_safety
-- Creates the database if it doesn't exist (handled by MYSQL_DATABASE env var)
-- Grants privileges to the application user

GRANT ALL PRIVILEGES ON ezviz_aiot_safety.* TO 'ezviz_user'@'%';
FLUSH PRIVILEGES;
