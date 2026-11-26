/**
 * GameBoard class for the Battleship game
 * 
 * Represents the game board grid and manages the state of each cell
 * 
 * @author [Joanna Uzonwanne]
 * @version 20/03/2025
 */
public class GameBoard
{
    // Constants for cell status
    public static final char EMPTY = '.';
    public static final char MISS = 'O';
    public static final char HIT = 'X';
    public static final char SHIP = 'S';
    
    private int rows;
    private int cols;
    private char[][] grid;
    private char[][] shotGrid; // Tracks shots fired
    
    /**
     * Constructor for GameBoard
     * 
     * @param rows Number of rows in the grid
     * @param cols Number of columns in the grid
     */
    public GameBoard(int rows, int cols)
    {
        this.rows = rows;
        this.cols = cols;
        this.grid = new char[rows][cols];
        this.shotGrid = new char[rows][cols];
        clearBoard();
    }
    
    /**
     * Resets the board to its initial state
     */
    public void clearBoard()
    {
        // Initialize both grids with empty cells
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                grid[i][j] = EMPTY;
                shotGrid[i][j] = EMPTY;
            }
        }
    }
    
    /**
     * Places a ship on the board
     * 
     * @param ship The ship to place
     * @param row Starting row
     * @param col Starting column
     * @param isHorizontal If true, ship is placed horizontally; otherwise vertically
     * @return true if placement was successful, false otherwise
     */
    public boolean placeShip(Ship ship, int row, int col, boolean isHorizontal)
    {
        int length = ship.getSize();
        
        // Check if ship will fit on the board
        if (isHorizontal) {
            if (col + length > cols) {
                return false;
            }
        } else {
            if (row + length > rows) {
                return false;
            }
        }
        
        // Check if position overlaps with another ship
        for (int i = 0; i < length; i++) {
            int checkRow = isHorizontal ? row : row + i;
            int checkCol = isHorizontal ? col + i : col;
            
            if (grid[checkRow][checkCol] != EMPTY) {
                return false; // Position already occupied
            }
        }
        
        // Place the ship
        for (int i = 0; i < length; i++) {
            int placeRow = isHorizontal ? row : row + i;
            int placeCol = isHorizontal ? col + i : col;
            
            grid[placeRow][placeCol] = ship.getSymbol();
            ship.addPosition(placeRow, placeCol);
        }
        
        return true;
    }
    
    /**
     * Fires a shot at the specified position
     * 
     * @param row Row position to fire at
     * @param col Column position to fire at
     * @return true if hit, false if miss
     */
    public boolean fireShot(int row, int col)
    {
        // Mark this position as shot in the tracking grid
        shotGrid[row][col] = (grid[row][col] == EMPTY) ? MISS : HIT;
        
        // Return true for hit, false for miss
        return shotGrid[row][col] == HIT;
    }
    
    /**
     * Checks if a position has already been shot at
     * 
     * @param row Row position to check
     * @param col Column position to check
     * @return true if position has been shot at, false otherwise
     */
    public boolean hasBeenShot(int row, int col)
    {
        return shotGrid[row][col] != EMPTY;
    }
    
    /**
     * Checks if there is a ship at the specified position
     * 
     * @param row Row position to check
     * @param col Column position to check
     * @return true if there is a ship, false otherwise
     */
    public boolean hasShip(int row, int col)
    {
        return grid[row][col] != EMPTY;
    }
    
    /**
     * Gets the ship symbol at the specified position
     * 
     * @param row Row position to check
     * @param col Column position to check
     * @return The ship symbol, or EMPTY if no ship
     */
    public char getShipSymbol(int row, int col)
    {
        return grid[row][col];
    }
    
    /**
     * Gets the shot status at the specified position
     * 
     * @param row Row position to check
     * @param col Column position to check
     * @return The shot status (EMPTY, MISS, or HIT)
     */
    public char getShotStatus(int row, int col)
    {
        return shotGrid[row][col];
    }
    
    /**
     * Gets the number of rows in the grid
     * 
     * @return Number of rows
     */
    public int getRows()
    {
        return rows;
    }
    
    /**
     * Gets the number of columns in the grid
     * 
     * @return Number of columns
     */
    public int getCols()
    {
        return cols;
    }
}