package zoo.server.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import zoo.core.Animal;
import zoo.core.Animal.Diet;
import zoo.core.Cart;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartController.class)
class CartControllerFileIOTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper mapper = new ObjectMapper();

    private String previousUserDir;

    @BeforeEach
    void rememberUserDir() {
        previousUserDir = System.getProperty("user.dir");
    }

    @AfterEach
    void restoreUserDir() {
        if (previousUserDir != null) {
            System.setProperty("user.dir", previousUserDir);
        }
    }

    @Test
    void getCart_shouldReturnTransformedItemList(@TempDir Path tempDir) throws Exception {
        System.setProperty("user.dir", tempDir.toString());

        String savingPath = readSavingPathFromFileHandler();
        File targetFile = Path.of(System.getProperty("user.dir"), savingPath).toFile();
        File parentDir = targetFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            assertTrue(parentDir.mkdirs(), "Klarte ikke å opprette mapper for: " + parentDir.getAbsolutePath());
        }

        Cart cart = new Cart();
        Animal lion = new Animal("Lion", 1000, Diet.CARNIVORE, "lion.png");
        Animal zebra = new Animal("Zebra", 800, Diet.HERBIVORE, "zebra.png");
        cart.addItem(lion);
        cart.addItem(lion);
        cart.addItem(zebra);

        Map<String, Cart> wrapper = new HashMap<>();
        wrapper.put("alice", cart);
        mapper.writerWithDefaultPrettyPrinter().writeValue(targetFile, wrapper);

        assertTrue(targetFile.exists(), "Testfil mangler: " + targetFile.getAbsolutePath());
        assertTrue(targetFile.length() > 0, "Testfilen er tom: " + targetFile.getAbsolutePath());

        MvcResult result = mockMvc.perform(get("/api/cart/mycart")
                .param("username", "alice")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        String json = result.getResponse().getContentAsString();
        List<Map<String, Object>> items = mapper.readValue(json,
                mapper.getTypeFactory().constructCollectionType(List.class, Map.class));

        assertEquals(2, items.size(), "Forventer to linjer (Lion og Zebra), fikk: " + json);

        Map<String, Object> lionItem = items.stream()
                .filter(m -> "Lion".equals(m.get("species")))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Fant ikke species=Lion i responsen: " + json));

        Map<String, Object> zebraItem = items.stream()
                .filter(m -> "Zebra".equals(m.get("species")))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Fant ikke species=Zebra i responsen: " + json));

        // Lion
        assertEquals(2, ((Number) lionItem.get("quantity")).intValue(), "Lion.quantity");
        assertEquals(1000, ((Number) lionItem.get("price")).intValue(), "Lion.price");
        assertEquals("Lion", lionItem.get("id"));
        assertNotNull(lionItem.get("diet"));

        // Zebra
        assertEquals(1, ((Number) zebraItem.get("quantity")).intValue(), "Zebra.quantity");
        assertEquals(800, ((Number) zebraItem.get("price")).intValue(), "Zebra.price");
        assertEquals("Zebra", zebraItem.get("id"));
        assertNotNull(zebraItem.get("diet"));
    }

    @Test
    void getCart_unknownUser_shouldReturnEmptyList(@TempDir Path tempDir) throws Exception {
        System.setProperty("user.dir", tempDir.toString());

        String savingPath = readSavingPathFromFileHandler();
        File targetFile = Path.of(System.getProperty("user.dir"), savingPath).toFile();
        File parentDir = targetFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            assertTrue(parentDir.mkdirs(), "Klarte ikke å opprette mapper for: " + parentDir.getAbsolutePath());
        }

        mapper.writerWithDefaultPrettyPrinter().writeValue(targetFile, new HashMap<String, Cart>());

        MvcResult result = mockMvc.perform(get("/api/cart/mycart")
                .param("username", "unknown")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        List<?> items = mapper.readValue(json, List.class);
        assertTrue(items.isEmpty(), "Forventer tom liste for ukjent bruker, men fikk: " + json);
    }

    private static String readSavingPathFromFileHandler() throws Exception {
        Class<?> fh = Class.forName("zoo.persistance.FileHandler");
        Field f = fh.getDeclaredField("SAVING_PATH");
        f.setAccessible(true);
        return (String) f.get(null);
    }
}
