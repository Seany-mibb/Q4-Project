import java.awt.*;
import java.util.ArrayList;

/**
 * Merchant.java - Handles individual player properties, inventories, and states
 */
public class Merchant extends Sprite {
    private int playerNumber;
    private int wealth;
    private ArrayList<String> inventory;
    private Color playerColor;
    
    private int gridX;
    private int gridY;
    private boolean screenPositionInitialized;

    public Merchant(int playerNumber, int gridX, int gridY) {
        super(0, 0, 28, 28);
        this.playerNumber = playerNumber;
        this.wealth = 1500; 
        this.inventory = new ArrayList<>();
        this.playerColor = getColorForPlayer(playerNumber);
        this.gridX = gridX;
        this.gridY = gridY;
        this.screenPositionInitialized = false;
    }
    
    public int rollDice() {
        return (int)(Math.random() * 6) + 1;
    }
    
    public void addWealth(int amount) { this.wealth += amount; }
    public void subtractWealth(int amount) {
        this.wealth -= amount;
        if (this.wealth < 0) this.wealth = 0;
    }
    
    public int getWealth() { return wealth; }
    public void addGood(String good) { inventory.add(good); }
    public void removeGood(String good) { inventory.remove(good); }
    public ArrayList<String> getInventory() { return inventory; }
    
    /**
     * Loops through raw commodities lists to aggregate output metrics like [3x Jewels, 1x Spices]
     */
    public String getFormattedInventory() {
        if (inventory.isEmpty()) return "[]";
        
        int silkCount = 0;
        int spiceCount = 0;
        int goldCount = 0;
        int jewelCount = 0;
        
        for (String item : inventory) {
            if (item.equalsIgnoreCase("Silk")) silkCount++;
            else if (item.equalsIgnoreCase("Spices")) spiceCount++;
            else if (item.equalsIgnoreCase("Gold")) goldCount++;
            else if (item.equalsIgnoreCase("Jewels")) jewelCount++;
        }
        
        ArrayList<String> formattedParts = new ArrayList<>();
        if (silkCount > 0) formattedParts.add(silkCount + "x Silk");
        if (spiceCount > 0) formattedParts.add(spiceCount + "x Spices");
        if (goldCount > 0) formattedParts.add(goldCount + "x Gold");
        if (jewelCount > 0) formattedParts.add(jewelCount + "x Jewels");
        
        return formattedParts.toString();
    }
    
    public void move(int distance) {
        for (int i = 0; i < distance; i++) {
            if (gridY == 0 && gridX < 7) gridX++;
            else if (gridX == 7 && gridY < 7) gridY++;
            else if (gridY == 7 && gridX > 0) gridX--;
            else if (gridX == 0 && gridY > 0) gridY--;
        }
    }

    public void updateScreenCoords(int boardOffset, int cellSize) {
        int targetScreenX = boardOffset + gridX * cellSize + (cellSize - width) / 2;
        int targetScreenY = boardOffset + gridY * cellSize + (cellSize - height) / 2;
        if (!screenPositionInitialized) {
            snapToPosition(targetScreenX, targetScreenY);
            screenPositionInitialized = true;
        } else {
            setPosition(targetScreenX, targetScreenY);
        }
    }
    
    @Override
    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int drawX = (int) currentX;
        int drawY = (int) currentY;
        
        switch (playerNumber) {
            case 1: drawX -= 12; drawY -= 12; break; // Top-Left quadrant
            case 2: drawX += 12; drawY -= 12; break; // Top-Right quadrant
            case 3: drawX += 12; drawY += 12; break; // Bottom-Right quadrant
            case 4: drawX -= 12; drawY += 12; break; // Bottom-Left quadrant
        }
        
        g2d.setColor(playerColor);
        g2d.fillOval(drawX, drawY, width, height);
        
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(drawX, drawY, width, height);
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        FontMetrics fm = g2d.getFontMetrics();
        String text = String.valueOf(playerNumber);
        int textX = drawX + (width - fm.stringWidth(text)) / 2;
        int textY = drawY + ((height - fm.getAscent() + fm.getDescent()) / 2) + fm.getAscent();
        g2d.drawString(text, textX, textY);
    }
    
    private Color getColorForPlayer(int playerNum) {
        switch(playerNum) {
            case 1: return new Color(255, 100, 100); // Red
            case 2: return new Color(100, 150, 255); // Blue
            case 3: return new Color(100, 255, 100); // Green
            case 4: return new Color(255, 200, 100); // Orange
            default: return Color.GRAY;
        }
    }
    
    public int getPlayerNumber() { return playerNumber; }
    public Color getPlayerColor() { return playerColor; }
    public int getGridX() { return gridX; }
    public int getGridY() { return gridY; }
}