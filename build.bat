@echo off
setlocal

cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo Error: javac was not found. Install a JDK and add it to PATH.
    exit /b 1
)

where jar >nul 2>nul
if errorlevel 1 (
    echo Error: jar was not found. Install a JDK and add it to PATH.
    exit /b 1
)

if not exist "src" (
    echo Error: source directory "src" was not found.
    exit /b 1
)

set "BUILD_DIR=%~dp0build"
set "JAR_FILE=%~dp0BusManagementGroup2.jar"
set "SOURCES_FILE=%BUILD_DIR%\sources.txt"

echo Starting with a clean output directory for this build...
if exist "%BUILD_DIR%" rmdir /s /q "%BUILD_DIR%"
if exist "%JAR_FILE%" del /q "%JAR_FILE%"
mkdir "%BUILD_DIR%"

echo Compiling all Java source files...
copy nul "%SOURCES_FILE%" >nul
for /r "%~dp0src" %%F in (*.java) do echo "%%F" >> "%SOURCES_FILE%"

for %%A in ("%SOURCES_FILE%") do if %%~zA EQU 0 (
    echo Error: no Java source files were found under "src".
    exit /b 1
)

javac -d "%BUILD_DIR%" @"%SOURCES_FILE%"
if errorlevel 1 (
    echo Error: Java compilation failed.
    exit /b 1
)
del /q "%SOURCES_FILE%"

echo Creating complete executable JAR...
jar cfe "%JAR_FILE%" com.ictuniversity.busmanagement.group2.Main -C "%BUILD_DIR%" .
if errorlevel 1 (
    echo Error: JAR creation failed.
    exit /b 1
)

echo JAR created successfully: %JAR_FILE%
exit /b 0
