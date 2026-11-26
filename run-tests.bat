@echo off
chcp 65001 >nul
setlocal
set ROOT=%~dp0
java -Dfile.encoding=UTF-8 -cp "%ROOT%out" bigwork.selftest.SelfTest
