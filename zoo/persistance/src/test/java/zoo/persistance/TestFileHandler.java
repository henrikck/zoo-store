package zoo.persistance;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import zoo.core.Cart;

import java.io.File;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestFileHandler {

    @TempDir
    Path tempDir;

    @AfterEach
    public void tearDown() {
        String testFilePath = tempDir.resolve("test_cart.json").toString();
        File testFile = new File(testFilePath);
        if (testFile.exists()) {
            testFile.delete();
        }
    }

    
    @Test
    public void testSaveAndLoadEmptyCart() {
        String testFilePath = tempDir.resolve("test_cart.json").toString();
        Cart testCart = new Cart();

        FileHandler.saveCartToFile(testCart, "testUser");//, testFilePath);
        //File file = new File(testFilePath);
        //assertTrue(file.exists());

        Cart loadedCart = FileHandler.loadCartFromFile("testUser");
        assertTrue(loadedCart.isEmpty());
    }

    /*
    @Test
    public void testLoadNonexistentFile() {
        String nonExistentPath = tempDir.resolve("nonexistent.json").toString();
        Cart loadedCart = FileHandler.loadCartFromFile(nonExistentPath);
        assertTrue(loadedCart.isEmpty());
    }*/
    /*@Test
    public void testFileExistsAfterSave() {
        String testFilePath = tempDir.resolve("test_cart.json").toString();
        Cart testCart = new Cart();

        FileHandler.saveCartToFile(testCart, testFilePath);
        File savedFile = new File(testFilePath);
        assertTrue(savedFile.exists());
        assertTrue(savedFile.length() > 0);
    }*/
}
