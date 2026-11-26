import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;

/**
 * Fleet class for the Battleship game
 * 
 * Manages all ships in the game and handles fleet-wide operations
 * Includes AI shot selection logic for computer player
 * 
 * @author [Joanna Uzonwanne]
 * @version 20/03/2025
 */
public class Fleet {
    private List<Ship> ships;
    private Random random;
    private Queue<int[]> aiTargetQueue; // Stores coordinates to target next
    private List<int[]> aiPreviousHits; // Stores coordinates of successful hits
    private int lastHitRow = -1;
    private int lastHitCol = -1;
    
    /**
     * Constructor for Fleet
     * Initializes the fleet with the standard ship configuration
     */
    public Fleet() {
        ships = new ArrayList<>();
        random = new Random();
        aiTargetQueue = new LinkedList<>();
        aiPreviousHits = new ArrayList<>();
        resetFleet();
    }
    
    /**
     * Resets the fleet to the initial state with standard ship configuration
     */
    public void resetFleet() {
        ships.clear();
        aiTargetQueue.clear();
        aiPreviousHits.clear();
        lastHitRow = -1;
        lastHitCol = -1;
        
        // Add standard fleet configuration
        // 1 Battleship (4 spaces)
        ships.add(new Ship(Ship.BATTLESHIP, 4, 'B'));
        
        // 2 Cruisers (3 spaces)
        ships.add(new Ship(Ship.CRUISER, 3, 'C'));
        ships.add(new Ship(Ship.CRUISER, 3, 'C'));
        
        // 3 Destroyers (2 spaces)
        ships.add(new Ship(Ship.DESTROYER, 2, 'D'));
        ships.add(new Ship(Ship.DESTROYER, 2, 'D'));
        ships.add(new Ship(Ship.DESTROYER, 2, 'D'));
        
        // 3 Submarines (1 space)
        ships.add(new Ship(Ship.SUBMARINE, 1, 'S'));
        ships.add(new Ship(Ship.SUBMARINE, 1, 'S'));
        ships.add(new Ship(Ship.SUBMARINE, 1, 'S'));
    }
    
    /**
     * Places all ships randomly on the game board
     * 
     * @param board The game board to place ships on
     */
    public void placeShipsRandomly(GameBoard board) {
        for (Ship ship : ships) {
            // Clear any existing positions
            ship.clearPositions();
            
            boolean placed = false;
            
            // Try to place each ship until successful
            while (!placed) {
                int row = random.nextInt(board.getRows());
                int col = random.nextInt(board.getCols());
                boolean horizontal = random.nextBoolean();
                
                placed = board.placeShip(ship, row, col, horizontal);
            }
        }
    }
    
    /**
     * Allows player to manually place a ship on the board
     * 
     * @param board The game board to place ships on
     * @param shipIndex Index of the ship in the fleet to place
     * @param row Starting row
     * @param col Starting column
     * @param isHorizontal If true, ship is placed horizontally; otherwise vertically
     * @return true if placement was successful, false otherwise
     */
    public boolean placeShipManually(GameBoard board, int shipIndex, int row, int col, boolean isHorizontal) {
        if (shipIndex < 0 || shipIndex >= ships.size()) {
            return false;
        }
        
        Ship ship = ships.get(shipIndex);
        ship.clearPositions();
        
        return board.placeShip(ship, row, col, isHorizontal);
    }
    
    /**
     * Gets the ship at the specified position
     * 
     * @param row Row position to check
     * @param col Column position to check
     * @return The ship at the position, or null if no ship
     */
    public Ship getShipAt(int row, int col) {
        for (Ship ship : ships) {
            if (ship.isAtPosition(row, col)) {
                // Register hit on the ship
                ship.registerHit(row, col);
                return ship;
            }
        }
        return null;
    }
    
