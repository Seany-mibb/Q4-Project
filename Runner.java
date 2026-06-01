import javax.swing.*;

/**
 * Runner.java - Entry point for Market Traders board game
 * Creates the main window and starts the game
 * Mac did this
 */
public class Runner {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Market Traders");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.setSize(1200, 800);
        frame.setLocationRelativeTo(null);
        
        Screen gameScreen = new Screen();
        frame.add(gameScreen);
        
        frame.setVisible(true);
    }
}