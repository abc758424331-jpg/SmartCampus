@echo off
echo ==========================================
echo       Smart Campus Auto-Launcher
echo ==========================================

echo [1/3] Setting up Python Service...
cd python_service
echo Installing Python dependencies (this may take a while)...
pip install -r requirements.txt
if %errorlevel% neq 0 (
    echo [WARNING] pip install failed. Please check your Python installation.
)
echo Starting Python Service...
start "Python Service" cmd /k "uvicorn main:app --reload --host 0.0.0.0 --port 8000"
cd ..

echo [2/3] Setting up Frontend...
cd smart-campus-frontend
echo Installing Node modules...
call npm install
echo Starting Vue Frontend...
start "Frontend Service" cmd /k "npm run dev"
cd ..

echo [3/3] Starting Java Backend...
cd smart-campus-backend
echo Attempting to run with Maven...
call mvn spring-boot:run
if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Maven command 'mvn' not found or failed.
    echo ================================================================
    echo CRITICAL: The Java Backend could not be started automatically.
    echo PLEASE: Open the 'smart-campus-backend' folder in IntelliJ IDEA
    echo and run the 'SmartCampusApplication' class manually.
    echo ================================================================
    pause
)
