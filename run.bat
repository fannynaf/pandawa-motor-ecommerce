@echo off
cd /d "%~dp0"
where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven belum terpasang. Instal Apache Maven terlebih dahulu.
  pause
  exit /b 1
)
mvn clean package
if errorlevel 1 (
  echo Build Maven gagal. Periksa pesan error di atas.
  pause
  exit /b 1
)
java -jar target\PandawaMotorECommerce.jar
pause
