@echo off
cd /d "%~dp0"
where npm >nul 2>nul
if errorlevel 1 (
  echo Node.js is not installed. Its website will open now.
  echo Install it, then double-click start.bat again.
  start https://nodejs.org
  pause
  exit /b 1
)
if not exist node_modules (
  echo Setting up. This happens only the first time.
  call npm install
  if errorlevel 1 (
    echo Setup did not finish. Please read the message above.
    pause
    exit /b 1
  )
)
echo Your site opens in the browser. Close this window to stop it.
call npm run dev -- --open
pause
