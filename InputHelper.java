import java.util.Scanner;

/**
 * InputHelper class for the Battleship game
 * 
 * Provides input handling methods that work in BlueJ and other environments
 * 
 * @author [Joanna Uzonwanne]
 * @version 20/03/2025
 */
public class InputHelper
{
    private static Scanner scanner = new Scanner(System.in);
    
    /**
     * Gets a string input from the user
     * 
     * @param prompt The prompt to display
     * @return The user's input as a string
     */
    public static String getString(String prompt)
    {
        System.out.print(prompt);
        return scanner.nextLine();
    }
    
    /**
     * Gets an integer input from the user within a specific range
     * 
     * @param prompt The prompt to display
     * @param min The minimum valid value
     * @param max The maximum valid value
     * @return The user's input as an integer
     */
    public static int getInt(String prompt, int min, int max)
    {
        int input = min - 1;
        boolean validInput = false;
        
        while (!validInput) {
            try {
                System.out.print(prompt);
                String inputStr = scanner.nextLine();
                input = Integer.parseInt(inputStr);
                
                if (input >= min && input <= max) {
                    validInput = true;
                } else {
                    System.out.println("Please enter a number between " + min + " and " + max);
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number");
            }
        }
        
        return input;
    }
    
    /**
     * Gets a character input from the user within a specific range
     * 
     * @param prompt The prompt to display
     * @param min The minimum valid character
     * @param max The maximum valid character
     * @return The user's input as a character
     */
    public static char getChar(String prompt, char min, char max)
    {
        char input = ' ';
        boolean validInput = false;
        
        while (!validInput) {
            System.out.print(prompt);
            String inputStr = scanner.nextLine().toUpperCase();
            
            if (inputStr.length() == 1) {
                input = inputStr.charAt(0);
                
                if (input >= min && input <= max) {
                    validInput = true;
                } else {
                    System.out.println("Please enter a character between " + min + " and " + max);
                }
            } else {
                System.out.println("Please enter a single character");
            }
        }
        
        return input;
    }
    
    /**
     * Gets a yes/no input from the user
     * 
     * @param prompt The prompt to display
     * @return true for yes, false for no
     */
    public static boolean getYesNo(String prompt)
    {
        boolean validInput = false;
        boolean result = false;
        
        while (!validInput) {
            System.out.print(prompt);
            String input = scanner.nextLine().toUpperCase();
            
            if (input.equals("Y") || input.equals("YES")) {
                result = true;
                validInput = true;
            } else if (input.equals("N") || input.equals("NO")) {
                result = false;
                validInput = true;
            } else {
                System.out.println("Please enter Y or N");
            }
        }
        
        return result;
    }
}