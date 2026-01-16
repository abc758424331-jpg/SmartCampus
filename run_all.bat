@echo off
echo Starting Smart Campus Microservices...

echo 1. Starting Python AI Service...
start "Python Service" cmd /k "cd python_service && uvicorn main:app --reload --host 0.0.0.0 --port 8000"

echo 2. Starting Frontend...
start "Frontend Service" cmd /k "cd smart-campus-frontend && npm run dev"

echo 3. Starting Java Backend...
echo NOTICE: Ensure Maven is installed and you have MySQL running on localhost:3306 (user:root, pass:password)
echo Please run the Java Backend via your IDE (IntelliJ IDEA) or Maven command manually since 'mvn' command might be missing.
echo Command: mvn spring-boot:run

echo All services initiation attempted.
pause
