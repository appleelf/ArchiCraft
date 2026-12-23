@echo off
cd /d "%~dp0"
"runtime\node.exe" launcher.mjs folder
if errorlevel 1 pause
