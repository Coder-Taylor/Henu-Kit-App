@echo off
setlocal
title Install HENU Kit on Android

set "APK=%~dp0..\android-app\app\build\outputs\apk\release\HENU-Kit-3.6.000.apk"

if not exist "%APK%" (
    echo [ERROR] APK not found. Build assembleRelease first.
    pause
    exit /b 1
)

where adb >nul 2>nul
if errorlevel 1 (
    echo [ERROR] adb is not on PATH. Add Android SDK platform-tools first.
    pause
    exit /b 1
)

echo Make sure USB debugging is enabled and the phone is authorized.
adb devices
echo.
adb install -r "%APK%"
if errorlevel 1 (
    echo [ERROR] Install failed. Check the phone authorization prompt and signature compatibility.
    pause
    exit /b 1
)

echo HENU Kit installed successfully.
pause









