/**
 * Battleship Game - Main class to run the game
 * 
 * This is the main class for the Battleship game implementation.
 * It handles the menu system and coordinates between different game components.
 * Features include AI/Computer opponent and manual ship placement.
 * 
 * @author [Joanna Uzonwanne]
 * @version 20/03/2025
 */
import java.util.Scanner;

public class BattleshipGame {
    private GameBoard playerBoard;      // Player's board
    private GameBoard computerBoard;    // Computer's board
    private Fleet playerFleet;          // Player's fleet
    private Fleet computerFleet;        // Computer's fleet
    private Display display;            // Display for the game
    private GameIO gameIO;              // IO operations
    private PlayerStats playerStats;    // Player statistics
    private PlayerStats computerStats;  // Computer statistics
    private boolean gameOver;           // Game over flag
    private boolean playerTurn;         // Track whose turn it is
    private Scanner scanner;            // Scanner for user input
    
    /**
     * Constructor for the BattleshipGame class
     * Initializes game components and starts the game
     */
    public BattleshipGame() {
        playerBoard = new GameBoard(10, 10);    // Player's board
        computerBoard = new GameBoard(10, 10);  // Computer's board
        playerFleet = new Fleet();              // Player's fleet
        computerFleet = new Fleet();            // Computer's fleet
        display = new Display(playerBoard, computerBoard);
        gameIO = new GameIO(playerBoard, playerFleet);
        playerStats = new PlayerStats(playerFleet.getShipsPlaced());
        computerStats = new PlayerStats(computerFleet.getShipsPlaced());
        gameOver = false;
        playerTurn = true;  // Player goes first
        scanner = new Scanner(System.in); // Initialize scanner for input
        
        display.showWelcomeMessage();
        display.showInstructions();
        showMainMenu();
    }
    
    /**
     * Displays the main menu and handles user input
     */
    public void showMainMenu() {
        boolean exit = false;
        
        while (!exit) {
            System.out.println("\n=== BATTLESHIPS GAME MENU ===");
            System.out.println("1. Start New Game (Place Ships Manually)");
            System.out.println("2. Start New Game (Auto Place Ships)");
            System.out.println("3. Fire Shot");
            System.out.println("4. View Your Grid");
            System.out.println("5. View Computer Grid");
            System.out.println("6. View Game Statistics");
            System.out.println("7. Save Game");
            System.out.println("8. Load Game");
            System.out.println("9. Exit");
            System.out.print("Enter your choice (1-9): ");
            
            int choice = getUserChoice(1, 9);
            
            switch (choice) {
                case 1:
                    startNewGameManualPlacement();
                    break;
                case 2:
                    startNewGameAutoPlacement();
                    break;
                case 3:
                    if (playerTurn) {
                        playerFireShot();
                    } else {
                        System.out.println("It's the computer's turn to fire. Press ENTER to continue.");
                        scanner.nextLine();
                        computerFireShot();
                    }
                    break;
                case 4:
                    viewPlayerGrid();
                    break;
                case 5:
                    viewComputerGrid();
                    break;
                case 6:
                    viewGameStats();
                    break;
                case 7:
                    saveGame();
                    break;
                case 8:
                    loadGame();
                    break;
                case 9:
                    exit = true;
                    System.out.println("Thank you for playing Battleships!");
                    break;
            }
            
            if (gameOver) {
                boolean playerWon = computerFleet.areAllShipsSunk();
                display.showGameOverMessage(playerWon);
                System.out.println("Press ENTER to start a new game...");
                scanner.nextLine();
                startNewGameAutoPlacement();
            }
        }
    }
    
