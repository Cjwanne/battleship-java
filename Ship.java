import java.util.ArrayList;
import java.util.List;

/**
 * Ship class for the Battleship game
 * 
 * Represents a ship in the game with its type, size, and positions
 * 
 * @author [Joanna Uzonwanne]
 * @version 20/03/2025
 */
public class Ship
{
    public static final String BATTLESHIP = "Battleship";
    public static final String CRUISER = "Cruiser";
    public static final String DESTROYER = "Destroyer";
    public static final String SUBMARINE = "Submarine";
    
    private String type;
    private int size;
    private char symbol;
    private List<Position> positions;
    private List<Position> hitPositions;
    
    /**
     * Constructor for Ship
     * 
     * @param type The type of ship
     * @param size The size of the ship (number of grid spaces)
     * @param symbol The character symbol for the ship
     */
    public Ship(String type, int size, char symbol)
    {
        this.type = type;
        this.size = size;
        this.symbol = symbol;
        this.positions = new ArrayList<>();
        this.hitPositions = new ArrayList<>();
    }
    
    /**
     * Adds a position to this ship
     * 
     * @param row Row position
     * @param col Column position
     */
    public void addPosition(int row, int col)
    {
        positions.add(new Position(row, col));
    }
    
    /**
     * Checks if the ship is at the specified position
     * 
     * @param row Row position to check
     * @param col Column position to check
     * @return true if the ship is at this position, false otherwise
     */
    public boolean isAtPosition(int row, int col)
    {
        for (Position pos : positions) {
            if (pos.getRow() == row && pos.getCol() == col) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Registers a hit on the ship at the specified position
     * 
     * @param row Row position
     * @param col Column position
     * @return true if hit was registered, false if position doesn't match ship
     */
    public boolean registerHit(int row, int col)
    {
        for (Position pos : positions) {
            if (pos.getRow() == row && pos.getCol() == col && !isHitAt(row, col)) {
                hitPositions.add(new Position(row, col));
                return true;
            }
        }
        return false;
    }
    
    /**
     * Checks if the ship has been hit at the specified position
     * 
     * @param row Row position to check
     * @param col Column position to check
     * @return true if the ship has been hit at this position, false otherwise
     */
    public boolean isHitAt(int row, int col)
    {
        for (Position pos : hitPositions) {
            if (pos.getRow() == row && pos.getCol() == col) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Checks if the ship is sunk (all positions hit)
     * 
     * @return true if the ship is sunk, false otherwise
     */
    public boolean isSunk()
    {
        return hitPositions.size() == positions.size();
    }
    
    /**
     * Gets the type of the ship
     * 
     * @return The ship type
     */
    public String getType()
    {
        return type;
    }
    
    /**
     * Gets the size of the ship
     * 
     * @return The ship size
     */
    public int getSize()
    {
        return size;
    }
    
    /**
     * Gets the symbol for the ship
     * 
     * @return The ship symbol
     */
    public char getSymbol()
    {
        return symbol;
    }
    
    /**
     * Gets the list of positions occupied by the ship
     * 
     * @return List of positions
     */
    public List<Position> getPositions()
    {
        return positions;
    }
    
    /**
     * Clears all positions from the ship
     */
    public void clearPositions()
    {
        positions.clear();
        hitPositions.clear();
    }
    
    /**
     * Inner class to represent a position on the grid
     */
    public class Position
    {
        private int row;
        private int col;
        
        /**
         * Constructor for Position
         * 
         * @param row Row position
         * @param col Column position
         */
        public Position(int row, int col)
        {
            this.row = row;
            this.col = col;
        }
        
        /**
         * Gets the row position
         * 
         * @return Row position
         */
        public int getRow()
        {
            return row;
        }
        
        /**
         * Gets the column position
         * 
         * @return Column position
         */
        public int getCol()
        {
            return col;
        }
    }
}