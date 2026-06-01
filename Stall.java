import java.awt.*;

/**
 * Stall.java - Subclass of Sprite representing static market stalls
 */
public class Stall extends Sprite {
    private String specialty;
    private Good hostedGood;
    private int gridX;
    private int gridY;

    public Stall(String specialty, Good good, int gridX, int gridY) {
        super(0, 0, 70, 70); // Slightly smaller than cell size for margin padding
        this.specialty = specialty;
        this.hostedGood = good;
        this.gridX = gridX;
        this.gridY = gridY;
    }

    public void updateScreenPosition(int boardOffset, int cellSize) {
        int targetX = boardOffset + gridX * cellSize + (cellSize - width) / 2;
        int targetY = boardOffset + gridY * cellSize + (cellSize - height) / 2;
        snapToPosition(targetX, targetY);
    }

    @Override
    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        // Draw Stall Background Block
        g2d.setColor(new Color(230, 200, 160));
        g2d.fillRect((int)currentX, (int)currentY, width, height);
        g2d.setColor(new Color(139, 69, 19));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRect((int)currentX, (int)currentY, width, height);

        // Draw Texts
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 11));
        g2d.drawString(specialty, (int)currentX + 6, (int)currentY + 22);
        
        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        g2d.drawString(hostedGood.getName(), (int)currentX + 6, (int)currentY + 42);
        g2d.setColor(new Color(0, 120, 0));
        g2d.drawString("$" + hostedGood.getCurrentPrice() + " (S:" + hostedGood.getSupply() + ")", (int)currentX + 6, (int)currentY + 58);
    }

    public int getGridX() { return gridX; }
    public int getGridY() { return gridY; }
    public Good getHostedGood() { return hostedGood; }
}