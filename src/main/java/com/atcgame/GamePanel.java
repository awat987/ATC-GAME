package com.atcgame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.util.HashMap;
import java.util.Map;

/**
 * Game Panel that handles rendering and game logic
 */
public class GamePanel extends JPanel implements ActionListener {
    private static final int TARGET_FPS = 60;
    private static final int DELAY = 1000 / TARGET_FPS;
    
    private Timer gameTimer;
    private boolean isRunning = false;
    private Map<String, BufferedImage> assets;
    private int gameWidth, gameHeight;
    private com.atcgame.Map gameMap;
    
    // Game state
    private boolean[] keysPressed = new boolean[256];
    
    // Debug system
    private boolean debugMode = false;
    private long frameCount = 0;
    private long lastFpsTime = 0;
    private int currentFps = 0;
    private long lastFrameTime = 0;
    private long frameTime = 0;
    private long lastConsoleOutput = 0;
    private boolean consoleDebugEnabled = true;
    
    public GamePanel() {
        initializePanel();
        loadAssets();
        loadMap();
        printStartupInfo();
    }
    
    private void initializePanel() {
        setPreferredSize(new Dimension(ATCGame.WINDOW_WIDTH, ATCGame.WINDOW_HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        setDoubleBuffered(true);
        
        // Initialize game dimensions
        gameWidth = ATCGame.WINDOW_WIDTH;
        gameHeight = ATCGame.WINDOW_HEIGHT;
        
        // Initialize assets map
        assets = new HashMap<>();
    }
    
    private void loadAssets() {
        System.out.println("Loading game assets...");
        
        // Load airplane texture
        loadAsset("airplane", "Assets/Airplane.png");
        
        // Load ground textures
        loadAsset("grass", "Assets/Grass.png");
        loadAsset("runway", "Assets/Runway.png");
        loadAsset("taxiway", "Assets/Taxiway.png");
        
        System.out.println("Assets loaded successfully!");
    }
    
    private void loadMap() {
        loadMap("maps/grass_map.txt");
    }
    
    public void loadMap(String mapPath) {
        System.out.println("Loading game map from: " + mapPath);
        gameMap = new com.atcgame.Map("Custom Map");
        
        // Load the specified map
        boolean mapLoaded = gameMap.loadMap(mapPath);
        if (mapLoaded) {
            // Set textures for the map
            gameMap.setTextures(
                assets.get("grass"),
                assets.get("runway"),
                assets.get("taxiway"),
                assets.get("airplane") // Using airplane as airport building for now
            );
            
            System.out.println("Map loaded successfully!");
            gameMap.printMap(); // Debug: print map to console
        } else {
            System.out.println("Failed to load map!");
        }
    }
    
    private void loadAsset(String name, String path) {
        try {
            File file = new File(path);
            if (file.exists()) {
                BufferedImage image = ImageIO.read(file);
                assets.put(name, image);
                System.out.println("Loaded asset: " + name + " from " + path);
            } else {
                System.out.println("Asset not found: " + path);
            }
        } catch (IOException e) {
            System.out.println("Error loading asset " + name + ": " + e.getMessage());
        }
    }
    
    public void startGameLoop() {
        if (!isRunning) {
            isRunning = true;
            gameTimer = new Timer(DELAY, this);
            gameTimer.start();
            System.out.println("Game loop started!");
        }
    }
    
    public void stopGameLoop() {
        if (isRunning) {
            isRunning = false;
            if (gameTimer != null) {
                gameTimer.stop();
            }
            System.out.println("Game loop stopped!");
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (isRunning) {
            update();
            repaint();
        }
    }
    
    private void update() {
        // Update frame timing for FPS calculation
        long currentTime = System.currentTimeMillis();
        frameTime = currentTime - lastFrameTime;
        lastFrameTime = currentTime;
        frameCount++;
        
        // Calculate FPS every second
        if (currentTime - lastFpsTime >= 1000) {
            currentFps = (int) (frameCount * 1000 / (currentTime - lastFpsTime));
            frameCount = 0;
            lastFpsTime = currentTime;
        }
        
        // Handle input
        if (keysPressed[KeyEvent.VK_ESCAPE]) {
            System.exit(0);
        }
        
        // Toggle debug mode with F1 key
        if (keysPressed[KeyEvent.VK_F1]) {
            debugMode = !debugMode;
            keysPressed[KeyEvent.VK_F1] = false; // Prevent rapid toggling
            System.out.println("DEBUG MODE: " + (debugMode ? "ON" : "OFF"));
        }
        
        // Toggle console debug with F2 key
        if (keysPressed[KeyEvent.VK_F2]) {
            consoleDebugEnabled = !consoleDebugEnabled;
            keysPressed[KeyEvent.VK_F2] = false;
            System.out.println("CONSOLE DEBUG: " + (consoleDebugEnabled ? "ON" : "OFF"));
        }
        
        // Continuous console debug output
        if (consoleDebugEnabled) {
            long consoleTime = System.currentTimeMillis();
            if (consoleTime - lastConsoleOutput >= 1000) { // Every second
                printContinuousDebugInfo();
                lastConsoleOutput = consoleTime;
            }
        }
        
        // Debug console output (only when debug mode is on)
        if (debugMode && frameCount % 60 == 0) { // Print debug info every second
            printDebugInfo();
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        // Enable anti-aliasing for smoother graphics
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        
        render(g2d);
    }
    
    private void render(Graphics2D g2d) {
        // Clear screen
        g2d.setColor(Color.BLACK);
        g2d.fillRect(0, 0, gameWidth, gameHeight);
        
        // Render map
        if (gameMap != null) {
            gameMap.render(g2d);
        }
        
        // Render game objects
        renderGameObjects(g2d);
        
        // Render UI
        renderUI(g2d);
    }
    
    
    private void renderGameObjects(Graphics2D g2d) {
        // No game objects for now - just the clean map
        // Later we can add aircraft, vehicles, etc.
    }
    
    private void renderUI(Graphics2D g2d) {
        // Render game title
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        g2d.drawString("ATC Game - Air Traffic Control", 20, 40);
        
        // Render instructions
        g2d.setFont(new Font("Arial", Font.PLAIN, 16));
        g2d.drawString("Press ESC to exit", 20, gameHeight - 60);
        g2d.drawString("Press F1 to toggle debug overlay", 20, gameHeight - 40);
        g2d.drawString("Press F2 to toggle console debug", 20, gameHeight - 20);
        
        // Render debug overlay if enabled
        if (debugMode) {
            renderDebugOverlay(g2d);
        }
    }
    
    public void handleKeyPress(int keyCode) {
        if (keyCode >= 0 && keyCode < keysPressed.length) {
            keysPressed[keyCode] = true;
        }
    }
    
    public void handleKeyRelease(int keyCode) {
        if (keyCode >= 0 && keyCode < keysPressed.length) {
            keysPressed[keyCode] = false;
        }
    }
    
    private void printDebugInfo() {
        System.out.println("=== ATC Game Debug Info ===");
        System.out.println("FPS: " + currentFps);
        System.out.println("Frame Time: " + frameTime + "ms");
        System.out.println("Assets Loaded: " + assets.size());
        System.out.println("Window Size: " + gameWidth + "x" + gameHeight);
        System.out.println("Debug Mode: " + (debugMode ? "ON" : "OFF"));
        System.out.println("Game Running: " + isRunning);
        System.out.println("Assets:");
        for (String assetName : assets.keySet()) {
            BufferedImage img = assets.get(assetName);
            System.out.println("  - " + assetName + ": " + img.getWidth() + "x" + img.getHeight());
        }
        System.out.println("==========================");
    }
    
    private void renderDebugOverlay(Graphics2D g2d) {
        // Create semi-transparent background for debug info
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRect(10, 10, 300, 200);
        
        // Set debug text color and font
        g2d.setColor(Color.GREEN);
        g2d.setFont(new Font("Courier New", Font.BOLD, 12));
        
        int yOffset = 30;
        int lineHeight = 15;
        
        // Debug information
        g2d.drawString("=== DEBUG INFO ===", 20, yOffset);
        yOffset += lineHeight;
        
        g2d.drawString("FPS: " + currentFps, 20, yOffset);
        yOffset += lineHeight;
        
        g2d.drawString("Frame Time: " + frameTime + "ms", 20, yOffset);
        yOffset += lineHeight;
        
        g2d.drawString("Assets: " + assets.size(), 20, yOffset);
        yOffset += lineHeight;
        
        g2d.drawString("Window: " + gameWidth + "x" + gameHeight, 20, yOffset);
        yOffset += lineHeight;
        
        g2d.drawString("Game Running: " + isRunning, 20, yOffset);
        yOffset += lineHeight;
        
        yOffset += 5;
        g2d.drawString("Assets Details:", 20, yOffset);
        yOffset += lineHeight;
        
        // List each asset with dimensions
        for (String assetName : assets.keySet()) {
            BufferedImage img = assets.get(assetName);
            g2d.drawString(assetName + ": " + img.getWidth() + "x" + img.getHeight(), 20, yOffset);
            yOffset += lineHeight;
        }
        
        // Instructions
        g2d.setColor(Color.YELLOW);
        g2d.drawString("Press F1 to toggle debug", 20, yOffset + 10);
        g2d.drawString("Press F2 to toggle console debug", 20, yOffset + 25);
    }
    
    private void printStartupInfo() {
        System.out.println("==========================================");
        System.out.println("    ATC GAME - AIR TRAFFIC CONTROL");
        System.out.println("==========================================");
        System.out.println("Game initialized successfully!");
        System.out.println("Window size: " + gameWidth + "x" + gameHeight);
        System.out.println("Assets loaded: " + assets.size());
        System.out.println("Console debug: " + (consoleDebugEnabled ? "ENABLED" : "DISABLED"));
        System.out.println("==========================================");
        System.out.println("CONTROLS:");
        System.out.println("  F1 - Toggle on-screen debug overlay");
        System.out.println("  F2 - Toggle console debug output");
        System.out.println("  ESC - Exit game");
        System.out.println("==========================================");
        System.out.println("Starting game loop...");
        System.out.println();
    }
    
    private void printContinuousDebugInfo() {
        System.out.println("[" + getCurrentTimeString() + "] FPS: " + currentFps + 
                         " | Frame Time: " + frameTime + "ms" + 
                         " | Assets: " + assets.size() + 
                         " | Debug Overlay: " + (debugMode ? "ON" : "OFF"));
    }
    
    private String getCurrentTimeString() {
        return java.time.LocalTime.now().toString().substring(0, 8);
    }
}
