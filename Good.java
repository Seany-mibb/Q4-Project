/**
 * Good.java - Handles item names, pricing variables, and independent inventory stock.
 * Mac did this
 */
public class Good {
    private String name;
    private int basePrice;
    private int currentPrice;
    private int supply; // Tracks the literal stock count at the shop

    public Good(String name, int basePrice, int initialSupply, int placeholder) {
        this.name = name;
        this.basePrice = basePrice;
        this.currentPrice = basePrice; // Starts at base price
        this.supply = 10;              // Default shop stock amount
    }

    public String getName() { return name; }
    public int getSupply() { return supply; }
    public int getCurrentPrice() { return currentPrice; }

    /**
     * Allows BoardGame to push a synchronized, uniform price down to all shops.
     */
    public void setCurrentPrice(int newPrice) {
        this.currentPrice = newPrice;
        if (this.currentPrice < 15) this.currentPrice = 15; // Safe price floor
    }

    /**
     * Used by Buy/Sell: ONLY changes physical shop stock count.
     */
    public void adjustStockCount(int amount) {
        this.supply += amount;
        if (this.supply < 0) this.supply = 0;
    }

    /**
     * Old shiftPrice method - Can be left as is or removed since 
     * we will calculate changes in BoardGame now.
     */
    public void shiftPrice(boolean raisePrice) {
        if (raisePrice) {
            this.currentPrice += (int)(Math.random() * 31) + 20;
        } else {
            this.currentPrice -= (int)(Math.random() * 31) + 20;
            if (this.currentPrice < 15) this.currentPrice = 15; 
        }
    }
}