    /**
     * AI method to select the next shot coordinates
     * Uses hunting/targeting strategy:
     * 1. If there's a hit that wasn't sunk, target adjacent cells
     * 2. Otherwise, use random selection
     * 
     * @param board The game board to shoot at
     * @return int[] with [row, col] coordinates for the shot
     */
    public int[] selectAIShot(GameBoard board) {
        int[] shotCoords = new int[2];
        int rows = board.getRows();
        int cols = board.getCols();
        
        // If we have targets in the queue, use them first
        if (!aiTargetQueue.isEmpty()) {
            shotCoords = aiTargetQueue.poll();
            
            // If this position has already been shot at, get another target
            while (board.hasBeenShot(shotCoords[0], shotCoords[1])) {
                if (aiTargetQueue.isEmpty()) {
                    // If queue is empty now, select random shot
                    return selectRandomShot(board);
                }
                shotCoords = aiTargetQueue.poll();
            }
            
            return shotCoords;
        }
        
        // If we have a last hit that wasn't part of a sunk ship, target adjacent cells
        if (lastHitRow != -1 && lastHitCol != -1) {
            // Add adjacent cells to targeting queue
            int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}}; // Up, Down, Left, Right
            
            for (int[] dir : directions) {
                int newRow = lastHitRow + dir[0];
                int newCol = lastHitCol + dir[1];
                
                // Check if within bounds and not already shot
                if (newRow >= 0 && newRow < rows && newCol >= 0 && newCol < cols && !board.hasBeenShot(newRow, newCol)) {
                    aiTargetQueue.offer(new int[]{newRow, newCol});
                }
            }
            
            // Reset last hit after adding adjacent cells to queue
            lastHitRow = -1;
            lastHitCol = -1;
            
            // Use the first target from queue
            if (!aiTargetQueue.isEmpty()) {
                return aiTargetQueue.poll();
            }
        }
        
        // If no targeted shots available, use random selection
        return selectRandomShot(board);
    }
    
    /**
     * Selects a random shot location that hasn't been targeted before
     * 
     * @param board The game board to shoot at
     * @return int[] with [row, col] coordinates for the shot
     */
    private int[] selectRandomShot(GameBoard board) {
        int rows = board.getRows();
        int cols = board.getCols();
        int row, col;
        
        // Keep trying until we find a spot that hasn't been shot at
        do {
            row = random.nextInt(rows);
            col = random.nextInt(cols);
        } while (board.hasBeenShot(row, col));
        
        return new int[]{row, col};
    }
    
    /**
     * Registers a hit for AI targeting strategy
     * 
     * @param row Row that was hit
     * @param col Column that was hit
     * @param shipSunk Whether a ship was sunk with this hit
     */
    public void registerAIHit(int row, int col, boolean shipSunk) {
        if (shipSunk) {
            // Clear targeting queue if we sunk a ship
            aiTargetQueue.clear();
            lastHitRow = -1;
            lastHitCol = -1;
        } else {
            // Set this as last hit to target adjacent cells next
            lastHitRow = row;
            lastHitCol = col;
            aiPreviousHits.add(new int[]{row, col});
        }
    }
    
    /**
     * Checks if all ships in the fleet are sunk
     * 
     * @return true if all ships are sunk, false otherwise
     */
    public boolean areAllShipsSunk() {
        for (Ship ship : ships) {
            if (!ship.isSunk()) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Gets the number of ships that have been placed on the board
     * 
     * @return Number of ships with positions
     */
    public int getShipsPlaced() {
        int count = 0;
        for (Ship ship : ships) {
            if (!ship.getPositions().isEmpty()) {
                count++;
            }
        }
        return count;
    }
    
    /**
     * Gets all ships in the fleet
     * 
     * @return List of all ships
     */
    public List<Ship> getAllShips() {
        return ships;
    }
    
    /**
     * Gets a specific ship by index
     * 
     * @param index The index of the ship
     * @return The ship at the specified index
     */
    public Ship getShip(int index) {
        if (index >= 0 && index < ships.size()) {
            return ships.get(index);
        }
        return null;
    }
}