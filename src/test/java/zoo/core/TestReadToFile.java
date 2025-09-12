package zoo.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestReadToFile {
    @Test
    public void Write() {
        FileHandling.saveCartToFile(1, 2, "test.txt");
        assertEquals(1, FileHandling.loadCartFromFile("test.txt")[0]);
        assertEquals(2, FileHandling.loadCartFromFile("test.txt")[1]);
    }
}
