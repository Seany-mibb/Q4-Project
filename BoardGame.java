import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

/**
 * BoardGame.java - Game manager for Market Traders
 * Turn rules: each player picks ONE action type per turn (Roll, Buy, or Sell),
 * repeats Buy/Sell clicks as needed, then manually End Turns. Skip turns allowed.
 */
public class BoardGame {
    public enum TurnAction { NONE, ROLL, BUY, SELL }

    private static final int BOARD_SIZE = 8;
    
    private int[][] board;
    private ArrayList<Merchant> merchants;
    private ArrayList<Stall> stalls;
    
    private int currentTurnIndex; // 0 to 3
    private int currentRound;     // 1 to 5
    private static final int MAX_ROUNDS = 10;
    private boolean isGameOver;
    private TurnAction currentTurnAction;
    
    private int lastDiceRoll;
    private String statusMessage;
    private String eventMessage;
    private Random random;
    
    public BoardGame() {
        this.board = new int[BOARD_SIZE][BOARD_SIZE];
        this.merchants = new ArrayList<>();
        this.stalls = new ArrayList<>();
        this.currentTurnIndex = 0;
        this.currentRound = 1;
        this.isGameOver = false;
        this.currentTurnAction = TurnAction.NONE;
        this.lastDiceRoll = 0;
        this.statusMessage = "Player 1's turn! Roll, Buy, Sell (one type per turn), then End Turn.";
        this.eventMessage = "Market Condition: Stable";
        this.random = new Random();
        
        initializeGame();
    }
    
    private void initializeGame() {
        merchants.add(new Merchant(1, 0, 0));
        merchants.add(new Merchant(2, 0, 0));
        merchants.add(new Merchant(3, 0, 0));
        merchants.add(new Merchant(4, 0, 0));
        
        stalls.add(new Stall("Silk Stall",  new Good("Silk", 120, 0, 0), 2, 0));
        stalls.add(new Stall("Spice Stall", new Good("Spices", 80, 0, 0), 4, 0));
        stalls.add(new Stall("Silk Stall",  new Good("Silk", 120, 0, 0), 6, 0));
        
        stalls.add(new Stall("Gold Stall",  new Good("Gold", 400, 0, 0), 7, 2));
        stalls.add(new Stall("Jewel Stall", new Good("Jewels", 250, 0, 0), 7, 4));
        stalls.add(new Stall("Gold Stall",  new Good("Gold", 400, 0, 0), 7, 6));
        
        stalls.add(new Stall("Silk Stall",  new Good("Silk", 120, 0, 0), 5, 7));
        stalls.add(new Stall("Spice Stall", new Good("Spices", 80, 0, 0), 3, 7));
        stalls.add(new Stall("Spice Stall", new Good("Spices", 80, 0, 0), 1, 7));
        
        stalls.add(new Stall("Gold Stall",  new Good("Gold", 400, 0, 0), 0, 5));
        stalls.add(new Stall("Jewel Stall", new Good("Jewels", 250, 0, 0), 0, 3));
        stalls.add(new Stall("Jewel Stall", new Good("Jewels", 250, 0, 0), 0, 1));
        
        syncBoardState();
    }
    
