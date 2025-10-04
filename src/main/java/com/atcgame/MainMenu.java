package com.atcgame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Main Menu for ATC Game
 * Provides options to start game or open map editor
 */
public class MainMenu extends JFrame {
    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 600;
    
    public MainMenu() {
        initializeWindow();
        createMenu();
    }
    
    private void initializeWindow() {
        setTitle("ATC Game - Air Traffic Control");
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
    }
    
    private void createMenu() {
        setLayout(new BorderLayout());
        
        // Create main panel with background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                
                // Draw gradient background
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(0, 50, 100),
                    0, getHeight(), new Color(0, 100, 150)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout());
        
        // Title
        JLabel titleLabel = new JLabel("ATC GAME", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 48));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(50, 0, 30, 0));
        
        // Subtitle
        JLabel subtitleLabel = new JLabel("Air Traffic Control", JLabel.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitleLabel.setForeground(Color.LIGHT_GRAY);
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 50, 0));
        
        // Button panel
        JPanel buttonPanel = createButtonPanel();
        
        // Add components
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(subtitleLabel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 100, 100, 100));
        buttonPanel.setOpaque(false);
        
        // Start Game button
        JButton startGameBtn = createMenuButton("Start Game", new Color(0, 150, 0));
        startGameBtn.addActionListener(e -> startGame());
        
        // Start Map Editor button
        JButton mapEditorBtn = createMenuButton("Start Map Editor", new Color(0, 100, 200));
        mapEditorBtn.addActionListener(e -> startMapEditor());
        
        // Exit button
        JButton exitBtn = createMenuButton("Exit", new Color(200, 0, 0));
        exitBtn.addActionListener(e -> System.exit(0));
        
        // Add buttons with spacing
        buttonPanel.add(startGameBtn);
        buttonPanel.add(Box.createVerticalStrut(20));
        buttonPanel.add(mapEditorBtn);
        buttonPanel.add(Box.createVerticalStrut(20));
        buttonPanel.add(exitBtn);
        
        return buttonPanel;
    }
    
    private JButton createMenuButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 20));
        button.setPreferredSize(new Dimension(300, 60));
        button.setMaximumSize(new Dimension(300, 60));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.brighter());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    private void startGame() {
        // Show map selection dialog
        String selectedMap = showMapSelectionDialog();
        if (selectedMap != null) {
            // Hide menu and start game
            setVisible(false);
            
            // Start the game with selected map
            SwingUtilities.invokeLater(() -> {
                ATCGame game = new ATCGame();
                game.startGameWithMap("maps/" + selectedMap);
            });
        }
    }
    
    private void startMapEditor() {
        // Hide menu and start map editor
        setVisible(false);
        
        // Start the map editor
        SwingUtilities.invokeLater(() -> {
            MapEditor editor = new MapEditor();
            editor.setVisible(true);
        });
    }
    
    private String showMapSelectionDialog() {
        // Get list of available maps
        List<String> mapFiles = getAvailableMaps();
        
        if (mapFiles.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "No map files found in the 'maps' folder.\n" +
                "Please create a map using the Map Editor first.",
                "No Maps Available", 
                JOptionPane.WARNING_MESSAGE);
            return null;
        }
        
        // Create map selection dialog
        JDialog dialog = new JDialog(this, "Select Map", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        // Title
        JLabel titleLabel = new JLabel("Select a Map to Load:", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // Map list
        JList<String> mapList = new JList<>(mapFiles.toArray(new String[0]));
        mapList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        mapList.setFont(new Font("Arial", Font.PLAIN, 14));
        
        JScrollPane scrollPane = new JScrollPane(mapList);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Available Maps"));
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton loadBtn = new JButton("Load Map");
        JButton cancelBtn = new JButton("Cancel");
        
        final String[] selectedMap = {null};
        
        loadBtn.addActionListener(e -> {
            String selected = mapList.getSelectedValue();
            if (selected != null) {
                selectedMap[0] = selected;
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Please select a map first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(loadBtn);
        buttonPanel.add(cancelBtn);
        
        // Add components
        dialog.add(titleLabel, BorderLayout.NORTH);
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setVisible(true);
        
        return selectedMap[0];
    }
    
    private List<String> getAvailableMaps() {
        List<String> mapFiles = new ArrayList<>();
        
        File mapsDir = new File("maps");
        System.out.println("Looking for maps in: " + mapsDir.getAbsolutePath());
        System.out.println("Maps directory exists: " + mapsDir.exists());
        
        if (mapsDir.exists() && mapsDir.isDirectory()) {
            File[] files = mapsDir.listFiles();
            System.out.println("Found " + (files != null ? files.length : 0) + " files in maps directory");
            
            if (files != null) {
                for (File file : files) {
                    System.out.println("Found file: " + file.getName());
                    // Accept both .txt files and files without extension (like 'test')
                    if (file.isFile() && (file.getName().toLowerCase().endsWith(".txt") || 
                        (!file.getName().contains(".") && file.length() > 0))) {
                        mapFiles.add(file.getName());
                        System.out.println("Added map: " + file.getName());
                    }
                }
            }
        } else {
            System.out.println("Maps directory does not exist or is not a directory");
        }
        
        System.out.println("Total maps found: " + mapFiles.size());
        return mapFiles;
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // UIManager.setLookAndFeel(UIManager.getSystemLookAndFeel());
            } catch (Exception e) {
                System.out.println("Could not set system look and feel: " + e.getMessage());
            }
            
            MainMenu menu = new MainMenu();
            menu.setVisible(true);
        });
    }
}
