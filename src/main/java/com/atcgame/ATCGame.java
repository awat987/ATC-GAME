package com.atcgame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * Main ATC (Air Traffic Control) Game Class
 * Creates a standalone window for the 2D ATC game
 */
public class ATCGame extends JFrame {
    public static final int WINDOW_WIDTH = 1200;
    public static final int WINDOW_HEIGHT = 800;
    private static final String GAME_TITLE = "ATC Game - Air Traffic Control";
    
    private GamePanel gamePanel;
    private boolean isRunning = false;
    
    public ATCGame() {
        initializeWindow();
        initializeGame();
    }
    
    private void initializeWindow() {
        setTitle(GAME_TITLE);
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);
        
        // Center the window on screen
        setLocationRelativeTo(null);
        
        // Set window icon (optional)
        try {
            Image icon = ImageIO.read(new File("Assets/Airplane.png"));
            setIconImage(icon);
        } catch (IOException e) {
            System.out.println("Could not load window icon: " + e.getMessage());
        }
    }
    
    private void initializeGame() {
        gamePanel = new GamePanel();
        add(gamePanel);
        
        // Add window listener for proper cleanup
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                stopGame();
                System.exit(0);
            }
        });
        
        // Add key listener for game controls
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                gamePanel.handleKeyPress(e.getKeyCode());
            }
            
            @Override
            public void keyReleased(KeyEvent e) {
                gamePanel.handleKeyRelease(e.getKeyCode());
            }
        });
        
        setFocusable(true);
        requestFocus();
    }
    
    public void startGame() {
        isRunning = true;
        setVisible(true);
        gamePanel.startGameLoop();
    }
    
    public void startGameWithMap(String mapPath) {
        isRunning = true;
        setVisible(true);
        gamePanel.loadMap(mapPath);
        gamePanel.startGameLoop();
    }
    
    public void stopGame() {
        isRunning = false;
        if (gamePanel != null) {
            gamePanel.stopGameLoop();
        }
    }
    
    public static void main(String[] args) {
        // Set system look and feel for better appearance
        try {
            // UIManager.setLookAndFeel(UIManager.getSystemLookAndFeel());
        } catch (Exception e) {
            System.out.println("Could not set system look and feel: " + e.getMessage());
        }
        
        SwingUtilities.invokeLater(() -> {
            ATCGame game = new ATCGame();
            game.startGame();
        });
    }
}