    /**
     * Starts a new game with manual ship placement
     */
    private void startNewGameManualPlacement() {
        // Reset the game boards
        playerBoard.clearBoard();
        computerBoard.clearBoard();
        
        // Reset the fleets
        playerFleet.resetFleet();
        computerFleet.resetFleet();
        
        // Reset statistics
        playerStats.resetStats();
        computerStats.resetStats();
        
        // Place computer ships randomly
        computerFleet.placeShipsRandomly(computerBoard);
        
        // Manual placement for player
        System.out.println("\nNew game started! You will now place your ships.");
        System.out.println("For each ship, enter the row (A-J), column (1-10), and orientation (H/V).");
        
        for (int i = 0; i < playerFleet.getAllShips().size(); i++) {
            Ship ship = playerFleet.getShip(i);
            boolean placed = false;
            
            while (!placed) {
                System.out.println("\nPlacing " + ship.getType() + " (Size: " + ship.getSize() + ")");
                display.showBoard(playerBoard, true);  // Show player's board with ships
                
                System.out.print("Enter row (A-J): ");
                char rowChar = getUserRowInput();
                int row = rowChar - 'A';
                
                System.out.print("Enter column (1-10): ");
                int col = getUserChoice(1, 10) - 1;
                
                System.out.print("Enter orientation (H for horizontal, V for vertical): ");
                boolean isHorizontal = getUserOrientationInput();
                
                placed = playerFleet.placeShipManually(playerBoard, i, row, col, isHorizontal);
                
                if (!placed) {
                    System.out.println("Cannot place ship at that position. Please try again.");
                }
            }
        }
        
        // Reset game over flag
        gameOver = false;
        
        // Player goes first
        playerTurn = true;
        
        System.out.println("\nAll ships placed successfully!");
        System.out.println("Use the 'Fire Shot' option to start playing.");
        
        // Display the board
        display.showBoard(playerBoard, true);
    }
    
    /**
     * Starts a new game with automatic ship placement
     */
    private void startNewGameAutoPlacement() {
        // Reset the game boards
        playerBoard.clearBoard();
        computerBoard.clearBoard();
        
        // Reset the fleets
        playerFleet.resetFleet();
        computerFleet.resetFleet();
        
        // Reset statistics
        playerStats.resetStats();
        computerStats.resetStats();
        
        // Place ships randomly for both players
        playerFleet.placeShipsRandomly(playerBoard);
        computerFleet.placeShipsRandomly(computerBoard);
        
        // Reset game over flag
        gameOver = false;
        
        // Player goes first
        playerTurn = true;
        
        System.out.println("\nNew game started! Ships have been placed randomly.");
        System.out.println("Use the 'Fire Shot' option to start playing.");
        
        // Display the board
        display.showBoard(playerBoard, true);
    }
    
    /**
     * Handles the firing of a shot by the player
     */
    private void playerFireShot() {
        if (computerFleet.getShipsPlaced() == 0) {
            System.out.println("\nPlease start a new game first!");
            return;
        }
        
        System.out.println("\n=== FIRE SHOT ===");
        display.showBoard(computerBoard, false);  // Show computer's board (hiding ships)
        
        System.out.print("Enter row (A-J): ");
        char rowChar = getUserRowInput();
        int row = rowChar - 'A';
        
        System.out.print("Enter column (1-10): ");
        int col = getUserChoice(1, 10) - 1;
        
        // Check if position has already been targeted
        if (computerBoard.hasBeenShot(row, col)) {
            System.out.println("You've already fired at this position! Try again.");
            return;
        }
        
        playerStats.incrementShotsFired();
        boolean hit = computerBoard.fireShot(row, col);
        
        if (hit) {
            playerStats.incrementHits();
            Ship hitShip = computerFleet.getShipAt(row, col);
            System.out.println("HIT! You've hit a " + hitShip.getType() + "!");
            
            if (hitShip.isSunk()) {
                System.out.println("You've sunk a " + hitShip.getType() + "!");
                computerStats.decrementShipsRemaining();
            }
            
            // Check if all computer ships are sunk
            if (computerFleet.areAllShipsSunk()) {
                gameOver = true;
                return;
            }
        } else {
            System.out.println("MISS! Better luck next time.");
        }
        
        // Switch to computer's turn
        playerTurn = false;
        
        System.out.println("\nComputer's turn to fire. Press ENTER to continue.");
        scanner.nextLine();
        
        // Computer fires automatically
        computerFireShot();
    }
    
