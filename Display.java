/**
 * Display class for the Battleship game
 * 
 * Handles visual representation of the game board
 * 
 * @author [Joanna Uzonwanne]
 * @version 20/03/2025
 */
public class Display {
    private GameBoard playerBoard;
    private GameBoard computerBoard;
    
    /**
     * Constructor for Display with both boards
     * 
     * @param playerBoard The player's game board
     * @param computerBoard The computer's game board
     */
    public Display(GameBoard playerBoard, GameBoard computerBoard) {
        this.playerBoard = playerBoard;
        this.computerBoard = computerBoard;
    }
    
    /**
     * Constructor for Display with single board (for backward compatibility)
     * 
     * @param board The game board to display
     */
    public Display(GameBoard board) {
        this.playerBoard = board;
        this.computerBoard = null;
    }
    
    /**
     * Shows the current state of the specified board
     * 
     * @param board The board to display
     * @param showShips If true, ships will be visible; otherwise hidden
     */
    public void showBoard(GameBoard board, boolean showShips) {
        int rows = board.getRows();
        int cols = board.getCols();
        
        // Print column headers
        System.out.print("   ");
        for (int col = 1; col <= cols; col++) {
            System.out.print(" " + col + (col < 10 ? " " : ""));
        }
        System.out.println();
        
        // Print top border
        System.out.print("   +");
        for (int col = 0; col < cols; col++) {
            System.out.print("---+");
        }
        System.out.println();
        
        // Print rows with row headers
        for (int row = 0; row < rows; row++) {
            System.out.print(" " + (char)('A' + row) + " |");
            
            for (int col = 0; col < cols; col++) {
                char cellStatus = ' ';
                
                // First check shot status
                if (board.getShotStatus(row, col) == GameBoard.MISS) {
                    cellStatus = 'O';
                } else if (board.getShotStatus(row, col) == GameBoard.HIT) {
                    cellStatus = 'X';
                } else if (showShips && board.hasShip(row, col)) {
                    // If not shot and showing ships, show ship symbol
                    cellStatus = board.getShipSymbol(row, col);
                } else {
                    // Otherwise show empty
                    cellStatus = '.';
                }
                
                System.out.print(" " + cellStatus + " |");
            }
            
            System.out.println();
            
            // Print row separator
            System.out.print("   +");
            for (int col = 0; col < cols; col++) {
                System.out.print("---+");
            }
            System.out.println();
        }
    }
    
    /**
     * Shows the current state of the player's board
     * 
     * @param showShips If true, ships will be visible; otherwise hidden
     */
    public void showBoard(boolean showShips) {
        // For backward compatibility
        if (playerBoard != null) {
            showBoard(playerBoard, showShips);
        }
    }
    
    /**
     * Shows both player and computer boards side by side
     * 
     * @param showPlayerShips If true, player ships will be visible
     * @param showComputerShips If true, computer ships will be visible (for debugging)
     */
    public void showBothBoards(boolean showPlayerShips, boolean showComputerShips) {
        if (playerBoard == null || computerBoard == null) {
            return;
        }
        
        int rows = playerBoard.getRows();
        int cols = playerBoard.getCols();
        
        System.out.println("YOUR BOARD                            COMPUTER'S BOARD");
        
        // Print column headers
        System.out.print("   ");
        for (int col = 1; col <= cols; col++) {
            System.out.print(" " + col + (col < 10 ? " " : ""));
        }
        System.out.print("        ");
        for (int col = 1; col <= cols; col++) {
            System.out.print(" " + col + (col < 10 ? " " : ""));
        }
        System.out.println();
        
        // Print top border
        System.out.print("   +");
        for (int col = 0; col < cols; col++) {
            System.out.print("---+");
        }
        System.out.print("      +");
        for (int col = 0; col < cols; col++) {
            System.out.print("---+");
        }
        System.out.println();
        
        // Print rows with row headers
        for (int row = 0; row < rows; row++) {
            // Player board row
            System.out.print(" " + (char)('A' + row) + " |");
            
            for (int col = 0; col < cols; col++) {
                char cellStatus = ' ';
                
                // First check shot status
                if (playerBoard.getShotStatus(row, col) == GameBoard.MISS) {
                    cellStatus = 'O';
                } else if (playerBoard.getShotStatus(row, col) == GameBoard.HIT) {
                    cellStatus = 'X';
                } else if (showPlayerShips && playerBoard.hasShip(row, col)) {
                    // If not shot and showing ships, show ship symbol
                    cellStatus = playerBoard.getShipSymbol(row, col);
                } else {
                    // Otherwise show empty
                    cellStatus = '.';
                }
                
                System.out.print(" " + cellStatus + " |");
            }
            
            // Spacing between boards
            System.out.print("    ");
            
            // Computer board row
            System.out.print(" " + (char)('A' + row) + " |");
            
            for (int col = 0; col < cols; col++) {
                char cellStatus = ' ';
                
                // First check shot status
                if (computerBoard.getShotStatus(row, col) == GameBoard.MISS) {
                    cellStatus = 'O';
                } else if (computerBoard.getShotStatus(row, col) == GameBoard.HIT) {
                    cellStatus = 'X';
                } else if (showComputerShips && computerBoard.hasShip(row, col)) {
                    // If not shot and showing ships (debug mode), show ship symbol
                    cellStatus = computerBoard.getShipSymbol(row, col);
                } else {
                    // Otherwise show empty
                    cellStatus = '.';
                }
                
                System.out.print(" " + cellStatus + " |");
            }
            
            System.out.println();
            
            // Print row separator
            System.out.print("   +");
            for (int col = 0; col < cols; col++) {
                System.out.print("---+");
            }
            System.out.print("      +");
            for (int col = 0; col < cols; col++) {
                System.out.print("---+");
            }
            System.out.println();
        }
    }
    
