echo off
echo ========================================
echo Docker Installation Verification Script
echo ========================================
echo.

echo Checking Docker version...
docker --version
if %errorlevel% neq 0 (
    echo ERROR: Docker is not installed or not in PATH
    echo Please install Docker Desktop from: https://www.docker.com/products/docker-desktop/
    pause
    exit /b 1
)

echo.
echo Checking Docker Compose version...
docker-compose --version
if %errorlevel% neq 0 (
    echo ERROR: Docker Compose is not available
    echo Please ensure Docker Desktop is running
    pause
    exit /b 1
)

echo.
echo Checking if Docker daemon is running...
docker info
if %errorlevel% neq 0 (
    echo ERROR: Docker daemon is not running
    echo Please start Docker Desktop
    pause
    exit /b 1
)

echo.
echo ========================================
echo Docker is properly installed and running!
echo ========================================
echo.
echo You can now run: docker-compose up -d --build
echo.
pause 