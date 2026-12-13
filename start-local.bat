@echo off
cd /d "%~dp0"
if not exist release\cun-cung.jar (
  call mvnw.cmd clean spotless:check verify
  if errorlevel 1 exit /b 1
  if not exist release mkdir release
  copy /y target\cun-cung-0.0.1-SNAPSHOT.jar release\cun-cung.jar >nul
)
if not exist database\local mkdir database\local
if not exist database\local\cuncung.mv.db (
  java -Dloader.main=org.h2.tools.RunScript -cp release\cun-cung.jar org.springframework.boot.loader.launch.PropertiesLauncher -url "jdbc:h2:file:./database/local/cuncung;MODE=MSSQLServer;DATABASE_TO_LOWER=TRUE" -user sa -script database\h2\demo.sql
  if errorlevel 1 exit /b 1
)
java -jar release\cun-cung.jar --spring.profiles.active=local
pause