    /**
     * Handles the firing of a shot by the computer AI
     */
    private void computerFireShot() {
        if (playerFleet.getShipsPlaced() == 0) {
            System.out.println("\nPlease start a new game first!");
            return;
        }
        
        System.out.println("\n=== COMPUTER'S TURN ===");
        
        // Use AI to select shot
        int[] shotCoords = computerFleet.selectAIShot(playerBoard);
        int row = shotCoords[0];
        int col = shotCoords[1];
        
        computerStats.incrementShotsFired();
        boolean hit = playerBoard.fireShot(row, col);
        
        // Convert row number to letter for display
        char rowChar = (char) ('A' + row);
        
        System.out.println("Computer fires at " + rowChar + (col + 1));
        
        if (hit) {
            computerStats.incrementHits();
            Ship hitShip = playerFleet.getShipAt(row, col);
            System.out.println("HIT! Computer hit your " + hitShip.getType() + "!");
            
            boolean shipSunk = false;
            if (hitShip.isSunk()) {
                System.out.println("Computer sunk your " + hitShip.getType() + "!");
                shipSunk = true;
                playerStats.decrementShipsRemaining();
            }
            
            // Register the hit for AI targeting
            computerFleet.registerAIHit(row, col, shipSunk);
            
            // Check if all player ships are sunk
            if (playerFleet.areAllShipsSunk()) {
                gameOver = true;
                return;
            }
        } else {
            System.out.println("MISS! Computer missed.");
        }
        
        // Switch back to player's turn
        playerTurn = true;
        
        // Display updated player's board
        display.showBoard(playerBoard, true);
    }
    
    /**
     * Displays the current state of the player's game board
     */
    private void viewPlayerGrid() {
        System.out.println("\n=== YOUR BOARD ===");
        System.out.println("Shots fired by computer: " + computerStats.getShotsFired());
        display.showBoard(playerBoard, true);
    }
    
    /**
     * Displays the current state of the computer's game board
     */
    private void viewComputerGrid() {
        System.out.println("\n=== COMPUTER'S BOARD ===");
        System.out.println("Your shots fired: " + playerStats.getShotsFired());
        
        // Option to show ship positions (for debugging)
        System.out.print("Do you want to reveal ship positions? (Y/N): ");
        boolean revealShips = getUserYesNoInput();
        
        display.showBoard(computerBoard, revealShips);
    }
    
    /**
     * Displays the current game statistics
     */
    private void viewGameStats() {
        display.showGameStats(playerStats, computerStats);
    }
    
    /**
     * Saves the current game state to a file
     */
    private void saveGame() {
        if (playerFleet.getShipsPlaced() == 0 || computerFleet.getShipsPlaced() == 0) {
            System.out.println("\nNo active game to save! Please start a new game first.");
            return;
        }
        
        System.out.println("\n=== SAVE GAME ===");
        System.out.print("Enter filename to save: ");
        String filename = scanner.nextLine();
        
        if (filename.isEmpty()) {
            filename = "battleship_save.txt";
        }
        
        // Include game statistics in save file
        boolean success = gameIO.saveGame(filename, playerStats.getShotsFired(), 
                                        playerStats.getHits(), computerStats.getShotsFired(), 
                                        computerStats.getHits(), playerStats.getShipsRemaining(), 
                                        computerStats.getShipsRemaining(), playerTurn ? 1 : 0);
        
        if (success) {
            System.out.println("Game successfully saved to " + filename);
        } else {
            System.out.println("Error saving game! Please try again.");
        }
    }
    
    /**
     * Loads a previously saved game from a file
     */
    private void loadGame() {
        System.out.println("\n=== LOAD GAME ===");
        System.out.print("Enter filename to load: ");
        String filename = scanner.nextLine();
        
        if (filename.isEmpty()) {
            filename = "battleship_save.txt";
        }
        
        int[] gameState = gameIO.loadGame(filename);
        
        if (gameState != null && gameState.length == 7) {
            playerStats.setShotsFired(gameState[0]);
            playerStats.setHits(gameState[1]);
            computerStats.setShotsFired(gameState[2]);
            computerStats.setHits(gameState[3]);
            playerStats.setShipsRemaining(gameState[4]);
            computerStats.setShipsRemaining(gameState[5]);
            playerTurn = gameState[6] == 1;
            
            gameOver = playerFleet.areAllShipsSunk() || computerFleet.areAllShipsSunk();
            System.out.println("Game successfully loaded from " + filename);
            
            System.out.println("\nYour board:");
            display.showBoard(playerBoard, true);
            System.out.println("\nComputer's board:");
            display.showBoard(computerBoard, false);
        } else {
            System.out.println("Error loading game! File may not exist or is corrupted.");
        }
    }
    
