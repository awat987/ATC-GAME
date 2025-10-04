@echo off
echo Starting ATC Game Main Menu...

REM Check if game is compiled
if not exist "out\classes\com\atcgame\MainMenu.class" (
    echo Main Menu not compiled! Run build.bat first.
    pause
    exit /b 1
)

REM Run the main menu
java -cp "out\classes" com.atcgame.MainMenu

pause
