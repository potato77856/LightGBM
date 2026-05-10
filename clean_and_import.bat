@echo off
chcp 65001 >nul
echo ========================================
echo 清空数据库并重新导入
echo ========================================
echo.
echo 警告：这将删除 appliance_recommend 数据库中的所有数据！
echo.
pause

REM 配置MySQL路径
set MYSQL_PATH=mysql
set DB_USER=root
set DB_NAME=appliance_recommend

echo.
echo 正在删除数据库...
%MYSQL_PATH% -u %DB_USER% -p --default-character-set=utf8mb4 -e "DROP DATABASE IF EXISTS %DB_NAME%;"
if errorlevel 1 (
    echo 错误：删除数据库失败！
    pause
    exit /b 1
)
echo ✓ 数据库已删除
echo.

echo 正在重新创建并导入数据库...
echo.

echo 步骤1：导入数据库架构...
%MYSQL_PATH% -u %DB_USER% -p --default-character-set=utf8mb4 < backend\sql\schema.sql
if errorlevel 1 (
    echo 错误：导入schema.sql失败！
    pause
    exit /b 1
)
echo ✓ schema.sql 导入成功！
echo.

echo 步骤2：导入演示数据...
%MYSQL_PATH% -u %DB_USER% -p %DB_NAME% --default-character-set=utf8mb4 < backend\sql\demo_data_complete.sql
if errorlevel 1 (
    echo 错误：导入demo_data_complete.sql失败！
    pause
    exit /b 1
)
echo ✓ demo_data_complete.sql 导入成功！
echo.

echo 步骤3：导入用户行为数据...
%MYSQL_PATH% -u %DB_USER% -p %DB_NAME% --default-character-set=utf8mb4 < backend\sql\behavior_data.sql
if errorlevel 1 (
    echo 错误：导入behavior_data.sql失败！
    pause
    exit /b 1
)
echo ✓ behavior_data.sql 导入成功！
echo.

echo ========================================
echo 所有数据导入完成！
echo ========================================
echo.
echo 正在验证数据...
%MYSQL_PATH% -u %DB_USER% -p %DB_NAME% --default-character-set=utf8mb4 -e "SHOW TABLES; SELECT 'user' as table_name, COUNT(*) as count FROM user UNION ALL SELECT 'product', COUNT(*) FROM product UNION ALL SELECT 'user_behavior', COUNT(*) FROM user_behavior;"
echo.
echo 预期结果：
echo   user: 5
echo   product: 100
echo   user_behavior: 234
echo.
pause
