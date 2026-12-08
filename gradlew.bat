@echo off
setlocal
set ROOT=%~dp0
set GRADLE_VERSION=9.6.0
set BOOTSTRAP_ROOT=%USERPROFILE%\.gradle\nova-bootstrap
set BOOTSTRAP_HOME=%BOOTSTRAP_ROOT%\gradle-%GRADLE_VERSION%

if not exist "%BOOTSTRAP_HOME%\bin\gradle.bat" (
  echo [NOVA PDF] Descargando Gradle %GRADLE_VERSION% para preparar el proyecto...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $root='%BOOTSTRAP_ROOT%'; $version='%GRADLE_VERSION%'; New-Item -ItemType Directory -Force -Path $root | Out-Null; $zip=Join-Path $root ('gradle-'+$version+'-bin.zip'); if (!(Test-Path $zip)) { Invoke-WebRequest -Uri ('https://services.gradle.org/distributions/gradle-'+$version+'-bin.zip') -OutFile $zip }; Expand-Archive -LiteralPath $zip -DestinationPath $root -Force"
  if errorlevel 1 exit /b 1
)

if not exist "%ROOT%gradle\wrapper\gradle-wrapper.jar" (
  echo [NOVA PDF] Generando el Gradle Wrapper estandar...
  call "%BOOTSTRAP_HOME%\bin\gradle.bat" -p "%ROOT%" wrapper --gradle-version %GRADLE_VERSION% --distribution-type bin
  if errorlevel 1 exit /b 1
)

call "%BOOTSTRAP_HOME%\bin\gradle.bat" -p "%ROOT%" %*
exit /b %ERRORLEVEL%
