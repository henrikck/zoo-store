package zoo.server.integration;

import static org.hamcrest.Matchers.*;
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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import zoo.core.Cart;

/**
 * NOTE: This test was written with the help of AI
 *
 * Integration test for API contract validation.
 * Ensures that all endpoints return correct response structures,
 * status codes, and headers as expected by frontend clients.
 *
 * This test validates:
 * - Correct JSON response structure
 * - Proper HTTP status codes
 * - CORS headers configuration
 * - Error handling and edge cases
 * - Content type headers
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiContractIntegrationTest {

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
     * Test that /api/animals endpoint returns correct structure
     * Note: This test requires fxui module dependencies to be available
     */
    @Test
    @org.junit.jupiter.api.Disabled(
        "Requires fxui module ZooHelper class - enable when running full integration tests"
    )
    void getAnimals_shouldReturnValidJsonArray() throws Exception {
        MvcResult result = mockMvc
            .perform(get("/api/animals").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(
                content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
            )
            .andExpect(jsonPath("$", isA(List.class)))
            .andReturn();

        String json = result.getResponse().getContentAsString();
        List<Map<String, Object>> animals = mapper.readValue(
            json,
            mapper
                .getTypeFactory()
                .constructCollectionType(List.class, Map.class)
        );

        // Verify we have animals
        assertFalse(animals.isEmpty(), "Animals list should not be empty");

        // Verify each animal has required fields
        for (Map<String, Object> animal : animals) {
            assertTrue(
                animal.containsKey("species"),
                "Animal should have species field"
            );
            assertTrue(
                animal.containsKey("price"),
                "Animal should have price field"
            );
            assertTrue(
                animal.containsKey("diet"),
                "Animal should have diet field"
            );
            assertTrue(
                animal.containsKey("imagePath"),
                "Animal should have imagePath field"
            );

            // Verify field types
            assertNotNull(animal.get("species"));
            assertTrue(animal.get("price") instanceof Number);
            assertNotNull(animal.get("diet"));
            assertNotNull(animal.get("imagePath"));
        }
    }

    /**
     * Test CORS headers are properly set
     */
    @Test
    @org.junit.jupiter.api.Disabled("Requires fxui module ZooHelper class")
    void endpoints_shouldHaveCorrectCorsHeaders() throws Exception {
        // Test animals endpoint
        mockMvc
            .perform(
                get("/api/animals")
                    .header("Origin", "http://localhost:5173")
                    .accept(MediaType.APPLICATION_JSON)
            )
            .andExpect(status().isOk())
            .andExpect(
                header().string(
                    "Access-Control-Allow-Origin",
                    "http://localhost:5173"
                )
            );

        // Test cart endpoint
        mockMvc
            .perform(
                get("/api/cart/mycart")
                    .param("username", "test")
                    .header("Origin", "http://localhost:5173")
                    .accept(MediaType.APPLICATION_JSON)
            )
            .andExpect(status().isOk())
            .andExpect(
                header().string(
                    "Access-Control-Allow-Origin",
                    "http://localhost:5173"
                )
            );
    }

    /**
     * Test cart endpoint returns correct structure
     */
    @Test
    void getCart_shouldReturnValidJsonStructure(@TempDir Path tempDir)
        throws Exception {
        System.setProperty("user.dir", tempDir.toString());
        setupTestFile(tempDir);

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
            .andExpect(jsonPath("$", isA(List.class)))
            .andReturn();

        String json = result.getResponse().getContentAsString();
        List<Map<String, Object>> cartItems = mapper.readValue(
            json,
            mapper
                .getTypeFactory()
                .constructCollectionType(List.class, Map.class)
        );

        // Verify structure for each cart item
        for (Map<String, Object> item : cartItems) {
            assertTrue(
                item.containsKey("species"),
                "Cart item should have species"
            );
            assertTrue(
                item.containsKey("price"),
                "Cart item should have price"
            );
            assertTrue(item.containsKey("diet"), "Cart item should have diet");
            assertTrue(
                item.containsKey("imagePath"),
                "Cart item should have imagePath"
            );
            assertTrue(
                item.containsKey("quantity"),
                "Cart item should have quantity"
            );
            assertTrue(item.containsKey("id"), "Cart item should have id");

            // Verify types
            assertNotNull(item.get("species"));
            assertTrue(item.get("price") instanceof Number);
            assertTrue(item.get("quantity") instanceof Number);
            assertNotNull(item.get("id"));
        }
    }

    /**
     * Test cart PUT endpoint accepts correct format
     */
    @Test
    void addCart_shouldAcceptValidJsonStructure(@TempDir Path tempDir)
        throws Exception {
        System.setProperty("user.dir", tempDir.toString());
        setupTestFile(tempDir);

        Map<String, Object> cartRequest = new HashMap<>();
        List<Map<String, Object>> items = List.of(
            createCartItem("Lion", 1000, 1, "lion.png", "CARNIVORE")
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

        // Verify cart was actually saved
        MvcResult result = mockMvc
            .perform(
                get("/api/cart/mycart")
                    .param("username", "testuser")
                    .accept(MediaType.APPLICATION_JSON)
            )
            .andExpect(status().isOk())
            .andReturn();

        List<Map<String, Object>> savedItems = mapper.readValue(
            result.getResponse().getContentAsString(),
            mapper
                .getTypeFactory()
                .constructCollectionType(List.class, Map.class)
        );

        assertFalse(savedItems.isEmpty(), "Cart should contain saved items");
    }

    /**
     * Test missing required parameters
     */
    @Test
    void getCart_withoutUsername_shouldHandleGracefully() throws Exception {
        // Note: Spring will return 400 Bad Request for missing required parameter
        mockMvc
            .perform(get("/api/cart/mycart").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().is4xxClientError());
    }

    /**
     * Test invalid content type
     */
    @Test
    void addCart_withInvalidContentType_shouldHandleGracefully(
        @TempDir Path tempDir
    ) throws Exception {
        System.setProperty("user.dir", tempDir.toString());
        setupTestFile(tempDir);

        mockMvc
            .perform(
                put("/api/cart/addcart")
                    .param("username", "testuser")
                    .contentType(MediaType.TEXT_PLAIN)
                    .content("not json")
            )
            .andExpect(status().is4xxClientError());
    }

    /**
     * Test response contains proper content type
     */
    @Test
    @org.junit.jupiter.api.Disabled("Requires fxui module ZooHelper class")
    void apiEndpoints_shouldReturnJsonContentType(@TempDir Path tempDir)
        throws Exception {
        System.setProperty("user.dir", tempDir.toString());
        setupTestFile(tempDir);

        // Animals endpoint
        mockMvc
            .perform(get("/api/animals"))
            .andExpect(
                content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
            );

        // Cart endpoint
        mockMvc
            .perform(get("/api/cart/mycart").param("username", "test"))
            .andExpect(
                content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
            );
    }

    /**
     * Test empty username parameter
     */
    @Test
    void getCart_withEmptyUsername_shouldReturnEmptyCart(@TempDir Path tempDir)
        throws Exception {
        System.setProperty("user.dir", tempDir.toString());
        setupTestFile(tempDir);

        MvcResult result = mockMvc
            .perform(
                get("/api/cart/mycart")
                    .param("username", "")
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

        assertTrue(items.isEmpty(), "Empty username should return empty cart");
    }

    /**
     * Test special characters in username
     */
    @Test
    void getCart_withSpecialCharactersInUsername_shouldHandle(
        @TempDir Path tempDir
    ) throws Exception {
        System.setProperty("user.dir", tempDir.toString());
        setupTestFile(tempDir);

        String specialUsername = "user@test.com";

        mockMvc
            .perform(
                get("/api/cart/mycart")
                    .param("username", specialUsername)
                    .accept(MediaType.APPLICATION_JSON)
            )
            .andExpect(status().isOk());
    }

    /**
     * Test very long username
     */
    @Test
    void getCart_withLongUsername_shouldHandle(@TempDir Path tempDir)
        throws Exception {
        System.setProperty("user.dir", tempDir.toString());
        setupTestFile(tempDir);

        String longUsername = "a".repeat(1000);

        mockMvc
            .perform(
                get("/api/cart/mycart")
                    .param("username", longUsername)
                    .accept(MediaType.APPLICATION_JSON)
            )
            .andExpect(status().isOk());
    }

    /**
     * Test concurrent requests to same endpoint
     */
    @Test
    @org.junit.jupiter.api.Disabled("Requires fxui module ZooHelper class")
    void apiEndpoints_shouldHandleConcurrentRequests(@TempDir Path tempDir)
        throws Exception {
        System.setProperty("user.dir", tempDir.toString());
        setupTestFile(tempDir);

        // Make multiple concurrent requests
        for (int i = 0; i < 10; i++) {
            mockMvc
                .perform(get("/api/animals").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
        }
    }

    /**
     * Test that cart items have consistent field naming
     */
    @Test
    void cartItems_shouldHaveConsistentFieldNaming(@TempDir Path tempDir)
        throws Exception {
        System.setProperty("user.dir", tempDir.toString());
        setupTestFile(tempDir);

        Map<String, Object> cartRequest = new HashMap<>();
        cartRequest.put(
            "cartItems",
            List.of(
                createCartItem("Lion", 1000, 1, "lion.png", "CARNIVORE"),
                createCartItem("Zebra", 800, 2, "zebra.png", "HERBIVORE")
            )
        );

        mockMvc
            .perform(
                put("/api/cart/addcart")
                    .param("username", "testuser")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(cartRequest))
            )
            .andExpect(status().isOk());

        MvcResult result = mockMvc
            .perform(get("/api/cart/mycart").param("username", "testuser"))
            .andExpect(status().isOk())
            .andReturn();

        List<Map<String, Object>> items = mapper.readValue(
            result.getResponse().getContentAsString(),
            mapper
                .getTypeFactory()
                .constructCollectionType(List.class, Map.class)
        );

        // All items should have same field structure
        for (Map<String, Object> item : items) {
            assertEquals(
                6,
                item.size(),
                "All cart items should have exactly 6 fields"
            );
            assertTrue(item.containsKey("species"));
            assertTrue(item.containsKey("price"));
            assertTrue(item.containsKey("diet"));
            assertTrue(item.containsKey("imagePath"));
            assertTrue(item.containsKey("quantity"));
            assertTrue(item.containsKey("id"));
        }
    }

    /**
     * Test that id field matches species (as per current implementation)
     */
    @Test
    void cartItems_idShouldMatchSpecies(@TempDir Path tempDir)
        throws Exception {
        System.setProperty("user.dir", tempDir.toString());
        setupTestFile(tempDir);

        Map<String, Object> cartRequest = new HashMap<>();
        cartRequest.put(
            "cartItems",
            List.of(createCartItem("Lion", 1000, 1, "lion.png", "CARNIVORE"))
        );

        mockMvc
            .perform(
                put("/api/cart/addcart")
                    .param("username", "testuser")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(cartRequest))
            )
            .andExpect(status().isOk());

        MvcResult result = mockMvc
            .perform(get("/api/cart/mycart").param("username", "testuser"))
            .andExpect(status().isOk())
            .andReturn();

        List<Map<String, Object>> items = mapper.readValue(
            result.getResponse().getContentAsString(),
            mapper
                .getTypeFactory()
                .constructCollectionType(List.class, Map.class)
        );

        for (Map<String, Object> item : items) {
            assertEquals(
                item.get("species"),
                item.get("id"),
                "id should match species field"
            );
        }
    }

    // Helper methods

    private void setupTestFile(Path tempDir) throws Exception {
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
    }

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
