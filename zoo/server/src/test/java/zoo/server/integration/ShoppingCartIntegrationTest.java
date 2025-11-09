package zoo.server.integration;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import zoo.core.Animal;
import zoo.core.Animal.Diet;
import zoo.core.Cart;

/**
 * NOTE: This test was written with the help of AI
 *
 * Integration test for the complete shopping cart workflow.
 * Tests the full interaction between CartController, FileHandler, and Cart domain logic.
 *
 * This test validates:
 * - Adding items to cart via REST API
 * - Retrieving cart contents
 * - Persistence to JSON file
 * - Multiple user cart isolation
 * - Cart state consistency across operations
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ShoppingCartIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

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

    /**
     * Test the complete shopping workflow:
     * 1. Add items to cart
     * 2. Retrieve cart
     * 3. Verify cart contents
     * 4. Verify persistence to file
     */
    @Test
    @Order(1)
    void completeShoppingWorkflow_shouldPersistAndRetrieveCart(
        @TempDir Path tempDir
    ) throws Exception {
        System.setProperty("user.dir", tempDir.toString());

        String savingPath = readSavingPathFromFileHandler();
        File targetFile = Path.of(
            System.getProperty("user.dir"),
            savingPath
        ).toFile();
        File parentDir = targetFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            assertTrue(
                parentDir.mkdirs(),
                "Failed to create directories for: " +
                    parentDir.getAbsolutePath()
            );
        }

        // Initialize empty cart file
        mapper
            .writerWithDefaultPrettyPrinter()
            .writeValue(targetFile, new HashMap<String, Cart>());

        // Step 1: Add items to cart
        Map<String, Object> cartRequest = new HashMap<>();
        List<Map<String, Object>> items = List.of(
            createCartItem("Lion", 1000, 2, "lion.png", "CARNIVORE"),
            createCartItem("Zebra", 800, 1, "zebra.png", "HERBIVORE"),
            createCartItem("Elephant", 1500, 1, "elephant.png", "HERBIVORE")
        );
        cartRequest.put("cartItems", items);

        mockMvc
            .perform(
                put("/api/cart/addcart")
                    .param("username", "testuser")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(cartRequest))
            )
            .andExpect(status().isOk());

        // Step 2: Retrieve cart
        MvcResult result = mockMvc
            .perform(
                get("/api/cart/mycart")
                    .param("username", "testuser")
                    .accept(MediaType.APPLICATION_JSON)
            )
            .andExpect(status().isOk())
            .andExpect(
                content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
            )
            .andReturn();

        // Step 3: Verify cart contents
        String json = result.getResponse().getContentAsString();
        List<Map<String, Object>> retrievedItems = mapper.readValue(
            json,
            mapper
                .getTypeFactory()
                .constructCollectionType(List.class, Map.class)
        );

        assertEquals(
            3,
            retrievedItems.size(),
            "Expected 3 different animal types"
        );

        // Verify Lion
        Map<String, Object> lionItem = findItemBySpecies(
            retrievedItems,
            "Lion"
        );
        assertEquals(2, ((Number) lionItem.get("quantity")).intValue());
        assertEquals(1000, ((Number) lionItem.get("price")).intValue());

        // Verify Zebra
        Map<String, Object> zebraItem = findItemBySpecies(
            retrievedItems,
            "Zebra"
        );
        assertEquals(1, ((Number) zebraItem.get("quantity")).intValue());
        assertEquals(800, ((Number) zebraItem.get("price")).intValue());

        // Verify Elephant
        Map<String, Object> elephantItem = findItemBySpecies(
            retrievedItems,
            "Elephant"
        );
        assertEquals(1, ((Number) elephantItem.get("quantity")).intValue());
        assertEquals(1500, ((Number) elephantItem.get("price")).intValue());

        // Step 4: Verify file was created and contains data
        assertTrue(targetFile.exists(), "Cart file should exist");
        assertTrue(targetFile.length() > 0, "Cart file should not be empty");

        // Verify file structure
        Map<String, Object> fileContent = mapper.readValue(
            targetFile,
            Map.class
        );
        assertTrue(
            fileContent.containsKey("testuser"),
            "File should contain testuser's cart"
        );
    }

    /**
     * Test multiple users can have separate carts without interference
     */
    @Test
    @Order(2)
    void multipleUsers_shouldHaveIsolatedCarts(@TempDir Path tempDir)
        throws Exception {
        System.setProperty("user.dir", tempDir.toString());

        String savingPath = readSavingPathFromFileHandler();
        File targetFile = Path.of(
            System.getProperty("user.dir"),
            savingPath
        ).toFile();
        File parentDir = targetFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            assertTrue(parentDir.mkdirs());
        }

        mapper
            .writerWithDefaultPrettyPrinter()
            .writeValue(targetFile, new HashMap<String, Cart>());

        // Alice's cart
        Map<String, Object> aliceCartRequest = new HashMap<>();
        aliceCartRequest.put(
            "cartItems",
            List.of(createCartItem("Lion", 1000, 2, "lion.png", "CARNIVORE"))
        );

        mockMvc
            .perform(
                put("/api/cart/addcart")
                    .param("username", "alice")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(aliceCartRequest))
            )
            .andExpect(status().isOk());

        // Bob's cart
        Map<String, Object> bobCartRequest = new HashMap<>();
        bobCartRequest.put(
            "cartItems",
            List.of(createCartItem("Zebra", 800, 3, "zebra.png", "HERBIVORE"))
        );

        mockMvc
            .perform(
                put("/api/cart/addcart")
                    .param("username", "bob")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(bobCartRequest))
            )
            .andExpect(status().isOk());

        // Verify Alice's cart
        MvcResult aliceResult = mockMvc
            .perform(
                get("/api/cart/mycart")
                    .param("username", "alice")
                    .accept(MediaType.APPLICATION_JSON)
            )
            .andExpect(status().isOk())
            .andReturn();

        List<Map<String, Object>> aliceItems = mapper.readValue(
            aliceResult.getResponse().getContentAsString(),
            mapper
                .getTypeFactory()
                .constructCollectionType(List.class, Map.class)
        );

        assertEquals(1, aliceItems.size(), "Alice should have 1 item type");
        assertEquals("Lion", aliceItems.get(0).get("species"));
        assertEquals(
            2,
            ((Number) aliceItems.get(0).get("quantity")).intValue()
        );

        // Verify Bob's cart
        MvcResult bobResult = mockMvc
            .perform(
                get("/api/cart/mycart")
                    .param("username", "bob")
                    .accept(MediaType.APPLICATION_JSON)
            )
            .andExpect(status().isOk())
            .andReturn();

        List<Map<String, Object>> bobItems = mapper.readValue(
            bobResult.getResponse().getContentAsString(),
            mapper
                .getTypeFactory()
                .constructCollectionType(List.class, Map.class)
        );

        assertEquals(1, bobItems.size(), "Bob should have 1 item type");
        assertEquals("Zebra", bobItems.get(0).get("species"));
        assertEquals(3, ((Number) bobItems.get(0).get("quantity")).intValue());
    }

    /**
     * Test that an unknown user returns an empty cart
     */
    @Test
    @Order(3)
    void unknownUser_shouldReturnEmptyCart(@TempDir Path tempDir)
        throws Exception {
        System.setProperty("user.dir", tempDir.toString());

        String savingPath = readSavingPathFromFileHandler();
        File targetFile = Path.of(
            System.getProperty("user.dir"),
            savingPath
        ).toFile();
        File parentDir = targetFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            assertTrue(parentDir.mkdirs());
        }

        mapper
            .writerWithDefaultPrettyPrinter()
            .writeValue(targetFile, new HashMap<String, Cart>());

        MvcResult result = mockMvc
            .perform(
                get("/api/cart/mycart")
                    .param("username", "nonexistent")
                    .accept(MediaType.APPLICATION_JSON)
            )
            .andExpect(status().isOk())
            .andReturn();

        List<Map<String, Object>> items = mapper.readValue(
            result.getResponse().getContentAsString(),
            mapper
                .getTypeFactory()
                .constructCollectionType(List.class, Map.class)
        );

        assertTrue(items.isEmpty(), "Unknown user should have empty cart");
    }

    /**
     * Test updating an existing user's cart
     */
    @Test
    @Order(4)
    void updateExistingCart_shouldOverwritePreviousCart(@TempDir Path tempDir)
        throws Exception {
        System.setProperty("user.dir", tempDir.toString());

        String savingPath = readSavingPathFromFileHandler();
        File targetFile = Path.of(
            System.getProperty("user.dir"),
            savingPath
        ).toFile();
        File parentDir = targetFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            assertTrue(parentDir.mkdirs());
        }

        mapper
            .writerWithDefaultPrettyPrinter()
            .writeValue(targetFile, new HashMap<String, Cart>());

        // First cart
        Map<String, Object> firstCart = new HashMap<>();
        firstCart.put(
            "cartItems",
            List.of(createCartItem("Lion", 1000, 1, "lion.png", "CARNIVORE"))
        );

        mockMvc
            .perform(
                put("/api/cart/addcart")
                    .param("username", "charlie")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(firstCart))
            )
            .andExpect(status().isOk());

        // Update cart
        Map<String, Object> secondCart = new HashMap<>();
        secondCart.put(
            "cartItems",
            List.of(
                createCartItem("Elephant", 1500, 2, "elephant.png", "HERBIVORE")
            )
        );

        mockMvc
            .perform(
                put("/api/cart/addcart")
                    .param("username", "charlie")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(secondCart))
            )
            .andExpect(status().isOk());

        // Verify updated cart
        MvcResult result = mockMvc
            .perform(
                get("/api/cart/mycart")
                    .param("username", "charlie")
                    .accept(MediaType.APPLICATION_JSON)
            )
            .andExpect(status().isOk())
            .andReturn();

        List<Map<String, Object>> items = mapper.readValue(
            result.getResponse().getContentAsString(),
            mapper
                .getTypeFactory()
                .constructCollectionType(List.class, Map.class)
        );

        assertEquals(1, items.size(), "Cart should only contain updated item");
        assertEquals("Elephant", items.get(0).get("species"));
        assertEquals(2, ((Number) items.get(0).get("quantity")).intValue());
    }

    /**
     * Test cart persistence survives across multiple operations
     */
    @Test
    @Order(5)
    void cartPersistence_shouldSurviveMultipleOperations(@TempDir Path tempDir)
        throws Exception {
        System.setProperty("user.dir", tempDir.toString());

        String savingPath = readSavingPathFromFileHandler();
        File targetFile = Path.of(
            System.getProperty("user.dir"),
            savingPath
        ).toFile();
        File parentDir = targetFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            assertTrue(parentDir.mkdirs());
        }

        mapper
            .writerWithDefaultPrettyPrinter()
            .writeValue(targetFile, new HashMap<String, Cart>());

        // Create cart
        Map<String, Object> cartRequest = new HashMap<>();
        cartRequest.put(
            "cartItems",
            List.of(createCartItem("Lion", 1000, 1, "lion.png", "CARNIVORE"))
        );

        mockMvc
            .perform(
                put("/api/cart/addcart")
                    .param("username", "david")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(cartRequest))
            )
            .andExpect(status().isOk());

        // Retrieve multiple times
        for (int i = 0; i < 3; i++) {
            MvcResult result = mockMvc
                .perform(
                    get("/api/cart/mycart")
                        .param("username", "david")
                        .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andReturn();

            List<Map<String, Object>> items = mapper.readValue(
                result.getResponse().getContentAsString(),
                mapper
                    .getTypeFactory()
                    .constructCollectionType(List.class, Map.class)
            );

            assertEquals(
                1,
                items.size(),
                "Cart should persist across operations"
            );
            assertEquals("Lion", items.get(0).get("species"));
        }
    }

    /**
     * Test empty cart request
     */
    @Test
    @Order(6)
    void emptyCart_shouldCreateEmptyCart(@TempDir Path tempDir)
        throws Exception {
        System.setProperty("user.dir", tempDir.toString());

        String savingPath = readSavingPathFromFileHandler();
        File targetFile = Path.of(
            System.getProperty("user.dir"),
            savingPath
        ).toFile();
        File parentDir = targetFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            assertTrue(parentDir.mkdirs());
        }

        mapper
            .writerWithDefaultPrettyPrinter()
            .writeValue(targetFile, new HashMap<String, Cart>());

        Map<String, Object> emptyCart = new HashMap<>();
        emptyCart.put("cartItems", List.of());

        mockMvc
            .perform(
                put("/api/cart/addcart")
                    .param("username", "eve")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(emptyCart))
            )
            .andExpect(status().isOk());

        MvcResult result = mockMvc
            .perform(
                get("/api/cart/mycart")
                    .param("username", "eve")
                    .accept(MediaType.APPLICATION_JSON)
            )
            .andExpect(status().isOk())
            .andReturn();

        List<Map<String, Object>> items = mapper.readValue(
            result.getResponse().getContentAsString(),
            mapper
                .getTypeFactory()
                .constructCollectionType(List.class, Map.class)
        );

        assertTrue(items.isEmpty(), "Empty cart should remain empty");
    }

    // Helper methods

    private Map<String, Object> createCartItem(
        String species,
        int price,
        int quantity,
        String imagePath,
        String diet
    ) {
        Map<String, Object> item = new HashMap<>();
        item.put("species", species);
        item.put("price", price);
        item.put("quantity", quantity);
        item.put("imagePath", imagePath);
        item.put("diet", diet);
        return item;
    }

    private Map<String, Object> findItemBySpecies(
        List<Map<String, Object>> items,
        String species
    ) {
        return items
            .stream()
            .filter(item -> species.equals(item.get("species")))
            .findFirst()
            .orElseThrow(() ->
                new AssertionError("Item not found: " + species)
            );
    }

    private static String readSavingPathFromFileHandler() throws Exception {
        Class<?> fh = Class.forName("zoo.persistance.FileHandler");
        Field f = fh.getDeclaredField("SAVING_PATH");
        f.setAccessible(true);
        return (String) f.get(null);
    }

    private String toJson(Map<String, Object> cartRequest) {
        StringBuilder json = new StringBuilder("{\"cartItems\":[");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<
            Map<String, Object>
        >) cartRequest.get("cartItems");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) json.append(",");
            Map<String, Object> item = items.get(i);
            json
                .append("{")
                .append("\"species\":\"")
                .append(item.get("species"))
                .append("\",")
                .append("\"price\":")
                .append(item.get("price"))
                .append(",")
                .append("\"quantity\":")
                .append(item.get("quantity"))
                .append(",")
                .append("\"imagePath\":\"")
                .append(item.get("imagePath"))
                .append("\",")
                .append("\"diet\":\"")
                .append(item.get("diet"))
                .append("\"")
                .append("}");
        }
        json.append("]}");
        return json.toString();
    }
}
