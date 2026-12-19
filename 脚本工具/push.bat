@echo off
title Push HENU Kit to Gitee

set REPO_DIR=%TMP%\henu-kit-gitee
set PROJECT_DIR=%~dp0..

echo ========================================
echo  Push HENU Kit to Gitee
echo  taylorchengitee/Android-exam-solving-assistant
echo ========================================
echo.

echo [1/4] Cloning repo...
if exist "%REPO_DIR%" rmdir /s /q "%REPO_DIR%"
git clone https://gitee.com/taylorchengitee/Android-exam-solving-assistant.git "%REPO_DIR%"
if %errorlevel% neq 0 (
    echo [ERROR] Clone failed! Check network/TUN.
    pause
    exit /b 1
)
echo   Done.

cd /d "%REPO_DIR%"

echo [2/4] Copying files...
if exist "android-app" rmdir /s /q "android-app"
xcopy /E /I /Q "%PROJECT_DIR%\android-app" "android-app"
copy /Y "%PROJECT_DIR%\CLAUDE.md" "CLAUDE.md" >nul
if exist "android-app\app\build" rmdir /s /q "android-app\app\build" 2>nul
if exist "android-app\build" rmdir /s /q "android-app\build" 2>nul
echo   Done.

echo [3/4] Committing...
git add -A
git commit -m "chore: update HENU Kit Android"
echo   Done.

echo [4/4] Pushing...
git push origin master
if %errorlevel% neq 0 (
    echo [ERROR] Push failed!
    pause
    exit /b 1
)

echo.
echo ========================================
echo  PUSH SUCCESSFUL!
echo ========================================
pause
