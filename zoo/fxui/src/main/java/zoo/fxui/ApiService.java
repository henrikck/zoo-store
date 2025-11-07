package zoo.fxui;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import okhttp3.*;
import zoo.core.Animal;

/**
 * Service class for communicating with the Spring Boot REST API.
 * Handles all HTTP requests for animals and cart operations.
 */
public class ApiService {

    private static final String BASE_URL = "http://localhost:8080/api";
    private static final MediaType JSON = MediaType.get(
        "application/json; charset=utf-8"
    );

    private final OkHttpClient client;
    private final ObjectMapper objectMapper;

    public ApiService() {
        this.client = new OkHttpClient();
        this.objectMapper = new ObjectMapper();
        // Ignore unknown properties like "formattedPrice" and "displayName"
        this.objectMapper.configure(
            DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
            false
        );
    }

    /**
     * Fetches all available animals from the REST API.
     *
     * @return List of animals, or empty list if request fails
     */
    public List<Animal> getAnimals() {
        Request request = new Request.Builder()
            .url(BASE_URL + "/animals")
            .get()
            .build();

        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                String jsonData = response.body().string();
                return objectMapper.readValue(
                    jsonData,
                    new TypeReference<List<Animal>>() {}
                );
            } else {
                System.err.println(
                    "Failed to fetch animals: " + response.code()
                );
                return new ArrayList<>();
            }
        } catch (IOException e) {
            System.err.println("Error fetching animals: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Fetches cart items for a specific user.
     *
     * @param username the username to fetch cart for
     * @return Map of cart items (animal data as maps with quantity)
     */
    public List<Map<String, Object>> getCartItems(String username) {
        Request request = new Request.Builder()
            .url(BASE_URL + "/cart/mycart?username=" + username)
            .get()
            .build();

        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                String jsonData = response.body().string();
                return objectMapper.readValue(
                    jsonData,
                    new TypeReference<List<Map<String, Object>>>() {}
                );
            } else {
                System.err.println("Failed to fetch cart: " + response.code());
                return new ArrayList<>();
            }
        } catch (IOException e) {
            System.err.println("Error fetching cart: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Adds items to a user's cart on the server.
     *
     * @param username the username
     * @param cartItems list of cart items to add
     * @return true if successful, false otherwise
     */
    public boolean addToCart(
        String username,
        List<Map<String, Object>> cartItems
    ) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("cartItems", cartItems);

            String json = objectMapper.writeValueAsString(payload);

            RequestBody body = RequestBody.create(json, JSON);
            Request request = new Request.Builder()
                .url(BASE_URL + "/cart/addcart?username=" + username)
                .put(body)
                .build();

            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful()) {
                    return true;
                } else {
                    System.err.println(
                        "Failed to add to cart: " + response.code()
                    );
                    return false;
                }
            }
        } catch (IOException e) {
            System.err.println("Error adding to cart: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Saves cart data to the server.
     *
     * @param cartData map containing cart data (total, items count, etc.)
     * @return true if successful, false otherwise
     */
    public boolean saveCart(Map<String, Object> cartData) {
        try {
            String json = objectMapper.writeValueAsString(cartData);

            RequestBody body = RequestBody.create(json, JSON);
            Request request = new Request.Builder()
                .url(BASE_URL + "/cart/save")
                .put(body)
                .build();

            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful()) {
                    return true;
                } else {
                    System.err.println(
                        "Failed to save cart: " + response.code()
                    );
                    return false;
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving cart: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
