@echo off
setlocal
set VERSION=8.13
where gradle >nul 2>nul
if %ERRORLEVEL% EQU 0 (
  gradle %*
  exit /b %ERRORLEVEL%
)
if "%GRADLE_USER_HOME%"=="" set GRADLE_USER_HOME=%USERPROFILE%\.gradle
set INSTALL_DIR=%GRADLE_USER_HOME%\wrapper\dists\gradle-%VERSION%-bin\losyash
set GRADLE_BIN=%INSTALL_DIR%\gradle-%VERSION%\bin\gradle.bat
if not exist "%GRADLE_BIN%" (
  if not exist "%INSTALL_DIR%" mkdir "%INSTALL_DIR%"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-%VERSION%-bin.zip' -OutFile '%INSTALL_DIR%\gradle-%VERSION%-bin.zip'; Expand-Archive -Path '%INSTALL_DIR%\gradle-%VERSION%-bin.zip' -DestinationPath '%INSTALL_DIR%' -Force"
  if not exist "%GRADLE_BIN%" exit /b 1
)
call "%GRADLE_BIN%" %*
exit /b %ERRORLEVEL%
