@echo off
chcp 65001 >nul
setlocal
set ROOT=%~dp0
if not exist "%ROOT%out" mkdir "%ROOT%out"
dir /b /s "%ROOT%src\*.java" > "%ROOT%sources.txt"
javac -encoding UTF-8 -d "%ROOT%out" @"%ROOT%sources.txt"
if errorlevel 1 goto :fail
del "%ROOT%sources.txt" >nul
echo Build OK: out\
goto :eof
:fail
echo Build FAILED
exit /b 1
