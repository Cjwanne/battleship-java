/**
 * PlayerStats class for the Battleship game
 * 
 * Manages statistics for a player or computer during the game
 * 
 * @author [Joanna Uzonwanne]
 * @version 20/03/2025
 */
public class PlayerStats {
    private int shotsFired;
    private int hits;
    private int shipsRemaining;
    private int totalShips;
    
    /**
     * Constructor for PlayerStats
     * 
     * @param totalShips The initial number of ships in the fleet
     */
    public PlayerStats(int totalShips) {
        this.shotsFired = 0;
        this.hits = 0;
        this.shipsRemaining = totalShips;
        this.totalShips = totalShips;
    }
    
    /**
     * Increment shots fired counter
     */
    public void incrementShotsFired() {
        this.shotsFired++;
    }
    
    /**
     * Increment hits counter
     */
    public void incrementHits() {
        this.hits++;
    }
    
    /**
     * Decrement ships remaining counter
     */
    public void decrementShipsRemaining() {
        if (this.shipsRemaining > 0) {
            this.shipsRemaining--;
        }
    }
    
    /**
     * Gets the total number of shots fired
     * 
     * @return Number of shots fired
     */
    public int getShotsFired() {
        return this.shotsFired;
    }
    
    /**
     * Gets the total number of hits
     * 
     * @return Number of hits
     */
    public int getHits() {
        return this.hits;
    }
    
    /**
     * Gets the number of ships remaining
     * 
     * @return Number of ships remaining
     */
    public int getShipsRemaining() {
        return this.shipsRemaining;
    }
    
    /**
     * Gets the accuracy percentage (hits/shots fired)
     * 
     * @return Accuracy as a percentage
     */
    public double getAccuracy() {
        if (shotsFired == 0) {
            return 0.0;
        }
        return (double) hits / shotsFired * 100.0;
    }
    
    /**
     * Sets the shots fired counter to a specific value
     * 
     * @param shotsFired Number of shots fired
     */
    public void setShotsFired(int shotsFired) {
        this.shotsFired = shotsFired;
    }
    
    /**
     * Sets the hits counter to a specific value
     * 
     * @param hits Number of hits
     */
    public void setHits(int hits) {
        this.hits = hits;
    }
    
    /**
     * Sets the ships remaining to a specific value
     * 
     * @param shipsRemaining Number of ships remaining
     */
    public void setShipsRemaining(int shipsRemaining) {
        this.shipsRemaining = shipsRemaining;
    }
    
    /**
     * Resets all statistics to initial values
     */
    public void resetStats() {
        this.shotsFired = 0;
        this.hits = 0;
        this.shipsRemaining = totalShips;
    }
}