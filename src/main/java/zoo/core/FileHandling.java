package zoo.core;

import java.io.File;
import java.io.FileWriter;
import java.util.Scanner;

public class FileHandling {
    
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
    
    public static int[] parseCartData(String data) {
        int[] output = new int[2];
        String[] list = data.split(",");
        output[0] = Integer.parseInt(list[0]);
        output[1] = Integer.parseInt(list[1]);
        return output;
    }

}