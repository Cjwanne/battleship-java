import java.util.Scanner;

/**
 * MainApp class for the Battleship game
 * 
 * Entry point for the application, allows choosing between GUI and text interfaces,
 * as well as ship placement options for the text interface.
 * 
 * @author [Joanna Uzonwanne]
 * @version 20/03/2025
 */
public class MainApp
{
    /**
     * Main method to start the application
     * 
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args)
    {
        Scanner scanner = new Scanner(System.in);
        boolean exitGame = false;
        
        System.out.println("==============================");
        System.out.println("    BATTLESHIP GAME v2.0");
        System.out.println("==============================");
        
        while (!exitGame) {
            System.out.println("\nMain Menu:");
            System.out.println("1. Start Graphical Interface");
            System.out.println("2. Start Text Interface (Manual Ship Placement)");
            System.out.println("3. Start Text Interface (Auto Ship Placement)");
            System.out.println("4. Exit Game");
            System.out.print("Enter your choice (1-4): ");
            
            int choice = getInt(scanner, "", 1, 4);
            
            switch (choice) {
                case 1:
                    // Start GUI version
                    System.out.println("Starting graphical interface...");
                    startGraphicalInterface();
                    break;
                case 2:
                    // Start text version with manual ship placement
                    System.out.println("Starting text interface with manual ship placement...");
                    startTextInterface(scanner, true);
                    break;
                case 3:
                    // Start text version with auto ship placement
                    System.out.println("Starting text interface with auto ship placement...");
                    startTextInterface(scanner, false);
                    break;
                case 4:
                    // Exit the game
                    exitGame = true;
                    System.out.println("Thank you for playing Battleship!");
                    break;
            }
        }
        
        scanner.close();
    }
    
    /**
     * Starts the graphical interface version of the game
     */
    private static void startGraphicalInterface() {
        // Start on the Event Dispatch Thread
        javax.swing.SwingUtilities.invokeLater(() -> {
            try {
                new BattleshipGUI();
            } catch (Exception e) {
                System.err.println("Error starting graphical interface: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
    
    /**
     * Starts the text interface version of the game
     * 
     * @param scanner The Scanner to use for input
     * @param manualPlacement Whether to allow manual ship placement
     */
    private static void startTextInterface(Scanner scanner, boolean manualPlacement) {
        try {
        // Create a new Battleship game
            BattleshipGame game = new BattleshipGame();
            
        // Start the appropriate game mode
        if (manualPlacement) {
            System.out.println("\nStarting new game with manual ship placement...");
            game.startManualGame();    
            } else {
                System.out.println("\nStarting new game with auto ship placement...");
            game.startAutoGame();

            }
            
        // The game will now handle the menu and gameplay
        // The user can navigate through the menu options to play
        
        // Note: When you return to the main menu by selecting the exit option in BattleshipGame,
        // the BattleshipGame object will be discarded and control returns here.
        } catch (Exception e) {
            System.err.println("Error starting text interface: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Gets an integer input from the user within a specified range
     * 
     * @param scanner The Scanner to use for input
     * @param prompt The prompt to display to the user (if not empty)
     * @param min The minimum valid value
     * @param max The maximum valid value
     * @return The user's input as an integer
     */
    private static int getInt(Scanner scanner, String prompt, int min, int max) {
        int value = min;
        boolean validInput = false;
        
        if (!prompt.isEmpty()) {
            System.out.print(prompt);
        }
        
        while (!validInput) {
            try {
                String input = scanner.nextLine();
                value = Integer.parseInt(input);
                
                if (value >= min && value <= max) {
                    validInput = true;
                } else {
                    System.out.print("Please enter a number between " + min + " and " + max + ": ");
                }
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a number: ");
            }
        }
        
        return value;
    }
}