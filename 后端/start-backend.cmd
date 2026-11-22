@echo off
set "JAVA_HOME=E:\tools\Dev\Java\jdk-25.0.2"
cd /d "%~dp0"
if /I "%~1"=="--child" goto child
start "backend-runner" /min cmd.exe /c ""%~f0" --child"
exit /b 0

:child
if not exist logs mkdir logs
call mvnw.cmd spring-boot:run 1>logs\spring-boot-run.out.log 2>logs\spring-boot-run.err.log
