@echo off
setlocal
cd /d "%~dp0"

rem Java must be the full kit (JDK), because the site is compiled on this computer.
set "JAVAC=javac"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JAVAC=%JAVA_HOME%\bin\javac.exe"
set "VERSION="
for /f "tokens=2 delims=. " %%v in ('call "%JAVAC%" -version 2^>^&1 ^| findstr /b "javac"') do set "VERSION=%%v"
if not defined VERSION goto nojava
if %VERSION% LSS 17 goto oldjava

where mvn >nul 2>nul
if errorlevel 1 goto nomaven

echo Building the site. The first time takes a few minutes, because it downloads its tools.
echo Your browser opens by itself when it is ready. Close this window to stop the site.
echo.
call mvn -q process-classes exec:java@serve
if errorlevel 1 (
  echo.
  echo The site did not start. Please read the message above.
)
pause
exit /b

:oldjava
echo The Java on this computer is too old. This site needs version 17 or newer.
goto getjava

:nojava
echo Java is not installed, or only the part that runs programs is.
echo This site needs the JDK, version 17 or newer.

:getjava
echo Its website will open now. Install it, then double-click start.bat again.
echo In the installer, turn on "Add to PATH" and "Set JAVA_HOME".
start "" https://adoptium.net
pause
exit /b 1

:nomaven
echo Maven is not installed. It is the tool that builds this site.
echo Its website will open now. Download the "Binary zip archive", unpack it,
echo and add its "bin" folder to PATH. Then double-click start.bat again.
start "" https://maven.apache.org/download.cgi
pause
exit /b 1
