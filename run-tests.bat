@echo off
cd /d "%~dp0"
call mvn clean test
echo.
echo Screenshots (agar koi test fail hua) yaha hain: target\screenshots
pause