    public void syncBoardState() {
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) board[i][j] = 0;
        }
        for (Stall s : stalls) {
            board[s.getGridX()][s.getGridY()] = 9;
        }
        for (Merchant m : merchants) {
            board[m.getGridX()][m.getGridY()] = m.getPlayerNumber();
        }
    }
    
    public boolean canRoll() {
        return !isGameOver && currentTurnAction == TurnAction.NONE;
    }

    public boolean isActivePlayerOnStall() {
        Merchant active = getActiveMerchant();
        return getStallAt(active.getGridX(), active.getGridY()) != null;
    }

    public boolean canBuy() {
        return !isGameOver
            && isActivePlayerOnStall()
            && (currentTurnAction == TurnAction.NONE || currentTurnAction == TurnAction.BUY);
    }

    public boolean canSell() {
        return !isGameOver
            && isActivePlayerOnStall()
            && (currentTurnAction == TurnAction.NONE || currentTurnAction == TurnAction.SELL);
    }

    public TurnAction getCurrentTurnAction() { return currentTurnAction; }

    /**
     * CHOICE 1: Roll and move once. Locks out Buy/Sell for this turn; player must End Turn.
     */
    public void playTurn() {
        if (isGameOver || !canRoll()) return;

        Merchant active = getActiveMerchant();
        currentTurnAction = TurnAction.ROLL;
        lastDiceRoll = active.rollDice();
        active.move(lastDiceRoll);
        syncBoardState();

        statusMessage = "Player " + active.getPlayerNumber() + " rolled a " + lastDiceRoll + "! Press End Turn when ready.";

        Stall landedStall = getStallAt(active.getGridX(), active.getGridY());
        if (landedStall != null) {
            statusMessage += " Landed at " + landedStall.getHostedGood().getName() + " Stall.";
        } else if ((active.getGridX() == 0 || active.getGridX() == 7) && (active.getGridY() == 0 || active.getGridY() == 7)) {
            statusMessage += " Landed on a safe Corner Space.";
        } else {
            statusMessage += " Landed on an event sq.";
            triggerMarketEventForSquare(active.getGridX(), active.getGridY());
        }
    }

    /**
     * CHOICE 2: Buy one unit per click. First click locks Roll/Sell; player End Turns when done.
     */
    public void executeBuy() {
        if (isGameOver || !canBuy()) return;

        if (currentTurnAction == TurnAction.NONE) {
            currentTurnAction = TurnAction.BUY;
        }

        Merchant active = getActiveMerchant();
        Stall stall = getStallAt(active.getGridX(), active.getGridY());

        if (stall != null) {
            Good good = stall.getHostedGood();

            if (good.getSupply() > 0 && active.getWealth() >= good.getCurrentPrice()) {
                active.subtractWealth(good.getCurrentPrice());
                active.addGood(good.getName());
                good.adjustStockCount(-1);
                syncBoardState();
                statusMessage = "Player " + active.getPlayerNumber() + " bought 1 " + good.getName() + ". Click Buy again or End Turn.";
            } else {
                statusMessage = "Player " + active.getPlayerNumber() + ": Cannot buy — out of stock or not enough cash. End Turn or try again.";
            }
        } else {
            statusMessage = "Player " + active.getPlayerNumber() + ": Not on a stall — cannot buy. End Turn or keep trying Buy.";
        }
    }

    /**
     * CHOICE 3: Sell one unit per click. First click locks Roll/Buy; player End Turns when done.
     */
    public void executeSell() {
        if (isGameOver || !canSell()) return;

        if (currentTurnAction == TurnAction.NONE) {
            currentTurnAction = TurnAction.SELL;
        }

        Merchant active = getActiveMerchant();
        Stall stall = getStallAt(active.getGridX(), active.getGridY());

        if (stall != null) {
            Good good = stall.getHostedGood();

            if (active.getInventory().contains(good.getName())) {
                active.removeGood(good.getName());
                active.addWealth(good.getCurrentPrice());
                good.adjustStockCount(1);
                syncBoardState();
                statusMessage = "Player " + active.getPlayerNumber() + " sold 1 " + good.getName() + ". Click Sell again or End Turn.";
            } else {
                statusMessage = "Player " + active.getPlayerNumber() + ": No " + good.getName() + " to sell here. End Turn or keep trying Sell.";
            }
        } else {
            statusMessage = "Player " + active.getPlayerNumber() + ": Not on a stall — cannot sell. End Turn or keep trying Sell.";
        }
    }

    public void nextTurn() {
        currentTurnAction = TurnAction.NONE;
        currentTurnIndex++;

        if (currentTurnIndex >= 4) {
            currentTurnIndex = 0;
            currentRound++;
            if (currentRound > MAX_ROUNDS) {
                executeFinalLiquidation();
                isGameOver = true;
                return;
            }
        }

        statusMessage = "Player " + (currentTurnIndex + 1) + "'s turn! Roll, Buy, Sell (one type per turn), then End Turn.";
        eventMessage = "Market Condition: Stable";
    }
    
    private void triggerMarketEventForSquare(int gx, int gy) {
        String chosenGood = getEventItemType(gx, gy);
        boolean priceGoesUp = random.nextBoolean();
        
        int oldPrice = 0;
        int newPrice = 0;
        
        for (Stall s : stalls) {
            if (s.getHostedGood().getName().equalsIgnoreCase(chosenGood)) {
                oldPrice = s.getHostedGood().getCurrentPrice();
                break; 
            }
        }
        
        int priceChangeAmount = random.nextInt(31) + 20; 
        if (priceGoesUp) {
            newPrice = oldPrice + priceChangeAmount;
        } else {
            newPrice = oldPrice - priceChangeAmount;
        }
        
        for (Stall s : stalls) {
            if (s.getHostedGood().getName().equalsIgnoreCase(chosenGood)) {
                s.getHostedGood().setCurrentPrice(newPrice);
            }
        }
        
        if (priceGoesUp) {
            eventMessage = "EVENT: All " + chosenGood + " Stall prices spiked UP from $" + oldPrice + " to $" + newPrice + "!";
        } else {
            eventMessage = "EVENT: All " + chosenGood + " Stall prices crashed DOWN from $" + oldPrice + " to $" + newPrice + "!";
        }
    }
    
    public String getEventItemType(int i, int j) {
        if (j == 0) {
            if (i == 1) return "Silk";
            if (i == 3) return "Spices";
            if (i == 5) return "Gold";
        }
        if (i == 7) {
            if (j == 1) return "Jewels";
            if (j == 3) return "Silk";
            if (j == 5) return "Spices";
        }
        if (j == 7) {
            if (i == 6) return "Gold";
            if (i == 4) return "Jewels";
            if (i == 2) return "Silk";
        }
        if (i == 0) {
            if (j == 6) return "Spices";
            if (j == 4) return "Gold";
            if (j == 2) return "Jewels";
        }
        return "Spices";
    }
    
    private void executeFinalLiquidation() {
        statusMessage = "Players: Round 5 ended! All inventories liquidated.";
        for (Merchant m : merchants) {
            ArrayList<String> invCopy = new ArrayList<>(m.getInventory());
            for (String goodName : invCopy) {
                int conversionPrice = getGlobalPriceOf(goodName);
                m.removeGood(goodName);
                m.addWealth(conversionPrice);
            }
        }
    }
    
    private int getGlobalPriceOf(String goodName) {
        for (Stall s : stalls) {
            if (s.getHostedGood().getName().equalsIgnoreCase(goodName)) {
                return s.getHostedGood().getCurrentPrice();
            }
        }
        return 50; 
    }
    
    public boolean checkWinCondition() { return isGameOver; }
    public Merchant getWinner() {
        if (!isGameOver) return null;
        Merchant richest = merchants.get(0);
        for (Merchant m : merchants) {
            if (m.getWealth() > richest.getWealth()) richest = m;
        }
        return richest;
    }
    public Stall getStallAt(int gx, int gy) {
        for (Stall s : stalls) {
            if (s.getGridX() == gx && s.getGridY() == gy) return s;
        }
        return null;
    }
    public void updateSprites() {
        for (Merchant m : merchants) m.update();
        for (Stall s : stalls) s.update();
    }
    public Merchant getActiveMerchant() { return merchants.get(currentTurnIndex); }
    public ArrayList<Merchant> getMerchants() { return merchants; }
    public ArrayList<Stall> getStalls() { return stalls; }
    public int getCurrentTurnIndex() { return currentTurnIndex; }
    public int getCurrentRound() { return currentRound; }
    public int getMaxRounds() { return MAX_ROUNDS; }
    public int getLastDiceRoll() { return lastDiceRoll; }
    public String getStatusMessage() { return statusMessage; }
    public String getEventMessage() { return eventMessage; }
    public int[][] getBoard() { return board; }
}