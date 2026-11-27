@echo off
cd /d "%~dp0"
where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven was not found. Open this folder in IntelliJ IDEA and let Maven load the dependencies,
  echo then run BankingCustomerServicePortal.java from IntelliJ.
  pause
  exit /b 1
)
echo SafeConnect will ask for your PostgreSQL password if it is not configured in the environment.
call mvn -q clean compile exec:java
if errorlevel 1 (
  echo.
  echo SafeConnect could not start. Check Maven output and the PostgreSQL connection error dialog.
  pause
)
