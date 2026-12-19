@echo off
title HENU Kit Release

echo ========================================
echo   HENU Kit v3.6.000 Release
echo ========================================
echo.

cd /d "%~dp0"
python release.py

echo.
echo Done! Press any key...
pause >nul









