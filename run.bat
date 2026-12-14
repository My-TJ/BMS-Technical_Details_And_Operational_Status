@echo off
setlocal

rem Move to the project directory so paths work from any launch location.
cd /d "%~dp0"
if errorlevel 1 goto failed

rem Confirm that a JDK is installed and both Java tools are on PATH.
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

rem Stop early if the Java source folder is missing.
if not exist "src\" (
    echo Error: source directory "src" was not found.
    goto failed
)

rem Recreate the output folder so old compiled classes cannot linger.
set "BUILD_DIR=%~dp0build"
if exist "%BUILD_DIR%" rmdir /s /q "%BUILD_DIR%"
if errorlevel 1 goto failed
mkdir "%BUILD_DIR%"
if errorlevel 1 goto failed

rem Write quoted source paths to a javac argument file (supports spaces in paths).
set "SOURCES_FILE=%BUILD_DIR%\sources.txt"
for /r "%~dp0src" %%F in (*.java) do echo "%%F" >> "%SOURCES_FILE%"
if not exist "%SOURCES_FILE%" (
    echo Error: no Java source files were found under "src".
    goto failed
)

rem Compile the source files, then remove the temporary argument file.
javac -d "%BUILD_DIR%" @"%SOURCES_FILE%"
if errorlevel 1 goto failed
del "%SOURCES_FILE%"

rem Create the JAR file
set "JAR_FILE=%~dp0BusManagementApp.jar"
if exist "%JAR_FILE%" del "%JAR_FILE%"
if errorlevel 1 goto failed
echo Main-Class: com.ictuniversity.busmanagement.group2.Main > manifest.txt
jar cfm "%JAR_FILE%" manifest.txt -C "%BUILD_DIR%" .
if errorlevel 1 goto failed
del manifest.txt

rem Run the app, preserve its exit code, and keep the console open for the user.
java -jar "%JAR_FILE%"
set "APP_EXIT=%ERRORLEVEL%"
pause
exit /b %APP_EXIT%

rem Show a consistent message and pause when a setup step fails.
:failed
echo.
echo The application could not be built or launched.
pause
exit /b 1
