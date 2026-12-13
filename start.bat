@echo off
cd /d "%~dp0"
if not exist release\cun-cung.jar (
  call mvnw.cmd clean spotless:check verify
  if errorlevel 1 exit /b 1
  if not exist release mkdir release
  copy /y target\cun-cung-0.0.1-SNAPSHOT.jar release\cun-cung.jar >nul
)
java -jar release\cun-cung.jar --spring.profiles.active=demo
pause
