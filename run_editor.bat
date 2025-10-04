@echo off
echo Starting ATC Map Editor...

REM Check if game is compiled
if not exist "out\classes\com\atcgame\MapEditor.class" (
    echo Map Editor not compiled! Run build.bat first.
    pause
    exit /b 1
)

REM Run the map editor
java -cp "out\classes" com.atcgame.MapEditor

pause
