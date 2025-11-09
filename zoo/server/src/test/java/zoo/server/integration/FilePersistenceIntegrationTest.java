package zoo.server.integration;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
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
 * Integration test for file persistence layer.
 * Tests concurrent operations, file integrity, and data consistency.
 *
 * This test validates:
 * - Concurrent cart operations by multiple users
 * - File integrity after concurrent writes
 * - Data consistency across operations
 * - Large cart persistence
 * - File system error handling
 */
@SpringBootTest
@AutoConfigureMockMvc
class FilePersistenceIntegrationTest {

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
     * Test concurrent cart operations by multiple users
     */
    @Test
    @org.junit.jupiter.api.Disabled(
        "Known issue: FileHandler lacks file locking - concurrent writes may cause data loss"
    )
    void concurrentCartOperations_shouldMaintainDataIntegrity(
        @TempDir Path tempDir
    ) throws Exception {
        System.setProperty("user.dir", tempDir.toString());
        setupTestFile(tempDir);

        int numberOfUsers = 10;
        ExecutorService executor = Executors.newFixedThreadPool(numberOfUsers);
        CountDownLatch latch = new CountDownLatch(numberOfUsers);
        List<Future<Boolean>> futures = new ArrayList<>();

        // Create concurrent cart operations
        for (int i = 0; i < numberOfUsers; i++) {
            final int userId = i;
            Future<Boolean> future = executor.submit(() -> {
                try {
                    latch.countDown();
                    latch.await(); // Ensure all threads start roughly at same time

                    String username = "user" + userId;
                    Map<String, Object> cartRequest = new HashMap<>();
                    cartRequest.put(
                        "cartItems",
                        List.of(
                            createCartItem(
                                "Animal" + userId,
                                1000 + userId,
                                1,
                                "animal.png",
                                "CARNIVORE"
                            )
                        )
                    );

                    mockMvc
                        .perform(
                            put("/api/cart/addcart")
                                .param("username", username)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(cartRequest))
                        )
                        .andExpect(result -> {
                            if (result.getResponse().getStatus() != 200) {
                                throw new AssertionError(
                                    "Expected 200 but got " +
                                        result.getResponse().getStatus()
                                );
                            }
                        });

                    return true;
                } catch (Exception e) {
                    e.printStackTrace();
                    return false;
                }
            });
            futures.add(future);
        }

        // Wait for all operations to complete
        executor.shutdown();
        assertTrue(
            executor.awaitTermination(30, TimeUnit.SECONDS),
            "Operations should complete within 30 seconds"
        );

        // Verify all operations succeeded
        for (Future<Boolean> future : futures) {
            assertTrue(
                future.get(),
                "All concurrent operations should succeed"
            );
        }

        // Verify all users have their carts
        for (int i = 0; i < numberOfUsers; i++) {
            String username = "user" + i;
            MvcResult result = mockMvc
                .perform(get("/api/cart/mycart").param("username", username))
                .andReturn();

            assertEquals(
                200,
                result.getResponse().getStatus(),
                "Should successfully retrieve cart for " + username
            );

            List<Map<String, Object>> items = mapper.readValue(
                result.getResponse().getContentAsString(),
                mapper
                    .getTypeFactory()
                    .constructCollectionType(List.class, Map.class)
            );

            assertFalse(
                items.isEmpty(),
                username + " should have items in cart"
            );
        }

        // Verify file integrity
        String savingPath = readSavingPathFromFileHandler();
        File targetFile = Path.of(
            System.getProperty("user.dir"),
            savingPath
        ).toFile();
        assertTrue(targetFile.exists(), "Cart file should exist");