    /**
     * Displays game statistics and information
     * 
     * @param player Player's statistics object
     * @param computer Computer's statistics object
     */
    public void showGameStats(PlayerStats player, PlayerStats computer) {
        System.out.println("\n===== GAME STATISTICS =====");
        System.out.println("Player shots fired: " + player.getShotsFired());
        System.out.println("Player hits: " + player.getHits());
        System.out.println("Player accuracy: " + String.format("%.1f%%", player.getAccuracy()));
        System.out.println("Ships remaining: " + player.getShipsRemaining());
        
        System.out.println("\nComputer shots fired: " + computer.getShotsFired());
        System.out.println("Computer hits: " + computer.getHits());
        System.out.println("Computer accuracy: " + String.format("%.1f%%", computer.getAccuracy()));
        System.out.println("Ships remaining: " + computer.getShipsRemaining());
        System.out.println("===========================\n");
    }
    
    /**
     * Displays game instructions
     */
    public void showInstructions() {
        System.out.println("\n========== BATTLESHIP GAME INSTRUCTIONS ==========");
        System.out.println("1. The game is played on two grids, one for each player.");
        System.out.println("2. Each player has a fleet of ships placed on their grid.");
        System.out.println("3. Players take turns calling shots at the opponent's grid.");
        System.out.println("4. The objective is to sink all of the opponent's ships.");
        System.out.println();
        System.out.println("SYMBOLS:");
        System.out.println("  '.' - Empty water (not targeted)");
        System.out.println("  'O' - Miss");
        System.out.println("  'X' - Hit");
        System.out.println("  Ship symbols - Various letters representing different ships");
        System.out.println();
        System.out.println("TO FIRE A SHOT:");
        System.out.println("  Enter coordinates in the format 'A5' (row letter followed by column number)");
        System.out.println("=================================================\n");
    }
    
    /**
     * Displays a welcome message at the start of the game
     */
    public void showWelcomeMessage() {
        System.out.println("***************************************");
        System.out.println("*           BATTLESHIP v2.0           *");
        System.out.println("***************************************");
        System.out.println("Welcome to the classic game of strategy and luck!");
        System.out.println("Sink all of your opponent's ships before they sink yours.");
        System.out.println();
    }
    
    /**
     * Displays a game over message
     * 
     * @param playerWon True if the player won, false if computer won
     */
    public void showGameOverMessage(boolean playerWon) {
        System.out.println("\n***************************************");
        if (playerWon) {
            System.out.println("*       CONGRATULATIONS! YOU WON!     *");
            System.out.println("* You've successfully sunk all enemy  *");
            System.out.println("* ships and defeated the computer!    *");
        } else {
            System.out.println("*          GAME OVER! YOU LOST        *");
            System.out.println("* The computer has sunk all of your   *");
            System.out.println("* ships. Better luck next time!       *");
        }
        System.out.println("***************************************\n");
    }
    
    /**
     * Clears the console (platform-dependent, may not work in all environments)
     */
    public void clearScreen() {
        try {
            final String os = System.getProperty("os.name");
            
            if (os.contains("Windows")) {
                // For Windows
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                // For Unix/Linux/Mac
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            // Fallback if clearing fails
            System.out.println("\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n");
        }
    }
}