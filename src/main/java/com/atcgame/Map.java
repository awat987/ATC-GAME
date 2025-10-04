package com.atcgame;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Map class for handling ATC game maps
 * Loads map files and provides rendering functionality
 */
public class Map {
    private static final int TILE_SIZE = 64;
    private static final int MAP_WIDTH = 20;
    private static final int MAP_HEIGHT = 15;
    
    private char[][] mapData;
    private int mapWidth;
    private int mapHeight;
    private String mapName;
    
    // Tile textures
    private BufferedImage grassTexture;
    private BufferedImage runwayTexture;
    private BufferedImage taxiwayTexture;
    private BufferedImage airportTexture;
    
    public Map(String mapName) {
        this.mapName = mapName;
        this.mapWidth = MAP_WIDTH;
        this.mapHeight = MAP_HEIGHT;
        this.mapData = new char[MAP_HEIGHT][MAP_WIDTH];
    }
    
    /**
     * Load map from file
     */
    public boolean loadMap(String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                System.out.println("Map file not found: " + filePath);
                return false;
            }
            
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            int row = 0;
            
            System.out.println("Loading map: " + mapName);
            
            while ((line = reader.readLine()) != null && row < MAP_HEIGHT) {
                // Skip comment lines
                if (line.startsWith("#") || line.trim().isEmpty()) {
                    continue;
                }
                
                // Process map data line
                for (int col = 0; col < Math.min(line.length(), MAP_WIDTH); col++) {
                    mapData[row][col] = line.charAt(col);
                }
                row++;
            }
            
            reader.close();
            System.out.println("Map loaded successfully: " + mapName);
            System.out.println("Map size: " + mapWidth + "x" + mapHeight);
            return true;
            
        } catch (IOException e) {
            System.out.println("Error loading map: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Set tile textures
     */
    public void setTextures(BufferedImage grass, BufferedImage runway, 
                          BufferedImage taxiway, BufferedImage airport) {
        this.grassTexture = grass;
        this.runwayTexture = runway;
        this.taxiwayTexture = taxiway;
        this.airportTexture = airport;
    }
    
    /**
     * Render the map
     */
    public void render(Graphics2D g2d) {
        for (int row = 0; row < mapHeight; row++) {
            for (int col = 0; col < mapWidth; col++) {
                char tile = mapData[row][col];
                int x = col * TILE_SIZE;
                int y = row * TILE_SIZE;
                
                renderTile(g2d, tile, x, y);
            }
        }
    }
    
    /**
     * Render individual tile
     */
    private void renderTile(Graphics2D g2d, char tile, int x, int y) {
        BufferedImage texture = null;
        
        switch (tile) {
            case 'G': // Grass
                texture = grassTexture;
                break;
            case 'R': // Runway
                texture = runwayTexture;
                break;
            case 'T': // Taxiway
                texture = taxiwayTexture;
                break;
            case 'A': // Airport building
                texture = airportTexture;
                break;
            default:
                texture = grassTexture; // Default to grass
                break;
        }
        
        if (texture != null) {
            // Scale texture to tile size if needed
            g2d.drawImage(texture, x, y, TILE_SIZE, TILE_SIZE, null);
        } else {
            // Fallback: draw colored rectangle
            g2d.setColor(getTileColor(tile));
            g2d.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        }
    }
    
    /**
     * Get color for tile type (fallback)
     */
    private Color getTileColor(char tile) {
        switch (tile) {
            case 'G': return Color.GREEN;
            case 'R': return Color.GRAY;
            case 'T': return Color.DARK_GRAY;
            case 'A': return Color.BLUE;
            default: return Color.GREEN;
        }
    }
    
    /**
     * Get tile at position
     */
    public char getTileAt(int x, int y) {
        int col = x / TILE_SIZE;
        int row = y / TILE_SIZE;
        
        if (row >= 0 && row < mapHeight && col >= 0 && col < mapWidth) {
            return mapData[row][col];
        }
        return 'G'; // Default to grass
    }
    
    /**
     * Get map dimensions in pixels
     */
    public int getMapWidthPixels() {
        return mapWidth * TILE_SIZE;
    }
    
    public int getMapHeightPixels() {
        return mapHeight * TILE_SIZE;
    }
    
    /**
     * Get tile size
     */
    public int getTileSize() {
        return TILE_SIZE;
    }
    
    /**
     * Get map name
     */
    public String getMapName() {
        return mapName;
    }
    
    /**
     * Debug: Print map to console
     */
    public void printMap() {
        System.out.println("=== Map: " + mapName + " ===");
        for (int row = 0; row < mapHeight; row++) {
            for (int col = 0; col < mapWidth; col++) {
                System.out.print(mapData[row][col]);
            }
            System.out.println();
        }
        System.out.println("=========================");
    }
}
