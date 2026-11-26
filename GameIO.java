import java.io.*;
import java.util.*;

/**
 * GameIO class for the Battleship game
 * 
 * Handles saving and loading game state to/from files
 * 
 * @author [Joanna Uzonwanne]
 * @version 20/03/2025
 */
public class GameIO {
    private GameBoard playerBoard;
    private Fleet playerFleet;
    
    /**
     * Constructor for GameIO
     * 
     * @param playerBoard The player's game board
     * @param playerFleet The player's fleet of ships
     */
    public GameIO(GameBoard playerBoard, Fleet playerFleet) {
        this.playerBoard = playerBoard;
        this.playerFleet = playerFleet;
    }
    
    /**
     * Saves the current game state to a file
     * 
     * @param filename The name of the file to save to
     * @param playerShotsFired Player's shots fired count
     * @param playerHits Player's hits count
     * @param computerShotsFired Computer's shots fired count
     * @param computerHits Computer's hits count
     * @param playerShipsRemaining Player's remaining ships count
     * @param computerShipsRemaining Computer's remaining ships count
     * @param playerTurn 1 if it's player's turn, 0 otherwise
     * @return true if save was successful, false otherwise
     */
    public boolean saveGame(String filename, int playerShotsFired, int playerHits, 
                           int computerShotsFired, int computerHits, int playerShipsRemaining, 
                           int computerShipsRemaining, int playerTurn) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            // Write game statistics
            writer.println(playerShotsFired);
            writer.println(playerHits);
            writer.println(computerShotsFired);
            writer.println(computerHits);
            writer.println(playerShipsRemaining);
            writer.println(computerShipsRemaining);
            writer.println(playerTurn);
            
            // Write board dimensions
            writer.println(playerBoard.getRows() + " " + playerBoard.getCols());
            
            // Write player ship positions
            List<Ship> ships = playerFleet.getAllShips();
            writer.println(ships.size());
            
            for (Ship ship : ships) {
                writer.println(ship.getType() + " " + ship.getSize() + " " + ship.getSymbol());
                
                List<Ship.Position> positions = ship.getPositions();
                writer.println(positions.size());
                
                for (Ship.Position pos : positions) {
                    writer.println(pos.getRow() + " " + pos.getCol());
                }
                
                // Write hit positions
                List<Ship.Position> hitPositions = new ArrayList<>();
                for (Ship.Position pos : positions) {
                    if (ship.isHitAt(pos.getRow(), pos.getCol())) {
                        hitPositions.add(pos);
                    }
                }
                
                writer.println(hitPositions.size());
                for (Ship.Position pos : hitPositions) {
                    writer.println(pos.getRow() + " " + pos.getCol());
                }
            }
            
            // Write player's shot grid
            for (int i = 0; i < playerBoard.getRows(); i++) {
                for (int j = 0; j < playerBoard.getCols(); j++) {
                    writer.print(playerBoard.getShotStatus(i, j));
                }
                writer.println();
            }
            
            // Write additional game state information as needed
            
            return true;
        } catch (IOException e) {
            System.err.println("Error saving game: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Loads a game state from a file
     * 
     * @param filename The name of the file to load from
     * @return An array of game state information, or null if load failed
     */
    public int[] loadGame(String filename) {
        try (Scanner scanner = new Scanner(new File(filename))) {
            int[] gameState = new int[7];
            
            // Read game statistics
            gameState[0] = scanner.nextInt(); // playerShotsFired
            scanner.nextLine(); // Consume newline
            
            gameState[1] = scanner.nextInt(); // playerHits
            scanner.nextLine(); // Consume newline
            
            gameState[2] = scanner.nextInt(); // computerShotsFired
            scanner.nextLine(); // Consume newline
            
            gameState[3] = scanner.nextInt(); // computerHits
            scanner.nextLine(); // Consume newline
            
            gameState[4] = scanner.nextInt(); // playerShipsRemaining
            scanner.nextLine(); // Consume newline
            
            gameState[5] = scanner.nextInt(); // computerShipsRemaining
            scanner.nextLine(); // Consume newline
            
            gameState[6] = scanner.nextInt(); // playerTurn
            scanner.nextLine(); // Consume newline
            
            // Read and restore board dimensions
            int rows = scanner.nextInt();
            int cols = scanner.nextInt();
            scanner.nextLine(); // Consume newline
            
            // TODO: Complete the implementation of loading board state
            // This would involve:
            // 1. Reading ship information
            // 2. Creating ships and adding to fleet
            // 3. Setting hit positions
            // 4. Reading and setting shot grid
            
            return gameState;
        } catch (IOException | NoSuchElementException e) {
            System.err.println("Error loading game: " + e.getMessage());
            return null;
        }
    }
}