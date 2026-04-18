@echo off
setlocal enabledelayedexpansion

echo =====================================================
echo  Laboratory Equipment Tracking System - Build
echo =====================================================

:: ---- JDK location ----
set "JAVA_BIN=C:\Program Files\Java\jdk-17\bin"
set "JAVAC=%JAVA_BIN%\javac.exe"
set "JAR=%JAVA_BIN%\jar.exe"
set "JAVA=%JAVA_BIN%\java.exe"

if not exist "%JAVAC%" (
    echo ERROR: JDK 17 not found at %JAVA_BIN%
    echo        Edit the JAVA_BIN line in this file to point to your JDK.
    pause & exit /b 1
)

:: ---- directories ----
if not exist lib  mkdir lib
if not exist out  mkdir out
if not exist dist mkdir dist

:: ---- download H2 if not already present ----
if not exist lib\h2.jar (
    echo Downloading H2 database JAR...
    powershell -NoProfile -Command ^
        "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/h2database/h2/2.2.224/h2-2.2.224.jar' -OutFile 'lib\h2.jar'"
    if not exist lib\h2.jar (
        echo ERROR: Download failed. Check your internet connection.
        pause & exit /b 1
    )
    echo H2 downloaded OK.
) else (
    echo H2 already present, skipping download.
)

:: ---- build sources.txt with quoted forward-slash paths ----
:: (javac @-files treat backslash as escape char, so we use forward slashes)
echo Collecting source files...
if exist sources.txt del sources.txt
for /r src %%f in (*.java) do (
    set "fp=%%f"
    set "fp=!fp:\=/!"
    echo "!fp!">> sources.txt
)

:: ---- compile ----
echo Compiling Java sources...
set "H2CP=%~dp0lib/h2.jar"
set "OUTDIR=%~dp0out"
"%JAVAC%" -encoding UTF-8 -cp "%H2CP%" -d "%OUTDIR%" @sources.txt
if %errorlevel% neq 0 (
    echo ERROR: Compilation failed.
    del sources.txt
    pause & exit /b 1
)
del sources.txt
echo Compilation OK.

:: ---- extract H2 into out\ to build one self-contained fat JAR ----
echo Packaging...
pushd out
"%JAR%" xf ..\lib\h2.jar
if exist META-INF\MANIFEST.MF del META-INF\MANIFEST.MF
popd

echo Main-Class: com.labtrack.Main> manifest.txt
"%JAR%" --create --file dist\LabTracker.jar --manifest manifest.txt -C out .
del manifest.txt

if exist dist\LabTracker.jar (
    echo.
    echo =====================================================
    echo  BUILD SUCCESSFUL
    echo  Output : dist\LabTracker.jar
    echo  Run    : run.bat
    echo =====================================================
) else (
    echo ERROR: JAR creation failed.
    pause & exit /b 1
)

pause
