package com.atcgame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;

/**
 * Map Editor for ATC Game
 * Visual map creation and editing tool
 */
public class MapEditor extends JFrame {
    private static final int WINDOW_WIDTH = 1400;
    private static final int WINDOW_HEIGHT = 900;
    private static final int TILE_SIZE = 32; // Smaller tiles for editor
    private static final int MAP_WIDTH = 20;
    private static final int MAP_HEIGHT = 15;
    
    private char[][] mapData;
    private int[][] rotationData; // Store rotation for each tile (0, 90, 180, 270 degrees)
    private char selectedTile = 'G'; // Default to grass
    private int selectedRotation = 0; // Default rotation
    private MapEditorPanel editorPanel;
    private JLabel statusLabel;
    private JLabel tileInfoLabel;
    
    // Hover preview
    private int hoverX = -1;
    private int hoverY = -1;
    
    // Tile textures
    private java.util.Map<String, BufferedImage> textures;
    
    public MapEditor() {
        initializeWindow();
        initializeMap();
        loadTextures();
        createUI();
    }
    
    private void initializeWindow() {
        setTitle("ATC Game - Map Editor");
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);
    }
    
    private void initializeMap() {
        mapData = new char[MAP_HEIGHT][MAP_WIDTH];
        rotationData = new int[MAP_HEIGHT][MAP_WIDTH];
        // Initialize with grass
        for (int row = 0; row < MAP_HEIGHT; row++) {
            for (int col = 0; col < MAP_WIDTH; col++) {
                mapData[row][col] = 'G';
                rotationData[row][col] = 0;
            }
        }
    }
    
    private void loadTextures() {
        textures = new java.util.HashMap<>();
        
        // Load textures
        loadTexture("grass", "Assets/Grass.png");
        loadTexture("runway", "Assets/Runway.png");
        loadTexture("taxiway", "Assets/Taxiway.png");
        loadTexture("airplane", "Assets/Airplane.png");
        
        System.out.println("Map Editor: Loaded " + textures.size() + " textures");
    }
    
    private void loadTexture(String name, String path) {
        try {
            File file = new File(path);
            if (file.exists()) {
                BufferedImage image = ImageIO.read(file);
                textures.put(name, image);
                System.out.println("Loaded texture: " + name);
            } else {
                System.out.println("Texture not found: " + path);
            }
        } catch (IOException e) {
            System.out.println("Error loading texture " + name + ": " + e.getMessage());
        }
    }
    
    private void createUI() {
        setLayout(new BorderLayout());
        
        // Create editor panel
        editorPanel = new MapEditorPanel();
        add(editorPanel, BorderLayout.CENTER);
        
        // Create control panel
        createControlPanel();
        
        // Create status bar
        createStatusBar();
        
        // Add key listener for R key rotation
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                System.out.println("Key pressed: " + e.getKeyChar() + " (Code: " + e.getKeyCode() + ")");
                if (e.getKeyCode() == KeyEvent.VK_R) {
                    rotateSelectedTile();
                }
            }
        });
        
        // Make sure the frame can receive key events
        setFocusable(true);
        requestFocus();
        
        // Also add key listener to the editor panel
        editorPanel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                System.out.println("Panel key pressed: " + e.getKeyChar() + " (Code: " + e.getKeyCode() + ")");
                if (e.getKeyCode() == KeyEvent.VK_R) {
                    rotateSelectedTile();
                }
            }
        });
        
        // Add a global key listener using KeyStroke
        editorPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("R"), "rotate");
        editorPanel.getActionMap().put("rotate", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.out.println("Action map triggered!");
                rotateSelectedTile();
            }
        });
    }
    
    private void createControlPanel() {
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new FlowLayout());
        controlPanel.setBorder(BorderFactory.createTitledBorder("Map Editor Controls"));
        
        // Tile selection buttons
        JButton grassBtn = createTileButton("Grass", 'G', Color.GREEN);
        JButton runwayBtn = createTileButton("Runway", 'R', Color.GRAY);
        JButton taxiwayBtn = createTileButton("Taxiway", 'T', Color.DARK_GRAY);
        JButton airportBtn = createTileButton("Airport", 'A', Color.BLUE);
        
        controlPanel.add(grassBtn);
        controlPanel.add(runwayBtn);
        controlPanel.add(taxiwayBtn);
        controlPanel.add(airportBtn);
        
        // Rotation controls
        JLabel rotationLabel = new JLabel("Rotation:");
        controlPanel.add(rotationLabel);
        
        JButton rotate0Btn = createRotationButton("0°", 0);
        JButton rotate90Btn = createRotationButton("90°", 90);
        JButton rotate180Btn = createRotationButton("180°", 180);
        JButton rotate270Btn = createRotationButton("270°", 270);
        
        controlPanel.add(rotate0Btn);
        controlPanel.add(rotate90Btn);
        controlPanel.add(rotate180Btn);
        controlPanel.add(rotate270Btn);
        
        // Action buttons
        JButton clearBtn = new JButton("Clear Map");
        clearBtn.addActionListener(e -> clearMap());
        
        JButton saveBtn = new JButton("Save Map");
        saveBtn.addActionListener(e -> saveMap());
        
        JButton loadBtn = new JButton("Load Map");
        loadBtn.addActionListener(e -> loadMap());
        
        controlPanel.add(clearBtn);
        controlPanel.add(saveBtn);
        controlPanel.add(loadBtn);
        
        add(controlPanel, BorderLayout.NORTH);
    }
    
    private JButton createTileButton(String name, char tile, Color color) {
        JButton button = new JButton(name);
        button.setBackground(color);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.addActionListener(e -> {
            selectedTile = tile;
            updateStatus();
        });
        return button;
    }
    
    private JButton createRotationButton(String name, int rotation) {
        JButton button = new JButton(name);
        button.setBackground(Color.LIGHT_GRAY);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.addActionListener(e -> {
            selectedRotation = rotation;
            updateStatus();
        });
        return button;
    }
    
    private void createStatusBar() {
        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createLoweredBevelBorder());
        
        statusLabel = new JLabel("Selected: Grass (G) | Click to place tiles");
        tileInfoLabel = new JLabel("Map: 20x15 | Tiles: 32x32");
        
        statusPanel.add(statusLabel, BorderLayout.WEST);
        statusPanel.add(tileInfoLabel, BorderLayout.EAST);
        
        add(statusPanel, BorderLayout.SOUTH);
    }
    
    private void updateStatus() {
        String tileName = getTileName(selectedTile);
        statusLabel.setText("Selected: " + tileName + " (" + selectedTile + ") | Rotation: " + selectedRotation + "° | Click to place tiles");
    }
    
    private String getTileName(char tile) {
        switch (tile) {
            case 'G': return "Grass";
            case 'R': return "Runway";
            case 'T': return "Taxiway";
            case 'A': return "Airport";
            default: return "Unknown";
        }
    }
    
    private void rotateSelectedTile() {
        selectedRotation = (selectedRotation + 90) % 360;
        updateStatus();
        editorPanel.repaint();
        System.out.println("R key pressed! Rotated selected tile to " + selectedRotation + "°");
    }
    
    private void clearMap() {
        for (int row = 0; row < MAP_HEIGHT; row++) {
            for (int col = 0; col < MAP_WIDTH; col++) {
                mapData[row][col] = 'G';
                rotationData[row][col] = 0;
            }
        }
        editorPanel.repaint();
        System.out.println("Map cleared");
    }
    
    private void saveMap() {
        JFileChooser fileChooser = new JFileChooser("maps");
        fileChooser.setDialogTitle("Save Map");
        fileChooser.setSelectedFile(new File("my_map.txt"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                PrintWriter writer = new PrintWriter(file);
                writer.println("# ATC Game Map File");
                writer.println("# Generated by Map Editor");
                writer.println("# Map dimensions: " + MAP_WIDTH + "x" + MAP_HEIGHT + " tiles");
                writer.println();
                
                for (int row = 0; row < MAP_HEIGHT; row++) {
                    for (int col = 0; col < MAP_WIDTH; col++) {
                        writer.print(mapData[row][col]);
                    }
                    writer.println();
                }
                
                writer.close();
                JOptionPane.showMessageDialog(this, "Map saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                System.out.println("Map saved to: " + file.getAbsolutePath());
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error saving map: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void loadMap() {
        JFileChooser fileChooser = new JFileChooser("maps");
        fileChooser.setDialogTitle("Load Map");
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                String line;
                int row = 0;
                
                // Clear map first
                clearMap();
                
                while ((line = reader.readLine()) != null && row < MAP_HEIGHT) {
                    if (line.startsWith("#") || line.trim().isEmpty()) {
                        continue;
                    }
                    
                    for (int col = 0; col < Math.min(line.length(), MAP_WIDTH); col++) {
                        mapData[row][col] = line.charAt(col);
                    }
                    row++;
                }
                
                reader.close();
                editorPanel.repaint();
                JOptionPane.showMessageDialog(this, "Map loaded successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                System.out.println("Map loaded from: " + file.getAbsolutePath());
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error loading map: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // Inner class for the editor panel
    private class MapEditorPanel extends JPanel {
        public MapEditorPanel() {
            setPreferredSize(new Dimension(MAP_WIDTH * TILE_SIZE, MAP_HEIGHT * TILE_SIZE));
            setBackground(Color.BLACK);
            setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
            setFocusable(true);
            
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int col = e.getX() / TILE_SIZE;
                    int row = e.getY() / TILE_SIZE;
                    
                    if (row >= 0 && row < MAP_HEIGHT && col >= 0 && col < MAP_WIDTH) {
                        mapData[row][col] = selectedTile;
                        rotationData[row][col] = selectedRotation;
                        repaint();
                        System.out.println("Placed " + selectedTile + " at (" + col + ", " + row + ") with rotation " + selectedRotation + "°");
                    }
                }
            });
            
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int col = e.getX() / TILE_SIZE;
                    int row = e.getY() / TILE_SIZE;
                    
                    if (row >= 0 && row < MAP_HEIGHT && col >= 0 && col < MAP_WIDTH) {
                        hoverX = col;
                        hoverY = row;
                    } else {
                        hoverX = -1;
                        hoverY = -1;
                    }
                    repaint();
                }
            });
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            
            // Enable anti-aliasing
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Draw grid
            drawGrid(g2d);
            
            // Draw tiles
            drawTiles(g2d);
            
            // Draw hover preview
            drawHoverPreview(g2d);
        }
        
        private void drawGrid(Graphics2D g2d) {
            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(1));
            
            // Draw vertical lines
            for (int col = 0; col <= MAP_WIDTH; col++) {
                int x = col * TILE_SIZE;
                g2d.drawLine(x, 0, x, MAP_HEIGHT * TILE_SIZE);
            }
            
            // Draw horizontal lines
            for (int row = 0; row <= MAP_HEIGHT; row++) {
                int y = row * TILE_SIZE;
                g2d.drawLine(0, y, MAP_WIDTH * TILE_SIZE, y);
            }
        }
        
        private void drawTiles(Graphics2D g2d) {
            for (int row = 0; row < MAP_HEIGHT; row++) {
                for (int col = 0; col < MAP_WIDTH; col++) {
                    char tile = mapData[row][col];
                    int rotation = rotationData[row][col];
                    int x = col * TILE_SIZE;
                    int y = row * TILE_SIZE;
                    
                    drawTile(g2d, tile, x, y, rotation);
                }
            }
        }
        
        private void drawTile(Graphics2D g2d, char tile, int x, int y, int rotation) {
            BufferedImage texture = null;
            Color color = Color.GREEN;
            
            switch (tile) {
                case 'G': // Grass
                    texture = textures.get("grass");
                    color = Color.GREEN;
                    break;
                case 'R': // Runway
                    texture = textures.get("runway");
                    color = Color.GRAY;
                    break;
                case 'T': // Taxiway
                    texture = textures.get("taxiway");
                    color = Color.DARK_GRAY;
                    break;
                case 'A': // Airport
                    texture = textures.get("airplane");
                    color = Color.BLUE;
                    break;
            }
            
            if (texture != null) {
                // Apply rotation
                if (rotation != 0) {
                    g2d.translate(x + TILE_SIZE/2, y + TILE_SIZE/2);
                    g2d.rotate(Math.toRadians(rotation));
                    g2d.drawImage(texture, -TILE_SIZE/2, -TILE_SIZE/2, TILE_SIZE, TILE_SIZE, null);
                    g2d.rotate(-Math.toRadians(rotation));
                    g2d.translate(-(x + TILE_SIZE/2), -(y + TILE_SIZE/2));
                } else {
                    g2d.drawImage(texture, x, y, TILE_SIZE, TILE_SIZE, null);
                }
            } else {
                g2d.setColor(color);
                g2d.fillRect(x, y, TILE_SIZE, TILE_SIZE);
            }
            
            // Draw tile border
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(1));
            g2d.drawRect(x, y, TILE_SIZE, TILE_SIZE);
        }
        
        private void drawHoverPreview(Graphics2D g2d) {
            if (hoverX >= 0 && hoverY >= 0 && hoverX < MAP_WIDTH && hoverY < MAP_HEIGHT) {
                int x = hoverX * TILE_SIZE;
                int y = hoverY * TILE_SIZE;
                
                // Set transparency for preview
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
                
                // Draw preview tile
                drawTile(g2d, selectedTile, x, y, selectedRotation);
                
                // Reset transparency
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                
                // Draw preview border (highlighted)
                g2d.setColor(Color.YELLOW);
                g2d.setStroke(new BasicStroke(3));
                g2d.drawRect(x, y, TILE_SIZE, TILE_SIZE);
            }
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
        try {
            // UIManager.setLookAndFeel(UIManager.getSystemLookAndFeel());
        } catch (Exception e) {
            System.out.println("Could not set system look and feel: " + e.getMessage());
        }
            
            MapEditor editor = new MapEditor();
            editor.setVisible(true);
        });
    }
}
