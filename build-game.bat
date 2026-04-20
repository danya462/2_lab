@echo off
setlocal
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0build-game.ps1"
exit /b %errorlevel%
