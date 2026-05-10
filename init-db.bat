@echo off
title Database Initialization

echo ========================================
echo    Database Initialization Script
echo ========================================
echo.

set PROJECT_DIR=%~dp0
set SQL_DIR=%PROJECT_DIR%backend\sql
set DB_NAME=appliance_recommend

echo [INFO] Please make sure MySQL is running!
echo.

set MYSQL_USER=root
set /p MYSQL_USER="Enter MySQL username (default root): "

set MYSQL_PASS=
set /p MYSQL_PASS="Enter MySQL password: "

echo.
echo [1/3] Creating database and tables...
if "%MYSQL_PASS%"=="" (
    mysql -u %MYSQL_USER% --default-character-set=utf8mb4 < "%SQL_DIR%\schema.sql"
) else (
    mysql -u %MYSQL_USER% -p%MYSQL_PASS% --default-character-set=utf8mb4 < "%SQL_DIR%\schema.sql"
)

if errorlevel 1 (
    echo.
    echo [ERROR] Failed to import schema!
    pause
    exit /b 1
)

echo [SUCCESS] Database and tables created!
echo.

echo [2/3] Importing demo data...
if "%MYSQL_PASS%"=="" (
    mysql -u %MYSQL_USER% %DB_NAME% --default-character-set=utf8mb4 < "%SQL_DIR%\demo_data_complete.sql"
) else (
    mysql -u %MYSQL_USER% -p%MYSQL_PASS% %DB_NAME% --default-character-set=utf8mb4 < "%SQL_DIR%\demo_data_complete.sql"
)

if errorlevel 1 (
    echo.
    echo [ERROR] Failed to import demo data!
    pause
    exit /b 1
)

echo [SUCCESS] Demo data imported!
echo.

echo [3/3] Importing user behavior data...
if "%MYSQL_PASS%"=="" (
    mysql -u %MYSQL_USER% %DB_NAME% --default-character-set=utf8mb4 < "%SQL_DIR%\behavior_data.sql"
) else (
    mysql -u %MYSQL_USER% -p%MYSQL_PASS% %DB_NAME% --default-character-set=utf8mb4 < "%SQL_DIR%\behavior_data.sql"
)

if errorlevel 1 (
    echo.
    echo [ERROR] Failed to import behavior data!
    pause
    exit /b 1
)

echo [SUCCESS] Behavior data imported!
echo.

echo [4/4] Verifying database...
if "%MYSQL_PASS%"=="" (
    mysql -u %MYSQL_USER% %DB_NAME% --default-character-set=utf8mb4 -e "SHOW TABLES; SELECT 'user' as table_name, COUNT(*) as count FROM user UNION ALL SELECT 'product', COUNT(*) FROM product UNION ALL SELECT 'user_behavior', COUNT(*) FROM user_behavior;"
) else (
    mysql -u %MYSQL_USER% -p%MYSQL_PASS% %DB_NAME% --default-character-set=utf8mb4 -e "SHOW TABLES; SELECT 'user' as table_name, COUNT(*) as count FROM user UNION ALL SELECT 'product', COUNT(*) FROM product UNION ALL SELECT 'user_behavior', COUNT(*) FROM user_behavior;"
)

echo.
echo ========================================
echo    Database initialized successfully!
echo ========================================
echo.
echo Database name: %DB_NAME%
echo Please update database config in:
echo backend\src\main\resources\application.yml
echo.
echo Next steps:
echo 1. Train recommendation model (optional)
echo 2. Run start-all.bat to start all services
echo.
pause
