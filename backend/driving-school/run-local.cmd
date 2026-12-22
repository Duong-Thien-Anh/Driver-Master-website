@echo off
setlocal
cd /d "%~dp0"
if not exist ".env.local" (
  echo Missing .env.local
  exit /b 1
)
set "SPRING_PROFILES_ACTIVE=local"
call mvnw.cmd spring-boot:run
exit /b %errorlevel%
