@echo off
setlocal
call "%~dp0run-arcmath.bat" --self-test
exit /b %ERRORLEVEL%
