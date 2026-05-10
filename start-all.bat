@echo off
title Start All Services

echo ========================================
echo    Start All Services
echo ========================================
echo.

set PROJECT_DIR=%~dp0
cd /d "%PROJECT_DIR%"

echo [Checking prerequisites]
echo.

echo 1. Checking MySQL...
sc query MySQL80 >nul 2>&1
if errorlevel 1 (
    sc query MySQL >nul 2>&1
    if errorlevel 1 (
        echo [WARNING] MySQL service not detected, please ensure MySQL is running!
    ) else (
        echo [OK] MySQL is running
    )
) else (
    echo [OK] MySQL is running
)
echo.

echo 2. Checking Python venv and dependencies...
if not exist "algorithm-service\venv\Scripts\activate.bat" (
    echo [WARNING] Python venv not found!
    echo.
    echo Please create venv first:
    echo   cd algorithm-service
    echo   python -m venv venv
    echo   venv\Scripts\activate
    echo   pip install -r requirements.txt
    echo.
) else (
    echo [OK] Python venv exists
    echo [INFO] Checking and installing dependencies...
    cd /d "%PROJECT_DIR%algorithm-service"
    venv\Scripts\pip.exe install -r requirements.txt -q
    cd /d "%PROJECT_DIR%"
    echo [OK] Dependencies checked/updated
)
echo.

echo 3. Checking .env file...
if not exist "algorithm-service\.env" (
    echo [WARNING] .env file not found! Copying from .env.example...
    copy "algorithm-service\.env.example" "algorithm-service\.env" >nul
    echo [INFO] Please edit algorithm-service\.env to set correct database password!
) else (
    echo [OK] .env file exists
)
echo.

echo 4. Checking recommendation model...
if not exist "algorithm-service\models\recommendation_model.pkl" (
    echo [WARNING] Recommendation model not found!
    echo.
    echo The service will use default recommendations.
    echo To train the model with real database data:
    echo   1. Start the Python service first
    echo   2. Call POST /api/train with {"use_database": true}
    echo.
) else (
    echo [OK] Recommendation model exists
)
echo.

echo 5. Checking Node.js modules...
if not exist "frontend\node_modules" (
    echo [WARNING] Node.js modules not installed, run 'npm install' in frontend directory
) else (
    echo [OK] Node.js modules installed
)
echo.

echo ========================================
echo Starting services...
echo ========================================
echo.

echo [1/3] Starting Python service (port 5000)...
echo [INFO] Using optimized LightGBM model with database integration
start "Python Service" cmd /k "cd /d %PROJECT_DIR%algorithm-service && venv\Scripts\activate.bat && python src\app.py"

timeout /t 5 /nobreak >nul

echo [2/3] Starting Java backend (port 8080)...
start "Java Backend" cmd /k "cd /d %PROJECT_DIR%backend && mvn spring-boot:run"

timeout /t 8 /nobreak >nul

echo [3/3] Starting Vue frontend (port 5173)...
start "Vue Frontend" cmd /k "cd /d %PROJECT_DIR%frontend && npm run dev"

echo.
echo ========================================
echo    All services started!
echo ========================================
echo.
echo Service URLs:
echo   - Frontend: http://localhost:5173
echo   - Dashboard: http://localhost:5173/admin/dashboard
echo   - Java Backend: http://localhost:8080
echo   - Python API: http://localhost:5000
echo   - Python Health Check: http://localhost:5000/health
echo.
echo [IMPORTANT] To train LightGBM model with REAL database data:
echo   POST http://localhost:5000/api/train
echo   Body: {"use_database": true}
echo.
echo The model will now:
echo   - Read user behavior data from MySQL
echo   - Read product data from MySQL for real-time recommendations
echo   - Use optimized LightGBM algorithm
echo.
echo Each service runs in separate window
echo To stop, run stop-all.bat
echo.
pause
