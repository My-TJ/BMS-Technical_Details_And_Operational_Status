@echo off
setlocal
cd /d "%~dp0"
if errorlevel 1 goto failed

where javac >nul 2>nul
if errorlevel 1 (
    echo Error: javac was not found. Install a JDK and add it to PATH.
    goto failed
)
where java >nul 2>nul
if errorlevel 1 (
    echo Error: java was not found. Install a JDK and add it to PATH.
    goto failed
)
if not exist "src\" (
    echo Error: source directory "src" was not found.
    goto failed
)

set "BUILD_DIR=%~dp0build"
if exist "%BUILD_DIR%" rmdir /s /q "%BUILD_DIR%"
if errorlevel 1 goto failed
mkdir "%BUILD_DIR%"
if errorlevel 1 goto failed

set "SOURCES_FILE=%BUILD_DIR%\sources.txt"
for /r "%~dp0src" %%F in (*.java) do echo "%%F" >> "%SOURCES_FILE%"
if not exist "%SOURCES_FILE%" (
    echo Error: no Java source files were found under "src".
    goto failed
)

javac -d "%BUILD_DIR%" @"%SOURCES_FILE%"
if errorlevel 1 goto failed
del "%SOURCES_FILE%"

java -cp "%BUILD_DIR%" com.ictuniversity.busmanagement.group2.Main
set "APP_EXIT=%ERRORLEVEL%"
pause
exit /b %APP_EXIT%

:failed
echo.
echo The application could not be built or launched.
pause
exit /b 1
