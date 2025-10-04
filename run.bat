@echo off
echo Starting ATC Game...

REM Check if game is compiled
if not exist "out\classes\com\atcgame\ATCGame.class" (
    echo Game not compiled! Run build.bat first.
    pause
    exit /b 1
)

REM Run the game
java -cp "out\classes" com.atcgame.ATCGame

pause
