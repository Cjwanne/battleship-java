import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.Random;

/**
 * GUI class for the Battleship game
 * 
 * Provides a graphical user interface for the game
 * 
 * @author [Joanna Uzonwanne]
 * @version 20/03/2025
 */
public class BattleshipGUI extends JFrame
{
    // Game components
    private GameBoard playerBoard;     // Player's board
    private GameBoard computerBoard;   // Computer's board
    private Fleet playerFleet;         // Player's fleet
    private Fleet computerFleet;       // Computer's fleet
    
    // Game state
    private int playerShotsFired;
    private int playerHits;
    private int computerShotsFired;
    private int computerHits;
    private int playerShipsRemaining;
    private int computerShipsRemaining;
    private boolean gameOver;
    private boolean placementPhase;    // Flag for ship placement phase
    private boolean playerTurn;        // Track whose turn it is
    
    // Ship placement state
    private int currentShipIndex;      // Index of ship being placed
    private boolean isHorizontal;      // Orientation of ship being placed
    
    // GUI components
    private JPanel mainPanel;
    private JPanel playerGridPanel;
    private JPanel computerGridPanel;
    private JButton[][] playerButtons;
    private JButton[][] computerButtons;
    private JLabel statusLabel;
    private JLabel playerStatsLabel;
    private JLabel computerStatsLabel;
    private JButton rotateButton;
    private JButton randomPlaceButton;
    
    // Colors
    private final Color WATER_COLOR = new Color(200, 230, 255);
    private final Color SHIP_COLOR = new Color(100, 100, 100);
    private final Color HIT_COLOR = Color.RED;
    private final Color MISS_COLOR = Color.LIGHT_GRAY;
    private final Color SHIP_HIGHLIGHT = new Color(150, 200, 150);
    
    /**
     * Constructor for BattleshipGUI
     */
    public BattleshipGUI()
    {
        super("Battleship Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        
        // Initialize game components
        playerBoard = new GameBoard(10, 10);
        computerBoard = new GameBoard(10, 10);
        playerFleet = new Fleet();
        computerFleet = new Fleet();
        
        // Initialize game state
        playerShotsFired = 0;
        playerHits = 0;
        computerShotsFired = 0;
        computerHits = 0;
        playerShipsRemaining = playerFleet.getShipsPlaced();
        computerShipsRemaining = computerFleet.getShipsPlaced();
        gameOver = false;
        placementPhase = true;   // Start with placement phase
        playerTurn = true;       // Player goes first
        currentShipIndex = 0;    // Start with first ship
        isHorizontal = true;     // Default orientation
        
        // Set up the GUI components
        setupMenuBar();
        setupGamePanel();
        setupControlPanel();
        
        // Start a new game
        startNewGame();
        
        setVisible(true);
    }
    
    /**
     * Sets up the menu bar
     */
    private void setupMenuBar()
    {
        JMenuBar menuBar = new JMenuBar();
        
        // Game menu
        JMenu gameMenu = new JMenu("Game");
        
        JMenuItem newGameManualItem = new JMenuItem("New Game (Manual Placement)");
        newGameManualItem.addActionListener(e -> startNewGameManual());
        
        JMenuItem newGameAutoItem = new JMenuItem("New Game (Auto Placement)");
        newGameAutoItem.addActionListener(e -> startNewGameAuto());
        
        JMenuItem saveGameItem = new JMenuItem("Save Game");
        saveGameItem.addActionListener(e -> saveGame());
        
        JMenuItem loadGameItem = new JMenuItem("Load Game");
        loadGameItem.addActionListener(e -> loadGame());
        
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        
        gameMenu.add(newGameManualItem);
        gameMenu.add(newGameAutoItem);
        gameMenu.addSeparator();
        gameMenu.add(saveGameItem);
        gameMenu.add(loadGameItem);
        gameMenu.addSeparator();
        gameMenu.add(exitItem);
        
        // Help menu
        JMenu helpMenu = new JMenu("Help");
        
        JMenuItem instructionsItem = new JMenuItem("Instructions");
        instructionsItem.addActionListener(e -> showInstructions());
        
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAbout());
        
        helpMenu.add(instructionsItem);
        helpMenu.add(aboutItem);
        
        menuBar.add(gameMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    /**
     * Sets up the main game panel with player and computer grids
     */
    private void setupGamePanel()
    {
        mainPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        
        // Set up player grid
        JPanel playerContainer = new JPanel(new BorderLayout());
        playerGridPanel = new JPanel(new GridLayout(10, 10));
        playerButtons = new JButton[10][10];
        
        // Add row labels (A-J) for player grid
        JPanel playerRowLabels = new JPanel(new GridLayout(10, 1));
        for (int i = 0; i < 10; i++) {
            JLabel label = new JLabel(" " + (char)('A' + i) + " ", JLabel.CENTER);
            playerRowLabels.add(label);
        }
        
        // Add column labels (1-10) for player grid
        JPanel playerColLabels = new JPanel(new GridLayout(1, 10));
        for (int i = 1; i <= 10; i++) {
            JLabel label = new JLabel(Integer.toString(i), JLabel.CENTER);
            playerColLabels.add(label);
        }
        
        // Create player buttons
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                final int row = i;
                final int col = j;
                
                playerButtons[i][j] = new JButton();
                playerButtons[i][j].setPreferredSize(new Dimension(40, 40));
                playerButtons[i][j].setFont(new Font("Arial", Font.BOLD, 16));
                playerButtons[i][j].setBackground(WATER_COLOR);
                
                // Add hover effect and click handler for ship placement
                playerButtons[i][j].addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (placementPhase) {
                            showShipPlacementPreview(row, col);
                        }
                    }
                    
                    @Override
                    public void mouseExited(MouseEvent e) {
                        if (placementPhase) {
                            clearShipPlacementPreview();
                        }
                    }
                });
                
