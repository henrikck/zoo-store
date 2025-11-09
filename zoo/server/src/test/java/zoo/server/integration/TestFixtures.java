package zoo.server.integration;

import zoo.core.Animal;
import zoo.core.Animal.Diet;
import zoo.core.Cart;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Test fixtures and utilities for integration tests.
 * Provides common test data and helper methods.
 */
public class TestFixtures {

    /**
     * Creates a sample cart item for API requests
     */
    public static Map<String, Object> createCartItem(String species, int price, int quantity,
                                                      String imagePath, String diet) {
        Map<String, Object> item = new HashMap<>();
        item.put("species", species);
        item.put("price", price);
        item.put("quantity", quantity);
        item.put("imagePath", imagePath);
        item.put("diet", diet);
        return item;
    }

    /**
     * Creates a full cart request payload
     */
    public static Map<String, Object> createCartRequest(List<Map<String, Object>> items) {
        Map<String, Object> cartRequest = new HashMap<>();
        cartRequest.put("cartItems", items);
        return cartRequest;
    }

    /**
     * Creates a sample animal
     */
    public static Animal createAnimal(String species, int price, Diet diet, String imagePath) {
        return new Animal(species, price, diet, imagePath);
    }

    /**
     * Creates a sample cart with predefined items
     */
    public static Cart createSampleCart() {
        Cart cart = new Cart();
        cart.addItem(createAnimal("Lion", 1000, Diet.CARNIVORE, "lion.png"));
        cart.addItem(createAnimal("Zebra", 800, Diet.HERBIVORE, "zebra.png"));
        return cart;
    }

    /**
     * Creates a large cart for testing performance
     */
    public static Cart createLargeCart(int itemCount) {
        Cart cart = new Cart();
        for (int i = 0; i < itemCount; i++) {
            Animal animal = createAnimal("Animal" + i, 1000 + i, Diet.OMNIVORE, "animal" + i + ".png");
            cart.addItem(animal);
        }
        return cart;
    }

    /**
     * Sample animal data for testing
     */
    public static class SampleAnimals {
        public static final Animal LION = createAnimal("Lion", 1000, Diet.CARNIVORE, "lion.png");
        public static final Animal ZEBRA = createAnimal("Zebra", 800, Diet.HERBIVORE, "zebra.png");
        public static final Animal ELEPHANT = createAnimal("Elephant", 1500, Diet.HERBIVORE, "elephant.png");
        public static final Animal TIGER = createAnimal("Tiger", 1200, Diet.CARNIVORE, "tiger.png");
        public static final Animal BEAR = createAnimal("Bear", 900, Diet.OMNIVORE, "bear.png");
    }

    /**
     * Sample usernames for testing
     */
    public static class SampleUsers {
        public static final String ALICE = "alice";
        public static final String BOB = "bob";
        public static final String CHARLIE = "charlie";
        public static final String TESTUSER = "testuser";
    }

    /**
     * Helper method to find an item in a list by species name
     */
    public static Map<String, Object> findItemBySpecies(List<Map<String, Object>> items, String species) {
        return items.stream()
                .filter(item -> species.equals(item.get("species")))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Item not found: " + species));
    }

    /**
     * Helper method to create a cart request with a single item
     */
    public static Map<String, Object> createSingleItemCartRequest(String species, int price,
                                                                    int quantity, String imagePath,
                                                                    String diet) {
        return createCartRequest(List.of(
            createCartItem(species, price, quantity, imagePath, diet)
        ));
    }

    /**
     * Helper method to create a multi-item cart request
     */
    public static Map<String, Object> createMultiItemCartRequest() {
        return createCartRequest(List.of(
            createCartItem("Lion", 1000, 2, "lion.png", "CARNIVORE"),
            createCartItem("Zebra", 800, 1, "zebra.png", "HERBIVORE"),
            createCartItem("Elephant", 1500, 1, "elephant.png", "HERBIVORE")
        ));
    }

    /**
     * Validates that a cart item has all required fields
     */
    public static void validateCartItemStructure(Map<String, Object> item) {
        if (!item.containsKey("species")) {
            throw new AssertionError("Cart item missing 'species' field");
        }
        if (!item.containsKey("price")) {
            throw new AssertionError("Cart item missing 'price' field");
        }
        if (!item.containsKey("quantity")) {
            throw new AssertionError("Cart item missing 'quantity' field");
        }
        if (!item.containsKey("diet")) {
            throw new AssertionError("Cart item missing 'diet' field");
        }
        if (!item.containsKey("imagePath")) {
            throw new AssertionError("Cart item missing 'imagePath' field");
        }
        if (!item.containsKey("id")) {
            throw new AssertionError("Cart item missing 'id' field");
        }
    }

    /**
     * Validates all items in a cart response
     */
    public static void validateCartResponse(List<Map<String, Object>> items) {
        for (Map<String, Object> item : items) {
            validateCartItemStructure(item);
        }
    }
}
