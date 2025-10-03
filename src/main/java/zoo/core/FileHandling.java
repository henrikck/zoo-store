package zoo.core;

import java.io.File;
import java.io.FileWriter;
import java.util.Scanner;

public class FileHandling {
    

    /**
     * Saves the cart data (amount of lions and tigers) to a file.
     * <p>
     * The data is stored as a comma-separated string: "lionAmount,tigerAmount".
     *
     * @param lionAmount  the number of lions in the cart
     * @param tigerAmount the number of tigers in the cart
     * @param filename    the file path where the data will be saved
     */
    
    // Used tutorial at https://www.w3schools.com/java/java_files_write.asp
    public static void saveCartToFile(int lionAmount, int tigerAmount , String filename) {
        try {
            FileWriter cartFile = new FileWriter(filename);
            cartFile.write(lionAmount + "," + tigerAmount);
            cartFile.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    // Tutorial end
    


    // Used tutorial at https://www.w3schools.com/java/java_files_read.asp

    /**
     * Loads the cart data from a file.
     * <p>
     * Reads a single line containing lion and tiger amounts in the format
     * "lionAmount,tigerAmount" and parses it into an int array.
     *
     * @param filename the file path to load the cart data from
     * @return an int array where index 0 = lion amount and index 1 = tiger amount;
     *         returns a default array [0,0] if loading fails
     */
    public static int[] loadCartFromFile(String filename) {
        try {
            File cartFile = new File(filename);
            Scanner fileReader = new Scanner(cartFile);
            String data = fileReader.nextLine();
            fileReader.close();

            int[] parsedData = parseCartData(data);
            return parsedData;

        } catch (Exception e) {
            System.err.println("Failed loading cart from file" + filename);
            e.printStackTrace();
        }
        return new int[2]; // TODO need better error handling here if file reading fails

    }
    // Tutorial end
    
    

    /**
     * Parses a string containing cart data into an int array.
     * <p>
     * The expected format is "lionAmount,tigerAmount".
     *
     * @param data the string to parse
     * @return an int array where index 0 = lion amount and index 1 = tiger amount
     * @throws NumberFormatException if the data cannot be parsed into integers
     */
    public static int[] parseCartData(String data) {
        int[] output = new int[2];
        String[] list = data.split(",");
        output[0] = Integer.parseInt(list[0]);
        output[1] = Integer.parseInt(list[1]);
        return output;
    }

}