@echo off
echo Building ATC Game...

REM Create output directory
if not exist "out" mkdir out
if not exist "out\classes" mkdir out\classes

REM Compile Java source files
javac -d out\classes -cp "src\main\java" src\main\java\com\atcgame\*.java

if %ERRORLEVEL% EQU 0 (
    echo Build successful!
    echo.
    echo To run the game, use: run.bat
) else (
    echo Build failed!
    pause
)
