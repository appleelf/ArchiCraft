@echo off
cd /d "%~dp0"
"runtime\node.exe" launcher.mjs start
if errorlevel 1 pause
