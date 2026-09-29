@echo off
setlocal

echo ==========================================
echo        JobTraveler Build Process
echo ==========================================
echo.

REM Make sure we are working from the project directory
cd /d "%~dp0"

echo Project directory:
echo %CD%
echo.

REM ==================================================
REM STEP 1 - BUILD MAVEN PROJECT
REM ==================================================

echo [1/5] Cleaning and building Maven project...
echo.

call mvn clean package

if errorlevel 1 (
    echo.
    echo ==========================================
    echo ERROR: Maven build failed.
    echo ==========================================
    echo.
    echo Fix the Maven errors above and try again.
    echo.
    pause
    exit /b 1
)

echo.
echo Maven build completed successfully.
echo.

REM ==================================================
REM STEP 2 - VERIFY APPLICATION JAR
REM ==================================================

echo [2/5] Checking for application JAR...
echo.

if not exist "target\JobTraveler-0.0.1-SNAPSHOT.jar" (
    echo.
    echo ==========================================
    echo ERROR: Application JAR was not created.
    echo ==========================================
    echo.
    pause
    exit /b 1
)

echo Application JAR found:
echo target\JobTraveler-0.0.1-SNAPSHOT.jar
echo.

REM ==================================================
REM STEP 3 - CREATE WINDOWS APPLICATION
REM ==================================================

echo [3/5] Creating fresh Windows application...
echo.

REM Remove old temporary packaging directory
if exist "package-input" (
    echo Removing previous package-input directory...
    rmdir /s /q "package-input"
)

REM Create temporary packaging directory
mkdir "package-input"

REM Copy only the finished application JAR
echo Copying application JAR...
copy /y "target\JobTraveler-0.0.1-SNAPSHOT.jar" "package-input\JobTraveler-0.0.1-SNAPSHOT.jar"

if errorlevel 1 (
    echo.
    echo ==========================================
    echo ERROR: Could not copy application JAR.
    echo ==========================================
    echo.
    pause
    exit /b 1
)

REM Remove previous packaged application
if exist "final-app\JobTraveler" (
    echo Removing previous packaged application...
    rmdir /s /q "final-app\JobTraveler"
)

REM Make sure final-app directory exists
if not exist "final-app" (
    mkdir "final-app"
)

echo.
echo Running jpackage...
echo.

jpackage ^
    --type app-image ^
    --name JobTraveler ^
    --app-version 1.0 ^
    --input package-input ^
    --main-jar JobTraveler-0.0.1-SNAPSHOT.jar ^
    --main-class JobTraveler.Launcher ^
    --dest final-app

if errorlevel 1 (
    echo.
    echo ==========================================
    echo ERROR: jpackage failed.
    echo ==========================================
    echo.
    echo The previous packaged application was removed.
    echo Fix the jpackage problem above and try again.
    echo.
    pause
    exit /b 1
)

echo.
echo Windows application created successfully.
echo.

REM ==================================================
REM STEP 4 - VERIFY PACKAGED APPLICATION
REM ==================================================

echo [4/5] Checking packaged application...
echo.

if not exist "final-app\JobTraveler\JobTraveler.exe" (
    echo.
    echo ==========================================
    echo ERROR: Packaged JobTraveler.exe was not created.
    echo ==========================================
    echo.
    pause
    exit /b 1
)

echo Packaged application found:
echo final-app\JobTraveler\JobTraveler.exe
echo.

REM ==================================================
REM STEP 5 - BUILD INNO SETUP INSTALLER
REM ==================================================

echo [5/5] Building Inno Setup installer...
echo.

REM Locate Inno Setup 7 compiler
set "ISCC="

if exist "%ProgramFiles(x86)%\Inno Setup 7\ISCC.exe" (
    set "ISCC=%ProgramFiles(x86)%\Inno Setup 7\ISCC.exe"
)

if exist "%ProgramFiles%\Inno Setup 7\ISCC.exe" (
    set "ISCC=%ProgramFiles%\Inno Setup 7\ISCC.exe"
)

if exist "%LOCALAPPDATA%\Programs\Inno Setup 7\ISCC.exe" (
    set "ISCC=%LOCALAPPDATA%\Programs\Inno Setup 7\ISCC.exe"
)

if not defined ISCC (
    echo.
    echo ==========================================
    echo ERROR: Inno Setup 7 was not found.
    echo ==========================================
    echo.
    echo Please make sure Inno Setup 7 is installed.
    echo.
    pause
    exit /b 1

)

REM Make sure installer output directory exists
if not exist "installer-output" (
    mkdir "installer-output"
)

echo Using Inno Setup compiler:
echo %ISCC%
echo.

"%ISCC%" "JobTravelerInstaller.iss"

if errorlevel 1 (
    echo.
    echo ==========================================
    echo ERROR: Inno Setup compilation failed.
    echo ==========================================
    echo.
    pause
    exit /b 1
)

REM ==================================================
REM CLEAN TEMPORARY FILES
REM ==================================================

echo.
echo Cleaning temporary packaging files...
echo.

if exist "package-input" (
    rmdir /s /q "package-input"
)

REM ==================================================
REM FINAL VERIFICATION
REM ==================================================

echo.
echo ==========================================
echo     BUILD COMPLETED SUCCESSFULLY
echo ==========================================
echo.

if exist "installer-output\JobTraveler.exe" (
    echo FINAL INSTALLER:
    echo.
    echo %CD%\installer-output\JobTraveler.exe
    echo.
    dir "installer-output\JobTraveler.exe"
) else (
    echo WARNING:
    echo The Inno Setup build completed, but the
    echo expected installer was not found:
    echo.
    echo installer-output\JobTraveler.exe
)

echo.
echo ==========================================
echo          BUILD PROCESS COMPLETE
echo ==========================================
echo.

pause