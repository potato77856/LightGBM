@echo off
title Stop All Services

echo ========================================
echo    Stop All Services
echo ========================================
echo.

echo [WARNING] Stopping all related processes...
echo.

echo [1/4] Stopping Python processes...
taskkill /F /IM python.exe >nul 2>&1
if errorlevel 1 (
    echo [INFO] No Python processes found
) else (
    echo [OK] Python processes stopped
)

echo [2/4] Stopping Java processes...
taskkill /F /IM java.exe >nul 2>&1
if errorlevel 1 (
    echo [INFO] No Java processes found
) else (
    echo [OK] Java processes stopped
)

echo [3/4] Stopping Node.js processes...
taskkill /F /IM node.exe >nul 2>&1
if errorlevel 1 (
    echo [INFO] No Node.js processes found
) else (
    echo [OK] Node.js processes stopped
)

echo [4/4] Stopping service windows...
taskkill /F /IM mvn.exe >nul 2>&1
taskkill /F /IM cmd.exe /FI "WINDOWTITLE eq Java Backend*" >nul 2>&1
taskkill /F /IM cmd.exe /FI "WINDOWTITLE eq Python Service*" >nul 2>&1
taskkill /F /IM cmd.exe /FI "WINDOWTITLE eq Vue Frontend*" >nul 2>&1

echo.
echo ========================================
echo    All stop commands executed!
echo ========================================
echo.
echo Attempted to stop:
echo   - Python (python.exe)
echo   - Java (java.exe)
echo   - Node.js (node.exe)
echo   - Service windows
echo.
echo If any processes still running, close them manually
echo.
pause