                playerButtons[i][j].addActionListener(e -> handlePlayerGridClick(row, col));
                
                playerGridPanel.add(playerButtons[i][j]);
            }
        }
        
        playerContainer.add(playerRowLabels, BorderLayout.WEST);
        playerContainer.add(playerColLabels, BorderLayout.NORTH);
        playerContainer.add(playerGridPanel, BorderLayout.CENTER);
        playerContainer.add(new JLabel("Your Fleet", JLabel.CENTER), BorderLayout.SOUTH);
        
        // Set up computer grid
        JPanel computerContainer = new JPanel(new BorderLayout());
        computerGridPanel = new JPanel(new GridLayout(10, 10));
        computerButtons = new JButton[10][10];
        
        // Add row labels (A-J) for computer grid
        JPanel computerRowLabels = new JPanel(new GridLayout(10, 1));
        for (int i = 0; i < 10; i++) {
            JLabel label = new JLabel(" " + (char)('A' + i) + " ", JLabel.CENTER);
            computerRowLabels.add(label);
        }
        
        // Add column labels (1-10) for computer grid
        JPanel computerColLabels = new JPanel(new GridLayout(1, 10));
        for (int i = 1; i <= 10; i++) {
            JLabel label = new JLabel(Integer.toString(i), JLabel.CENTER);
            computerColLabels.add(label);
        }
        
        // Create computer buttons
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                final int row = i;
                final int col = j;
                
                computerButtons[i][j] = new JButton();
                computerButtons[i][j].setPreferredSize(new Dimension(40, 40));
                computerButtons[i][j].setFont(new Font("Arial", Font.BOLD, 16));
                computerButtons[i][j].setBackground(WATER_COLOR);
                
                computerButtons[i][j].addActionListener(e -> firePlayerShot(row, col));
                
                computerGridPanel.add(computerButtons[i][j]);
            }
        }
        
        computerContainer.add(computerRowLabels, BorderLayout.WEST);
        computerContainer.add(computerColLabels, BorderLayout.NORTH);
        computerContainer.add(computerGridPanel, BorderLayout.CENTER);
        computerContainer.add(new JLabel("Enemy Fleet", JLabel.CENTER), BorderLayout.SOUTH);
        
        mainPanel.add(playerContainer);
        mainPanel.add(computerContainer);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    /**
     * Sets up the control panel with status and buttons
     */
    private void setupControlPanel()
    {
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Status and stats labels
        statusLabel = new JLabel("Welcome to Battleship Game! Place your ships to begin.");
        playerStatsLabel = new JLabel("Your stats: Shots: 0 | Hits: 0 | Ships: " + playerShipsRemaining);
        computerStatsLabel = new JLabel("Computer stats: Shots: 0 | Hits: 0 | Ships: " + computerShipsRemaining);
        
        // Ship placement controls
        JPanel placementPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rotateButton = new JButton("Rotate Ship (Currently: Horizontal)");
        rotateButton.addActionListener(e -> toggleShipOrientation());
        
        randomPlaceButton = new JButton("Place Ships Randomly");
        randomPlaceButton.addActionListener(e -> placeShipsRandomly());
        
        placementPanel.add(rotateButton);
        placementPanel.add(randomPlaceButton);
        
        // Add components to control panel
        controlPanel.add(statusLabel);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        controlPanel.add(placementPanel);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        controlPanel.add(playerStatsLabel);
        controlPanel.add(computerStatsLabel);
        
        add(controlPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Starts a new game (initial method)
     */
    private void startNewGame()
    {
        // Default to manual placement for the first game
        startNewGameManual();
    }
    
    /**
     * Starts a new game with manual ship placement
     */
    private void startNewGameManual()
    {
        // Reset the game boards
        playerBoard.clearBoard();
        computerBoard.clearBoard();
        
        // Reset the fleets
        playerFleet.resetFleet();
        computerFleet.resetFleet();
        
        // Place computer ships randomly
        computerFleet.placeShipsRandomly(computerBoard);
        
        // Reset game state
        playerShotsFired = 0;
        playerHits = 0;
        computerShotsFired = 0;
        computerHits = 0;
        playerShipsRemaining = playerFleet.getShipsPlaced();
        computerShipsRemaining = computerFleet.getShipsPlaced();
        gameOver = false;
        placementPhase = true;    // Start with placement phase
        playerTurn = true;        // Player goes first
        currentShipIndex = 0;     // Start with first ship
        isHorizontal = true;      // Default orientation
        
        // Update grid display
        updatePlayerGridDisplay();
        updateComputerGridDisplay(false);
        
        // Update status
        statusLabel.setText("New game started! Place your " + playerFleet.getShip(currentShipIndex).getType() + 
                           " (Size: " + playerFleet.getShip(currentShipIndex).getSize() + ")");
        
        // Show placement controls
        rotateButton.setVisible(true);
        randomPlaceButton.setVisible(true);
        
        // Enable/disable appropriate grid
        setPlayerGridEnabled(true);
        setComputerGridEnabled(false);
        
        // Update stats labels
        updateStatsLabels();
    }
    
    /**
     * Starts a new game with automatic ship placement
     */
    private void startNewGameAuto()
    {
        // Reset the game boards
        playerBoard.clearBoard();
        computerBoard.clearBoard();
        
        // Reset the fleets
        playerFleet.resetFleet();
        computerFleet.resetFleet();
        
        // Place ships randomly for both players
        playerFleet.placeShipsRandomly(playerBoard);
        computerFleet.placeShipsRandomly(computerBoard);
        
        // Reset game state
        playerShotsFired = 0;
        playerHits = 0;
        computerShotsFired = 0;
        computerHits = 0;
        playerShipsRemaining = playerFleet.getShipsPlaced();
        computerShipsRemaining = computerFleet.getShipsPlaced();
        gameOver = false;
        placementPhase = false;   // Skip placement phase
        playerTurn = true;        // Player goes first
        
        // Update grid display
        updatePlayerGridDisplay();
        updateComputerGridDisplay(false);
        
        // Update status
        statusLabel.setText("New game started! Ships have been placed randomly. Click on enemy grid to fire a shot.");
        
        // Hide placement controls
        rotateButton.setVisible(false);
        randomPlaceButton.setVisible(false);
        
        // Enable/disable appropriate grid
        setPlayerGridEnabled(false);
        setComputerGridEnabled(true);
        
        // Update stats labels
        updateStatsLabels();
    }
    
    /**
     * Places all ships randomly for the player
     */
    private void placeShipsRandomly()
    {
        if (!placementPhase) {
            return;
        }
        
        // Clear the board and reset the fleet
        playerBoard.clearBoard();
        playerFleet.resetFleet();
        
        // Place ships randomly
        playerFleet.placeShipsRandomly(playerBoard);
        
        // Update display
        updatePlayerGridDisplay();
        
        // End placement phase
        placementPhase = false;
        playerTurn = true;
        
        // Hide placement controls
        rotateButton.setVisible(false);
        randomPlaceButton.setVisible(false);
        
        // Enable/disable appropriate grid
        setPlayerGridEnabled(false);
        setComputerGridEnabled(true);
        
        statusLabel.setText("Ships placed randomly. Click on enemy grid to fire a shot.");
    }
    
    /**
     * Toggle the orientation of the ship being placed
     */
    private void toggleShipOrientation()
    {
        isHorizontal = !isHorizontal;
        rotateButton.setText("Rotate Ship (Currently: " + (isHorizontal ? "Horizontal" : "Vertical") + ")");
    }
    
    /**
     * Handles clicks on the player's grid (for ship placement)
     */
    private void handlePlayerGridClick(int row, int col)
    {
        if (!placementPhase) {
            return;
        }
        
        // Try to place the current ship
        boolean placed = playerFleet.placeShipManually(playerBoard, currentShipIndex, row, col, isHorizontal);
        
        if (placed) {
            // Update display
            updatePlayerGridDisplay();
            
            // Move to next ship
            currentShipIndex++;
            
            // Check if all ships are placed
            if (currentShipIndex >= playerFleet.getAllShips().size()) {
                // End placement phase
                placementPhase = false;
                playerTurn = true;
                
                // Hide placement controls
                rotateButton.setVisible(false);
                randomPlaceButton.setVisible(false);
                
                // Enable/disable appropriate grid
                setPlayerGridEnabled(false);
                setComputerGridEnabled(true);
                
                statusLabel.setText("All ships placed! Click on enemy grid to fire a shot.");
            } else {
                // Update status for next ship
                statusLabel.setText("Place your " + playerFleet.getShip(currentShipIndex).getType() + 
                                  " (Size: " + playerFleet.getShip(currentShipIndex).getSize() + ")");
            }
        } else {
            statusLabel.setText("Cannot place ship at that position. Try again.");
        }
    }
    
    /**
     * Shows a preview of ship placement when hovering over the grid
     */
    private void showShipPlacementPreview(int row, int col)
    {
        if (!placementPhase || currentShipIndex >= playerFleet.getAllShips().size()) {
            return;
        }
        
        clearShipPlacementPreview();
        
        Ship ship = playerFleet.getShip(currentShipIndex);
        int size = ship.getSize();
        
        // Check if placement would be valid
        boolean canPlace = true;
        
        if (isHorizontal) {
            if (col + size > 10) {
                canPlace = false;
            } else {
                for (int j = 0; j < size; j++) {
                    if (playerBoard.hasShip(row, col + j)) {
                        canPlace = false;
                        break;
                    }
                }
            }
            
            // Show preview
            if (col + size <= 10) {
                for (int j = 0; j < size; j++) {
                    playerButtons[row][col + j].setBackground(canPlace ? SHIP_HIGHLIGHT : Color.PINK);
                }
            }
        } else {
            if (row + size > 10) {
                canPlace = false;
            } else {
                for (int i = 0; i < size; i++) {
                    if (playerBoard.hasShip(row + i, col)) {
                        canPlace = false;
                        break;
                    }
                }
            }
            
            // Show preview
            if (row + size <= 10) {
                for (int i = 0; i < size; i++) {
                    playerButtons[row + i][col].setBackground(canPlace ? SHIP_HIGHLIGHT : Color.PINK);
                }
            }
        }
    }
    
    /**
     * Clears the ship placement preview
     */
    private void clearShipPlacementPreview()
    {
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                if (!playerBoard.hasShip(i, j)) {
                    playerButtons[i][j].setBackground(WATER_COLOR);
                } else {
                    playerButtons[i][j].setBackground(SHIP_COLOR);
                }
            }
        }
    }
    
    /**
     * Player fires a shot at the computer's grid
     */
    private void firePlayerShot(int row, int col)
    {
        if (gameOver || placementPhase || !playerTurn) {
            return;
        }
        
        // Check if position has already been targeted
        if (computerBoard.hasBeenShot(row, col)) {
            statusLabel.setText("You've already fired at this position! Try again.");
            return;
        }
        
        // Fire shot
        playerShotsFired++;
        boolean hit = computerBoard.fireShot(row, col);
        
        if (hit) {
            playerHits++;
            Ship hitShip = computerFleet.getShipAt(row, col);
            computerButtons[row][col].setBackground(HIT_COLOR);
            computerButtons[row][col].setText("X");
            
            if (hitShip.isSunk()) {
                computerShipsRemaining--;
                statusLabel.setText("HIT! You've sunk a " + hitShip.getType() + "!");
            } else {
                statusLabel.setText("HIT! You've hit a " + hitShip.getType() + "!");
            }
            
            // Check if all computer ships are sunk
            if (computerFleet.areAllShipsSunk()) {
                gameOver = true;
                statusLabel.setText("Congratulations! You've won in " + playerShotsFired + " shots!");
                JOptionPane.showMessageDialog(this, 
                    "Victory! You've sunk all ships in " + playerShotsFired + " shots!", 
                    "Game Over", 
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        } else {
            computerButtons[row][col].setBackground(MISS_COLOR);
            computerButtons[row][col].setText("O");
            statusLabel.setText("MISS! Computer's turn now.");
        }
        
        // Update stats
        updateStatsLabels();
        
        // Switch to computer's turn
        playerTurn = false;
        
        // Computer's turn (with slight delay)
        Timer timer = new Timer(700, e -> computerFireShot());
        timer.setRepeats(false);
        timer.start();
    }
    
    /**
     * Computer fires a shot at the player's grid
     */
    private void computerFireShot()
    {
        if (gameOver || placementPhase || playerTurn) {
            return;
        }
        
        // Simple AI to select shot coordinates
        int row, col;
        Random random = new Random();
        
        do {
            row = random.nextInt(10);
            col = random.nextInt(10);
        } while (playerBoard.hasBeenShot(row, col));
        
        // Fire shot
        computerShotsFired++;
        boolean hit = playerBoard.fireShot(row, col);
        
        // Update display
        if (hit) {
            computerHits++;
            Ship hitShip = playerFleet.getShipAt(row, col);
            playerButtons[row][col].setBackground(HIT_COLOR);
            playerButtons[row][col].setText("X");
            
            if (hitShip.isSunk()) {
                playerShipsRemaining--;
                statusLabel.setText("Computer hit and sunk your " + hitShip.getType() + "!");
            } else {
                statusLabel.setText("Computer hit your " + hitShip.getType() + "!");
            }
            
            // Check if all player ships are sunk
            if (playerFleet.areAllShipsSunk()) {
                gameOver = true;
                statusLabel.setText("Game over! The computer has defeated you.");
                JOptionPane.showMessageDialog(this, 
                    "Defeat! The computer has sunk all your ships.", 
                    "Game Over", 
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            // If hit, computer gets another turn (with delay)
            Timer timer = new Timer(700, e -> computerFireShot());
            timer.setRepeats(false);
            timer.start();
            return;
        } else {
            playerButtons[row][col].setBackground(MISS_COLOR);
            playerButtons[row][col].setText("O");
            statusLabel.setText("Computer missed! Your turn now.");
        }
        
        // Update stats
        updateStatsLabels();
        
        // Switch back to player's turn
        playerTurn = true;
    }
    
    /**
     * Updates the display of the player's grid
     */
    private void updatePlayerGridDisplay()
    {
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                if (playerBoard.hasShip(i, j)) {
                    playerButtons[i][j].setBackground(SHIP_COLOR);
                } else {
                    playerButtons[i][j].setBackground(WATER_COLOR);
                }
                
                if (playerBoard.hasBeenShot(i, j)) {
                    if (playerBoard.getShotStatus(i, j) == GameBoard.HIT) {
                        playerButtons[i][j].setBackground(HIT_COLOR);
                        playerButtons[i][j].setText("X");
                    } else {
                        playerButtons[i][j].setBackground(MISS_COLOR);
                        playerButtons[i][j].setText("O");
                    }
                } else {
                    playerButtons[i][j].setText("");
                }
            }
        }
    }
    
    /**
     * Updates the display of the computer's grid
     * 
     * @param revealShips Whether to reveal ship positions (for debugging)
     */
    private void updateComputerGridDisplay(boolean revealShips)
    {
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                if (computerBoard.hasBeenShot(i, j)) {
                    if (computerBoard.getShotStatus(i, j) == GameBoard.HIT) {
                        computerButtons[i][j].setBackground(HIT_COLOR);
                        computerButtons[i][j].setText("X");
                    } else {
                        computerButtons[i][j].setBackground(MISS_COLOR);
                        computerButtons[i][j].setText("O");
                    }
                } else {
                    if (revealShips && computerBoard.hasShip(i, j)) {
                        computerButtons[i][j].setBackground(SHIP_HIGHLIGHT);
                    } else {
                        computerButtons[i][j].setBackground(WATER_COLOR);
                    }
                    computerButtons[i][j].setText("");
                }
            }
        }
    }
    
    /**
     * Updates the stats labels
     */
    private void updateStatsLabels()
    {
        playerStatsLabel.setText("Your stats: Shots: " + playerShotsFired + 
                               " | Hits: " + playerHits + 
                               " | Ships: " + playerShipsRemaining);
        
        computerStatsLabel.setText("Computer stats: Shots: " + computerShotsFired + 
                                 " | Hits: " + computerHits + 
                                 " | Ships: " + computerShipsRemaining);
    }
    
    /**
     * Enables or disables the player's grid
     */
    private void setPlayerGridEnabled(boolean enabled)
    {
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                playerButtons[i][j].setEnabled(enabled);
            }
        }
    }
    
    /**
     * Enables or disables the computer's grid
     */
    private void setComputerGridEnabled(boolean enabled)
    {
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                computerButtons[i][j].setEnabled(enabled);
            }
        }
    }
    
    /**
     * Reveals ship positions on the computer's grid (for debugging)
     */
    private void revealShips()
    {
        updateComputerGridDisplay(true);
        statusLabel.setText("Ship positions revealed. This is cheating!");
    }
    
    /**
     * Saves the current game state to a file
     */
    private void saveGame()
    {
        if (playerFleet.getShipsPlaced() == 0 || computerFleet.getShipsPlaced() == 0) {
            JOptionPane.showMessageDialog(this, 
                "No active game to save!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (placementPhase) {
            JOptionPane.showMessageDialog(this, 
                "Cannot save during ship placement phase!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Game");
        
        int userChoice = fileChooser.showSaveDialog(this);
        
        if (userChoice == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            
            // Add .txt extension if not present
            if (!file.getName().toLowerCase().endsWith(".txt")) {
                file = new File(file.getAbsolutePath() + ".txt");
            }
            
            GameIO gameIO = new GameIO(playerBoard, playerFleet);
            boolean success = gameIO.saveGame(file.getAbsolutePath(), playerShotsFired, playerHits, 
                                            computerShotsFired, computerHits, playerShipsRemaining, 
                                            computerShipsRemaining, playerTurn ? 1 : 0);
            
            if (success) {
                statusLabel.setText("Game saved to " + file.getName());
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Error saving game!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Loads a game state from a file
     */
    private void loadGame()
    {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Load Game");
        
        int userChoice = fileChooser.showOpenDialog(this);
        
        if (userChoice == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            
            GameIO gameIO = new GameIO(playerBoard, playerFleet);
            int[] gameState = gameIO.loadGame(file.getAbsolutePath());
            
            if (gameState != null && gameState.length == 7) {
                playerShotsFired = gameState[0];
                playerHits = gameState[1];
                computerShotsFired = gameState[2];
                computerHits = gameState[3];
                playerShipsRemaining = gameState[4];
                computerShipsRemaining = gameState[5];
                playerTurn = (gameState[6] == 1);
                placementPhase = false;
                gameOver = false;
    
                // Update display
                updatePlayerGridDisplay();
                updateComputerGridDisplay(false);
    
                // Check for game over condition
                if (playerShipsRemaining <= 0) {
                    gameOver = true;
                    // Handle computer win scenario
                    System.out.println("Computer wins!");
                    // Add any UI updates for game over here
                } else if (computerShipsRemaining <= 0) {
                    gameOver = true;
                    // Handle player win scenario
                    System.out.println("Player wins!");
                    // Add any UI updates for game over here
                }
            }
        }
    }
    
    /**
     * Shows the game instructions dialog
     */
    private void showInstructions()
    {
        String instructions = 
            "Battleship Game Instructions:\n\n" +
            "1. Setup Phase:\n" +
            "   - Place your ships on your grid manually or randomly\n" +
            "   - For manual placement, select a position and orientation\n\n" +
            "2. Playing the Game:\n" +
            "   - Take turns firing shots at opponent's grid\n" +
            "   - X marks a hit, O marks a miss\n" +
            "   - If you hit a ship, you get another turn\n\n" +
            "3. Winning the Game:\n" +
            "   - Sink all of your opponent's ships to win\n\n" +
            "Ship Types:\n" +
            "   - Carrier (5 squares)\n" +
            "   - Battleship (4 squares)\n" +
            "   - Cruiser (3 squares)\n" +
            "   - Submarine (3 squares)\n" +
            "   - Destroyer (2 squares)";
    
        JOptionPane.showMessageDialog(this,
            instructions,
            "Game Instructions",
            JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Shows the about dialog
     */
    private void showAbout()
    {
        String aboutText = 
            "Battleship Game v3.0\n\n" +
            "A classic naval strategy game implemented in Java\n\n" +
            "Created by: [Joanna Uzonwanne]\n" +
            "© " + java.time.Year.now().getValue() + " All Rights Reserved";
    
        JOptionPane.showMessageDialog(this,
            aboutText,
            "About Battleship Game",
            JOptionPane.INFORMATION_MESSAGE);
    }
}