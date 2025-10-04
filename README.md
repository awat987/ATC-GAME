# ATC Game - Air Traffic Control

A 2D Air Traffic Control game built in Java with a standalone window launcher.

## Features

- Standalone Java application (no HTML/browser required)
- 2D graphics using Java Swing
- Asset loading system for game textures
- 60 FPS game loop
- Keyboard input handling

## Assets

The game loads the following assets from the `Assets/` folder:
- `Airplane.png` - Aircraft texture
- `Grass.png` - Ground/grass texture
- `Runway.png` - Airport runway
- `Taxiway.png` - Airport taxiway

## How to Run

1. **Build the game:**
   ```
   build.bat
   ```

2. **Run the game:**
   ```
   run.bat
   ```

## Controls

- **ESC** - Exit the game

## Project Structure

```
Java game/
├── src/main/java/com/atcgame/
│   ├── ATCGame.java          # Main game class and window
│   └── GamePanel.java        # Game rendering and logic
├── Assets/
│   ├── Airplane.png
│   ├── Grass.png
│   ├── Runway.png
│   └── Taxiway.png
├── build.bat                 # Build script
├── run.bat                   # Run script
└── README.md
```

## Development

The game uses Java Swing for the window and graphics. The main game loop runs at 60 FPS and handles:
- Asset loading and rendering
- Input processing
- Game state updates

## Future Features

- Aircraft movement and control
- Air traffic control commands
- Multiple aircraft management
- Airport layout customization
- Weather effects
- Sound effects