    /**
     * Gets user's menu choice within a specific range
     * 
     * @param min The minimum valid value
     * @param max The maximum valid value
     * @return The user's choice as an integer
     */
    private int getUserChoice(int min, int max) {
        int choice = min;
        boolean validInput = false;
        
        while (!validInput) {
            try {
                String input = scanner.nextLine();
                choice = Integer.parseInt(input);
                
                if (choice >= min && choice <= max) {
                    validInput = true;
                } else {
                    System.out.print("Please enter a number between " + min + " and " + max + ": ");
                }
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a number: ");
            }
        }
        
        return choice;
    }
    
    /**
     * Gets a valid row input (A-J) from the user
     * 
     * @return The uppercase character representing the row
     */
    private char getUserRowInput() {
        char row = 'A';
        boolean validInput = false;
        
        while (!validInput) {
            String input = scanner.nextLine().toUpperCase();
            
            if (input.length() == 1 && input.charAt(0) >= 'A' && input.charAt(0) <= 'J') {
                row = input.charAt(0);
                validInput = true;
            } else {
                System.out.print("Please enter a letter between A and J: ");
            }
        }
        
        return row;
    }
    
    /**
     * Gets a ship orientation input from the user
     * 
     * @return true for horizontal, false for vertical
     */
    private boolean getUserOrientationInput() {
        boolean validInput = false;
        boolean isHorizontal = true;
        
        while (!validInput) {
            String input = scanner.nextLine().toUpperCase();
            
            if (input.equals("H")) {
                isHorizontal = true;
                validInput = true;
            } else if (input.equals("V")) {
                isHorizontal = false;
                validInput = true;
            } else {
                System.out.print("Please enter H for horizontal or V for vertical: ");
            }
        }
        
        return isHorizontal;
    }
    
    /**
     * Gets a yes/no input from the user
     * 
     * @return true for yes, false for no
     */
    private boolean getUserYesNoInput() {
        boolean validInput = false;
        boolean result = false;
        
        while (!validInput) {
            String input = scanner.nextLine().toUpperCase();
            
            if (input.equals("Y") || input.equals("YES")) {
                result = true;
                validInput = true;
            } else if (input.equals("N") || input.equals("NO")) {
                result = false;
                validInput = true;
            } else {
                System.out.print("Please enter Y or N: ");
            }
        }
        
        return result;
    }
    
    /**
     * These are additional methods to add to your BattleshipGame class
     * to allow easier integration with MainApp.
     */

    // Add these public methods to your BattleshipGame class:

    /**
     * Starts a new game with manual ship placement directly
     * Can be called from outside the class
     */
    public void startManualGame() {
        startNewGameManualPlacement();
    }

    /**
     * Starts a new game with auto ship placement directly
     * Can be called from outside the class
     */
    public void startAutoGame() {
        startNewGameAutoPlacement();
    }

    /**
     * Allows directly calling the player's fire shot method
     * Can be called from outside the class
     */
    public void playerShoot() {
        if  (playerTurn)     {
            playerFireShot();
        }   else  {
            System.out.println("It's not your turn yet. Computer is thinking...");
            computerFireShot();
        }
    }

    /**
     * Returns whether the game is over
     * 
     * @return true if the game is over, false otherwise
     */
    public boolean isGameOver() {
    return gameOver;
    }   

    /**
     * Returns whether the player won
     * 
     * @return true if the player won, false if computer won or game not over
     */
    public boolean didPlayerWin() {
    return gameOver && computerFleet.areAllShipsSunk();
    }
    
    /**
     * Closes the scanner when the game is done
     */
    public void closeScanner() {
        if (scanner != null) {
            scanner.close();
        }
    }
    
    /**
     * Main method to start the game
     */
    public static void main(String[] args) {
        new BattleshipGame();
    }
}