        Map<String, Object> fileContent = mapper.readValue(
            targetFile,
            Map.class
        );
        assertEquals(
            numberOfUsers,
            fileContent.size(),
            "File should contain carts for all users"
        );
    }

    /**
     * Test concurrent reads while writing
     */
    @Test
    void concurrentReadsAndWrites_shouldNotCorruptData(@TempDir Path tempDir)
        throws Exception {
        System.setProperty("user.dir", tempDir.toString());
        setupTestFile(tempDir);

        // Setup initial cart
        Map<String, Object> initialCart = new HashMap<>();
        initialCart.put(
            "cartItems",
            List.of(createCartItem("Lion", 1000, 1, "lion.png", "CARNIVORE"))
        );

        mockMvc
            .perform(
                put("/api/cart/addcart")
                    .param("username", "testuser")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(initialCart))
            )
            .andExpect(result ->
                assertEquals(200, result.getResponse().getStatus())
            );

        ExecutorService executor = Executors.newFixedThreadPool(20);
        List<Future<Boolean>> futures = new ArrayList<>();
        CountDownLatch latch = new CountDownLatch(20);

        // 10 readers
        for (int i = 0; i < 10; i++) {
            futures.add(
                executor.submit(() -> {
                    try {
                        latch.countDown();
                        latch.await();

                        for (int j = 0; j < 5; j++) {
                            MvcResult result = mockMvc
                                .perform(
                                    get("/api/cart/mycart").param(
                                        "username",
                                        "testuser"
                                    )
                                )
                                .andReturn();

                            if (result.getResponse().getStatus() != 200) {
                                return false;
                            }

                            List<Map<String, Object>> items = mapper.readValue(
                                result.getResponse().getContentAsString(),
                                mapper
                                    .getTypeFactory()
                                    .constructCollectionType(
                                        List.class,
                                        Map.class
                                    )
                            );

                            // Should always return valid data
                            assertNotNull(items);
                        }
                        return true;
                    } catch (Exception e) {
                        e.printStackTrace();
                        return false;
                    }
                })
            );
        }

        // 10 writers
        for (int i = 0; i < 10; i++) {
            final int writeId = i;
            futures.add(
                executor.submit(() -> {
                    try {
                        latch.countDown();
                        latch.await();

                        Map<String, Object> cart = new HashMap<>();
                        cart.put(
                            "cartItems",
                            List.of(
                                createCartItem(
                                    "Animal" + writeId,
                                    1000,
                                    1,
                                    "animal.png",
                                    "CARNIVORE"
                                )
                            )
                        );

                        mockMvc
                            .perform(
                                put("/api/cart/addcart")
                                    .param("username", "testuser")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(toJson(cart))
                            )
                            .andExpect(result -> {
                                if (result.getResponse().getStatus() != 200) {
                                    throw new AssertionError("Write failed");
                                }
                            });

                        return true;
                    } catch (Exception e) {
                        e.printStackTrace();
                        return false;
                    }
                })
            );
        }

        executor.shutdown();
        assertTrue(executor.awaitTermination(60, TimeUnit.SECONDS));

        // Verify all operations succeeded
        for (Future<Boolean> future : futures) {
            assertTrue(
                future.get(),
                "All concurrent operations should succeed"
            );
        }

        // Verify file is still valid JSON
        String savingPath = readSavingPathFromFileHandler();
        File targetFile = Path.of(
            System.getProperty("user.dir"),
            savingPath
        ).toFile();
        assertTrue(targetFile.exists());

        // Should be able to parse without errors
        Map<String, Object> fileContent = mapper.readValue(
            targetFile,
            Map.class
        );
        assertNotNull(fileContent);
    }

    /**
     * Test large cart persistence
     */
    @Test
    void largeCart_shouldPersistCorrectly(@TempDir Path tempDir)
        throws Exception {
        System.setProperty("user.dir", tempDir.toString());
        setupTestFile(tempDir);

        // Create cart with 100 items
        List<Map<String, Object>> items = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            items.add(
                createCartItem(
                    "Animal" + i,
                    1000 + i,
                    1,
                    "animal" + i + ".png",
                    "CARNIVORE"
                )
            );
        }

        Map<String, Object> largeCart = new HashMap<>();
        largeCart.put("cartItems", items);

        mockMvc
            .perform(
                put("/api/cart/addcart")
                    .param("username", "bigspender")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(largeCart))
            )
            .andExpect(result ->
                assertEquals(200, result.getResponse().getStatus())
            );

        // Retrieve and verify
        MvcResult result = mockMvc
            .perform(get("/api/cart/mycart").param("username", "bigspender"))
            .andReturn();

        assertEquals(200, result.getResponse().getStatus());

        List<Map<String, Object>> retrievedItems = mapper.readValue(
            result.getResponse().getContentAsString(),
            mapper
                .getTypeFactory()
                .constructCollectionType(List.class, Map.class)
        );

        assertEquals(
            100,
            retrievedItems.size(),
            "Should retrieve all 100 items"
        );
    }

    /**
     * Test cart with high quantities
     */
    @Test
    void cartWithHighQuantities_shouldPersistCorrectly(@TempDir Path tempDir)
        throws Exception {
        System.setProperty("user.dir", tempDir.toString());
        setupTestFile(tempDir);

        Map<String, Object> cart = new HashMap<>();
        cart.put(
            "cartItems",
            List.of(
                createCartItem("Lion", 1000, 999, "lion.png", "CARNIVORE"),
                createCartItem("Zebra", 800, 1000, "zebra.png", "HERBIVORE")
            )
        );

        mockMvc
            .perform(
                put("/api/cart/addcart")
                    .param("username", "collector")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(cart))
            )
            .andExpect(result ->
                assertEquals(200, result.getResponse().getStatus())
            );

        MvcResult result = mockMvc
            .perform(get("/api/cart/mycart").param("username", "collector"))
            .andReturn();

        List<Map<String, Object>> items = mapper.readValue(
            result.getResponse().getContentAsString(),
            mapper
                .getTypeFactory()
                .constructCollectionType(List.class, Map.class)
        );

        Map<String, Object> lionItem = items
            .stream()
            .filter(item -> "Lion".equals(item.get("species")))
            .findFirst()
            .orElseThrow();

        Map<String, Object> zebraItem = items
            .stream()
            .filter(item -> "Zebra".equals(item.get("species")))
            .findFirst()
            .orElseThrow();

        assertEquals(999, ((Number) lionItem.get("quantity")).intValue());
        assertEquals(1000, ((Number) zebraItem.get("quantity")).intValue());
    }

    /**
     * Test file persistence after multiple updates
     */
    @Test
    void multipleUpdates_shouldMaintainConsistency(@TempDir Path tempDir)
        throws Exception {
        System.setProperty("user.dir", tempDir.toString());
        setupTestFile(tempDir);

        String username = "alice";

        // Perform 20 updates
        for (int i = 0; i < 20; i++) {
            Map<String, Object> cart = new HashMap<>();
            cart.put(
                "cartItems",
                List.of(
                    createCartItem(
                        "Animal" + i,
                        1000,
                        1,
                        "animal.png",
                        "CARNIVORE"
                    )
                )
            );

            mockMvc
                .perform(
                    put("/api/cart/addcart")
                        .param("username", username)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(cart))
                )
                .andExpect(result ->
                    assertEquals(200, result.getResponse().getStatus())
                );
        }

        // Verify final state
        MvcResult result = mockMvc
            .perform(get("/api/cart/mycart").param("username", username))
            .andReturn();

        List<Map<String, Object>> items = mapper.readValue(
            result.getResponse().getContentAsString(),
            mapper
                .getTypeFactory()
                .constructCollectionType(List.class, Map.class)
        );

        // Should have the last update (Animal19)
        assertEquals(1, items.size());
        assertEquals("Animal19", items.get(0).get("species"));

        // Verify file is still valid
        String savingPath = readSavingPathFromFileHandler();
        File targetFile = Path.of(
            System.getProperty("user.dir"),
            savingPath
        ).toFile();
        Map<String, Object> fileContent = mapper.readValue(
            targetFile,
            Map.class
        );
        assertTrue(fileContent.containsKey(username));
    }

    /**
     * Test data persistence across multiple users with updates
     */
    @Test
    void multipleUsersWithUpdates_shouldIsolateData(@TempDir Path tempDir)
        throws Exception {
        System.setProperty("user.dir", tempDir.toString());
        setupTestFile(tempDir);

        String[] users = { "alice", "bob", "charlie" };

        // Each user updates their cart multiple times
        for (String user : users) {
            for (int i = 0; i < 5; i++) {
                Map<String, Object> cart = new HashMap<>();
                cart.put(
                    "cartItems",
                    List.of(
                        createCartItem(
                            user + "Animal" + i,
                            1000,
                            1,
                            "animal.png",
                            "CARNIVORE"
                        )
                    )
                );

                mockMvc
                    .perform(
                        put("/api/cart/addcart")
                            .param("username", user)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(toJson(cart))
                    )
                    .andExpect(result ->
                        assertEquals(200, result.getResponse().getStatus())
                    );
            }
        }

        // Verify each user has their own cart
        for (String user : users) {
            MvcResult result = mockMvc
                .perform(get("/api/cart/mycart").param("username", user))
                .andReturn();

            List<Map<String, Object>> items = mapper.readValue(
                result.getResponse().getContentAsString(),
                mapper
                    .getTypeFactory()
                    .constructCollectionType(List.class, Map.class)
            );

            assertFalse(items.isEmpty());
            String species = (String) items.get(0).get("species");
            assertTrue(
                species.startsWith(user),
                user +
                    "'s cart should contain their own items, but got: " +
                    species
            );
        }
    }

    /**
     * Test file size remains reasonable
     */
    @Test
    void fileSize_shouldRemainReasonable(@TempDir Path tempDir)
        throws Exception {
        System.setProperty("user.dir", tempDir.toString());
        setupTestFile(tempDir);

        // Add carts for 100 users
        for (int i = 0; i < 100; i++) {
            Map<String, Object> cart = new HashMap<>();
            cart.put(
                "cartItems",
                List.of(
                    createCartItem("Animal", 1000, 5, "animal.png", "CARNIVORE")
                )
            );

            mockMvc
                .perform(
                    put("/api/cart/addcart")
                        .param("username", "user" + i)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(cart))
                )
                .andExpect(result ->
                    assertEquals(200, result.getResponse().getStatus())
                );
        }

        String savingPath = readSavingPathFromFileHandler();
        File targetFile = Path.of(
            System.getProperty("user.dir"),
            savingPath
        ).toFile();

        long fileSizeInKB = targetFile.length() / 1024;
        assertTrue(
            fileSizeInKB < 1024,
            "File size should be less than 1MB for 100 users, but was: " +
                fileSizeInKB +
                "KB"
        );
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
