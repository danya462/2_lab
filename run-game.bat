@echo off
setlocal
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0run-game.ps1"
exit /b %errorlevel%
