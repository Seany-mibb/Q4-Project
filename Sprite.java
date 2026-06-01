import java.awt.*;

/**
 * Sprite.java - Abstract parent class for all game objects
 * Defines common properties and methods for rendering and positioning
 */
public abstract class Sprite {
    protected int x; // Current pixel X coordinate (or target coordinate)
    protected int y; // Current pixel Y coordinate (or target coordinate)
    protected int width;
    protected int height;
    
    // Smooth animation tracking variables
    protected double currentX;
    protected double currentY;
    protected boolean animating;

    public Sprite(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.currentX = x;
        this.currentY = y;
        this.width = width;
        this.height = height;
        this.animating = false;
    }
    
    public abstract void draw(Graphics g);
    
    public int[] getPosition() {
        return new int[]{x, y};
    }
    
    /** Sets target pixel position; sprite slides in a straight line via update(). */
    public void setPosition(int newX, int newY) {
        if (this.x == newX && this.y == newY) return;
        this.x = newX;
        this.y = newY;
        animating = true;
    }

    /** Places sprite instantly with no slide (used for first draw / static objects). */
    public void snapToPosition(int newX, int newY) {
        this.x = newX;
        this.y = newY;
        this.currentX = newX;
        this.currentY = newY;
        this.animating = false;
    }
    
    /**
     * Smoothly interpolates the current graphic position toward the target x, y
     */
    public void update() {
        if (Math.abs(currentX - x) > 0.5 || Math.abs(currentY - y) > 0.5) {
            animating = true;
            currentX += (x - currentX) * 0.18;
            currentY += (y - currentY) * 0.18;
        } else {
            currentX = x;
            currentY = y;
            animating = false;
        }
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public boolean isAnimating() { return animating; }
}