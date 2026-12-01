@echo off
title CourseHub Setup
echo ============================================================
echo   CourseHub - Online Course Registration & Enrollment System
echo   Automated Windows Setup
echo ============================================================
echo.

where python >nul 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] Python is not installed or not in PATH.
    echo Please install Python 3.10+ from https://www.python.org/downloads/
    pause
    exit /b 1
)

where node >nul 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] Node.js is not installed or not in PATH.
    echo Please install Node.js 18+ from https://nodejs.org/
    pause
    exit /b 1
)

where npm >nul 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] npm is not available in PATH.
    pause
    exit /b 1
)

echo [1/4] Creating Python virtual environment in backend\venv...
cd /d "%~dp0backend"
if not exist venv (
    python -m venv venv
    if %errorlevel% neq 0 (
        echo [ERROR] Failed to create Python virtual environment.
        pause
        exit /b 1
    )
)

echo [2/4] Installing Python dependencies...
call venv\Scripts\activate.bat
python -m pip install --upgrade pip
pip install -r requirements.txt
if %errorlevel% neq 0 (
    echo [ERROR] Failed to install Python packages.
    pause
    exit /b 1
)

echo [3/4] Initializing and seeding SQLite database...
python -c "from database import init_db; init_db(); print('SQLite database initialized successfully.')"
if %errorlevel% neq 0 (
    echo [ERROR] Failed to initialize SQLite database.
    pause
    exit /b 1
)

echo [4/4] Installing React frontend dependencies...
cd /d "%~dp0frontend"
call npm install
if %errorlevel% neq 0 (
    echo [ERROR] Failed to install frontend npm packages.
    pause
    exit /b 1
)

echo.
echo ============================================================
echo   Setup Complete! Run run.bat to launch CourseHub.
echo ============================================================
pause
