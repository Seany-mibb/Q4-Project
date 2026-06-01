import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

/**
 * Screen.java - JPanel GUI handling rendering loops, clicks, animations, and audio.
 */
public class Screen extends JPanel {
    private static final int GRID_SIZE = 8;
    private static final int CELL_SIZE = 75;
    private static final int BOARD_OFFSET = 60;
    
    private GameState gameState;
    private BoardGame game;
    private Timer animationTimer;
    
    private JButton startButton;
    private JButton rollButton;
    private JButton buyButton;
    private JButton sellButton;
    private JButton endTurnButton;
    private JButton restartButton;
    
    public Screen() {
        this.gameState = GameState.START_MENU;
        setLayout(null);
        setBackground(new Color(245, 245, 245));
        initStartMenu();
        
        animationTimer = new Timer(16, e -> {
            if (game != null) {
                game.updateSprites();
                for (Merchant m : game.getMerchants()) {
                    m.updateScreenCoords(BOARD_OFFSET, CELL_SIZE);
                }
                for (Stall s : game.getStalls()) {
                    s.updateScreenPosition(BOARD_OFFSET, CELL_SIZE);
                }
            }
            repaint();
        });
        animationTimer.start();
        
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_F1) {
                    gameState = GameState.END_SCREEN;
                    cleanControlButtons();
                    initEndScreenUI();
                    repaint();
                }
            }
        });
    }
    
    private void playSound(String soundPath) {
        try {
            File file = new File(soundPath);
            if (file.exists()) {
                Clip clip = AudioSystem.getClip();
                clip.open(AudioSystem.getAudioInputStream(file));
                clip.start();
            } else {
                System.out.println("[Sound Triggered]: " + soundPath + " (WAV asset file not found)");
            }
        } catch (Exception e) {
            System.out.println("Audio clip resource failed to load.");
        }
    }
    
    private void initStartMenu() {
        cleanControlButtons();
        startButton = new JButton("START TRADING");
        startButton.setBounds(500, 450, 220, 60);
        startButton.setFont(new Font("Arial", Font.BOLD, 18));
        startButton.setBackground(Color.WHITE);
        startButton.setForeground(Color.BLACK);
        startButton.setFocusPainted(false);
        startButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        startButton.addActionListener(e -> startGame());
        add(startButton);
    }
    
    private void startGame() {
        remove(startButton);
        game = new BoardGame();
        gameState = GameState.PLAYING;
        initGameplayUI();
        requestFocusInWindow(); 
        repaint();
    }
    
    private void initGameplayUI() {
        cleanControlButtons();
        int panelX = BOARD_OFFSET + GRID_SIZE * CELL_SIZE + 40;
        
        rollButton = new JButton("Roll Dice");
        rollButton.setBounds(panelX, 350, 140, 40);
        rollButton.setBackground(Color.WHITE);
        rollButton.setForeground(Color.BLACK);
        rollButton.setFont(new Font("Arial", Font.BOLD, 14));
        rollButton.addActionListener(e -> {
            game.playTurn();
            playSound("move.wav");
            updateActionButtons();
        });
        
        buyButton = new JButton("Buy Good");
        buyButton.setBounds(panelX, 405, 140, 40);
        buyButton.setBackground(Color.WHITE);
        buyButton.setForeground(Color.BLACK);
        buyButton.addActionListener(e -> {
            game.executeBuy();
            playSound("trade.wav");
            updateActionButtons();
        });
        
        sellButton = new JButton("Sell Good");
        sellButton.setBounds(panelX + 155, 405, 140, 40);
        sellButton.setBackground(Color.WHITE);
        sellButton.setForeground(Color.BLACK);
        sellButton.addActionListener(e -> {
            game.executeSell();
            playSound("trade.wav");
            updateActionButtons();
        });
        
        endTurnButton = new JButton("End Turn");
        endTurnButton.setBounds(panelX + 155, 350, 140, 40);
        endTurnButton.setBackground(Color.WHITE);
        endTurnButton.setForeground(Color.BLACK);
        endTurnButton.addActionListener(e -> {
            if (game.checkWinCondition()) {
                gameState = GameState.END_SCREEN;
                cleanControlButtons();
                initEndScreenUI();
            } else {
                game.nextTurn();
                if (game.checkWinCondition()) {
                    gameState = GameState.END_SCREEN;
                    cleanControlButtons();
                    initEndScreenUI();
                } else {
                    updateActionButtons();
                }
            }
            requestFocusInWindow();
        });
        
        add(rollButton);
        add(buyButton);
        add(sellButton);
        add(endTurnButton);
        updateActionButtons();
    }

    private void updateActionButtons() {
        if (game == null || rollButton == null) return;
        rollButton.setEnabled(game.canRoll());
        buyButton.setEnabled(game.canBuy());
        sellButton.setEnabled(game.canSell());
        endTurnButton.setEnabled(!game.checkWinCondition());
    }
    
    private void initEndScreenUI() {
        restartButton = new JButton("RESTART GAME");
        restartButton.setBounds(490, 550, 220, 60);
        restartButton.setFont(new Font("Arial", Font.BOLD, 18));
        restartButton.setBackground(Color.WHITE);
        restartButton.setForeground(Color.BLACK);
        restartButton.setFocusPainted(false);
        restartButton.addActionListener(e -> {
            remove(restartButton);
            gameState = GameState.START_MENU;
            initStartMenu();
            repaint();
        });
        add(restartButton);
    }
    
    private void cleanControlButtons() {
        if (startButton != null) remove(startButton);
        if (rollButton != null) remove(rollButton);
        if (buyButton != null) remove(buyButton);
        if (sellButton != null) remove(sellButton);
        if (endTurnButton != null) remove(endTurnButton);
        if (restartButton != null) remove(restartButton);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        switch(gameState) {
            case START_MENU: drawStartMenu(g2d); break;
            case PLAYING: drawGameBoard(g2d); break;
            case END_SCREEN: drawEndScreen(g2d); break;
        }
    }
    
    private void drawStartMenu(Graphics2D g) {
        g.setColor(new Color(40, 45, 62));
        g.fillRect(0, 0, getWidth(), getHeight());
        
        g.setColor(new Color(255, 215, 0));
        g.setFont(new Font("Georgia", Font.BOLD, 55));
        FontMetrics fm = g.getFontMetrics();
        g.drawString("MARKET TRADERS", (getWidth() - fm.stringWidth("MARKET TRADERS")) / 2, 160);
        
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.ITALIC, 18));
        String sub = "A 4-Player Dynamic Economic Board Simulation";
        g.drawString(sub, (getWidth() - g.getFontMetrics().stringWidth(sub)) / 2, 210);
        
        g.setColor(new Color(255, 255, 255, 30));
        g.fillRoundRect(250, 260, 700, 160, 15, 15);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("HOW TO PLAY (5-ROUND INTENSE RACE):", 270, 290);
        g.setFont(new Font("Arial", Font.PLAIN, 13));
        g.drawString("• All players start at top-left (0,0) and roll the dice to loop the perimeter.", 270, 315);
        g.drawString("• Land on shops to buy/sell inventory. Prices remain FIXED during transaction trades!", 270, 335);
        g.drawString("• Land on color-coded Event Squares to randomly trigger specific commodity price shifts!", 270, 355);
        g.drawString("• At the end of Round 5, assets automatically liquidate. The merchant with the most cash wins!", 270, 375);
    }
    
    private void drawGameBoard(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, getWidth(), getHeight());
        
        // Draw 8x8 Board Array Canvas Track layout
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                int cellX = BOARD_OFFSET + i * CELL_SIZE;
                int cellY = BOARD_OFFSET + j * CELL_SIZE;
                
                if (i == 0 || i == 7 || j == 0 || j == 7) {
                    if ((i == 0 || i == 7) && (j == 0 || j == 7)) {
                        g.setColor(new Color(210, 210, 210)); // Safe Corner Squares
                        g.fillRect(cellX, cellY, CELL_SIZE, CELL_SIZE);
                    } else if (game.getStallAt(i, j) != null) {
                        g.setColor(new Color(245, 240, 230)); // Shop Stall background
                        g.fillRect(cellX, cellY, CELL_SIZE, CELL_SIZE);
                    } else {
                        // Dynamic item-specific Event Square styling updates
                        String eventItem = game.getEventItemType(i, j);
                        g.setColor(getEventColor(eventItem));
                        g.fillRect(cellX, cellY, CELL_SIZE, CELL_SIZE);
                        
                        // Render exact item category tags inside square paths
                        g.setColor(new Color(40, 40, 40));
                        g.setFont(new Font("Arial", Font.BOLD, 10));
                        String label = eventItem.toUpperCase() + " EVT";
                        FontMetrics fm = g.getFontMetrics();
                        int labelX = cellX + (CELL_SIZE - fm.stringWidth(label)) / 2;
                        g.drawString(label, labelX, cellY + 42);
                    }
                } else {
                    g.setColor(new Color(255, 255, 255)); // Void interior panel grid cells
                    g.fillRect(cellX, cellY, CELL_SIZE, CELL_SIZE);
                }
                g.setColor(new Color(200, 200, 200));
                g.drawRect(cellX, cellY, CELL_SIZE, CELL_SIZE);
            }
        }
        
        for (Stall s : game.getStalls()) s.draw(g);
        for (Merchant m : game.getMerchants()) m.draw(g);
        
        drawSidebarHUD(g);
    }
    
    /**
     * Supplies matching pastel hues to distinguish layout spaces visually
     */
    private Color getEventColor(String itemType) {
        switch (itemType) {
            case "Silk":   return new Color(255, 215, 230); // Soft Pink
            case "Spices": return new Color(220, 245, 220); // Soft Green
            case "Gold":   return new Color(255, 245, 200); // Soft Gold
            case "Jewels": return new Color(215, 235, 255); // Soft Blue
            default:       return new Color(240, 240, 240);
        }
    }
    
    private void drawSidebarHUD(Graphics2D g) {
        int sidebarX = BOARD_OFFSET + GRID_SIZE * CELL_SIZE + 40;
        
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 22));
        g.drawString("MARKET OVERVIEW", sidebarX, 45);
        
        g.setColor(new Color(50, 50, 50));
        g.fillRoundRect(sidebarX + 270, 20, 150, 30, 5, 5);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 13));
        int displayRound = Math.min(game.getCurrentRound(), game.getMaxRounds());
        g.drawString("ROUND " + displayRound + " / " + game.getMaxRounds(), sidebarX + 290, 40);
        
        g.setColor(new Color(230, 240, 250));
        g.fillRoundRect(sidebarX, 65, 420, 45, 8, 8);
        g.setColor(new Color(0, 50, 150));
        g.setFont(new Font("Arial", Font.BOLD, 12));
        g.drawString(game.getStatusMessage(), sidebarX + 15, 91);
        
        g.setColor(new Color(253, 242, 218));
        g.fillRoundRect(sidebarX, 120, 420, 40, 8, 8);
        g.setColor(new Color(180, 90, 0));
        g.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 11));
        g.drawString(game.getEventMessage(), sidebarX + 15, 144);
        
        Merchant active = game.getActiveMerchant();
        g.setColor(active.getPlayerColor());
        g.fillRect(sidebarX, 175, 12, 25);
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Player " + active.getPlayerNumber() + "'s Turn", sidebarX + 20, 194);
        
        int startY = 225;
        for (Merchant m : game.getMerchants()) {
            g.setColor(new Color(245, 245, 245));
            g.fillRect(sidebarX, startY, 420, 25);
            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", m == active ? Font.BOLD : Font.PLAIN, 12));
            g.drawString("Player " + m.getPlayerNumber() + " Cash:", sidebarX + 10, startY + 17);
            g.drawString("$" + m.getWealth(), sidebarX + 110, startY + 17);
            g.setFont(new Font("Arial", Font.PLAIN, 11));
            g.drawString("Inventory: " + m.getFormattedInventory(), sidebarX + 185, startY + 17);
            
            startY += 30;
        }
    }
    
    private void drawEndScreen(Graphics2D g) {
        g.setColor(new Color(30, 30, 40));
        g.fillRect(0, 0, getWidth(), getHeight());
        
        g.setColor(Color.YELLOW);
        g.setFont(new Font("Arial", Font.BOLD, 60));
        FontMetrics fm = g.getFontMetrics();
        g.drawString("GAME OVER", (getWidth() - fm.stringWidth("GAME OVER")) / 2, 160);
        
        Merchant winner = (game != null) ? game.getWinner() : null;
        String winText = (winner != null) ? "Grand Merchant Winner: Player " + winner.getPlayerNumber() : "Game Terminated Early";
        
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 26));
        g.drawString(winText, (getWidth() - g.getFontMetrics().stringWidth(winText)) / 2, 250);
        
        if (game != null) {
            g.setFont(new Font("Arial", Font.PLAIN, 16));
            int orderY = 320;
            g.drawString("--- FINAL CAPITAL STANDINGS (Liquidation Complete) ---", (getWidth() - g.getFontMetrics().stringWidth("--- FINAL CAPITAL STANDINGS (Liquidation Complete) ---")) / 2, 290);
            for (Merchant m : game.getMerchants()) {
                String scoreStr = "Player " + m.getPlayerNumber() + " Final Total Liquid Wealth: $" + m.getWealth();
                g.drawString(scoreStr, (getWidth() - g.getFontMetrics().stringWidth(scoreStr)) / 2, orderY);
                orderY += 35;
            }
        }
    }
    
    private enum GameState {
        START_MENU, PLAYING, END_SCREEN
    }
}