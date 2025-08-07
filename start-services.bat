@echo off
echo === Starting Order Management System Services ===
echo.

REM Stop any existing containers
echo 1. Stopping existing containers...
docker-compose down
if %errorlevel% neq 0 (
    echo Warning: Could not stop existing containers
)

echo.
echo 2. Starting all services...
docker-compose up -d

if %errorlevel% neq 0 (
    echo.
    echo ERROR: Failed to start services!
    echo.
    echo Possible solutions:
    echo 1. Make sure Docker Desktop is running
    echo 2. Try running: docker login
    echo 3. Check if ports 5432, 8080, 8081, 8082, 8083 are available
    echo.
    pause
    exit /b 1
)

echo.
echo 3. Waiting for services to be ready...
echo This may take 2-3 minutes...
timeout /t 30 /nobreak > nul

echo.
echo 4. Checking service status...
docker-compose ps

echo.
echo 5. Checking service logs...
echo.
echo === PostgreSQL Logs ===
docker-compose logs postgres | findstr /i "ready\|started\|listening"

echo.
echo === Zookeeper Logs ===
docker-compose logs zookeeper | findstr /i "ready\|started\|listening"

echo.
echo === Kafka Logs ===
docker-compose logs kafka | findstr /i "ready\|started\|listening"

echo.
echo === Service URLs ===
echo - Order Service: http://localhost:8081
echo - Payment Service: http://localhost:8082
echo - Notification Service: http://localhost:8083
echo - Kafka UI: http://localhost:8080
echo - PostgreSQL: localhost:5432
echo.
echo === Next Steps ===
echo Run 'test-api.bat' to test the APIs
echo.
pause 