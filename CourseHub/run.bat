@echo off
title CourseHub Launcher
echo ============================================================
echo   Starting CourseHub (Flask API + React Vite Frontend)
echo ============================================================
echo.

if not exist "%~dp0backend\venv\Scripts\python.exe" (
    echo [ERROR] Python virtual environment not found. Please run setup.bat first.
    pause
    exit /b 1
)

if not exist "%~dp0frontend\node_modules" (
    echo [ERROR] Frontend node_modules not found. Please run setup.bat first.
    pause
    exit /b 1
)

echo Starting Flask Backend on http://127.0.0.1:5000 ...
start "CourseHub Flask Backend" cmd /k "cd /d "%~dp0backend" && call venv\Scripts\activate.bat && python app.py"

timeout /t 2 /nobreak >nul

echo Starting React Vite Frontend on http://localhost:5173 ...
start "CourseHub React Frontend" cmd /k "cd /d "%~dp0frontend" && npm run dev"

timeout /t 3 /nobreak >nul
start http://localhost:5173

echo.
echo CourseHub is running!
echo   Frontend: http://localhost:5173
echo   Backend:  http://127.0.0.1:5000
echo.
