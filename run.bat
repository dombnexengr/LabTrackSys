@echo off
set JAVAW="C:\Program Files\Java\jdk-17\bin\javaw.exe"

if not exist dist\LabTracker.jar (
    echo LabTracker.jar not found.
    echo Run build.bat first, then try again.
    pause & exit /b 1
)

:: javaw runs without a console window — just the GUI
start "" %JAVAW% -jar dist\LabTracker.jar
