package zoo.server.controller;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

import com.fasterxml.jackson.databind.ObjectMapper;

import zoo.core.Animal;
import zoo.core.Cart;
import zoo.core.Animal.Diet;
import zoo.persistance.*;

/**
 * Controller responsible for handling cart-related requests from the frontend
 * and persisting data to disk as JSON.
 * <p>
 * The endpoint is exposed at {@code /api/cart} with CORS enabled for the
 * local development client running on {@code http://localhost:5173}.
 */
@RestController
@RequestMapping("/api/cart")
@CrossOrigin("http://localhost:5173")
public class CartController {

    /**
     * Handles a PUT request to persist the current shopping cart state.
     * The cart data is serialized to a pretty-printed JSON file named
     * {@code cart.json}
     * in the application's working directory.
     *
     * @param cartData the JSON payload received from the client (will be written to
     *                 file as-is)
     */

    @PutMapping("/save")

    public void saveCartToFile(@RequestBody Map<String, Object> cartData) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            File file = Path.of(System.getProperty("user.dir"), "cart.json").toFile();
            mapper.writerWithDefaultPrettyPrinter().writeValue(file, cartData);
            System.out.println("Cart saved to: " + file.getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Retrieves the shopping cart for the given user and returns it as a list of
     * map objects
     * suitable for the frontend.
     *
     * <p>
     * Each list element contains the following fields:
     * {@code species}, {@code price}, {@code diet}, {@code imagePath},
     * {@code quantity}, {@code id}.
     * </p>
     *
     * @param username the username identifying which cart to load
     * @return a list of cart items; an empty list if no cart exists or an error
     *         occurs
     */

    @GetMapping("/mycart")
    public List<Map<String, Object>> getCart(@RequestParam String username) {
        Cart cart = FileHandler.loadCartFromFile(username);

        try {
            Map<Animal, Integer> cartItems = (Map<Animal, Integer>) cart.getCartItems();

            List<Map<String, Object>> itemList = new ArrayList<>();

            for (Map.Entry<Animal, Integer> entry : cartItems.entrySet()) {
                Animal a = entry.getKey();
                int quantity = entry.getValue();

                Map<String, Object> itemData = new LinkedHashMap<>();
                itemData.put("species", a.getSpecies());
                itemData.put("price", a.getPrice());
                itemData.put("diet", a.getDiet());
                itemData.put("imagePath", a.getImagePath());
                itemData.put("quantity", quantity);
                itemData.put("id", a.getSpecies());
                itemList.add(itemData);
            }

            System.out.println(itemList);

            return itemList;
        } catch (Exception e) {
            System.out.println("Failed with exception: " + e);
        }
        return new ArrayList<>();
    }

    /**
     * Creates or replaces a user's cart based on the provided JSON body
     * and persists the result to disk.
     *
     * <p>
     * Expected JSON structure:
     * 
     * <pre>{@code
     * {
     *   "cartItems": [
     *     { "species": "Lion", "price": 1000, "quantity": 2, "imagePath": "lion.png", "diet": "CARNIVORE" }
     *   ]
     * }
     * }</pre>
     * 
     * Each item is added to a new {@link Cart} before saving.
     * </p>
     *
     * @param username the username to associate the cart with
     * @param c        the request body containing a {@code cartItems} field (list
     *                 of item objects)
     */

    @PutMapping("/addcart")
    public void setCart(@RequestParam String username, @RequestBody Object c) {

        Map<String, Object> cartMap = (Map<String, Object>) c;
        List<Map<String, Object>> cartItems = (List<Map<String, Object>>) cartMap.get("cartItems");

        Cart cart = new Cart();

        for (Map<String, Object> item : cartItems) {
            System.out.println(item.get("diet"));
            String species = (String) item.get("species");
            Integer price = (Integer) item.get("price");
            Integer quantity = (Integer) item.get("quantity");
            String imagepath = (String) item.get("imagePath");
            String id = (String) item.get("species");
            Animal a = new Animal(species, price, Diet.CARNIVORE, imagepath);
            for (int i = 0; i < quantity; i++) {
                cart.addItem(a);
            }
        }

        FileHandler.saveCartToFile(cart, username);// ,
                                                   // "../zoo/persistance/src/main/resources/zoo/persistance/saving.json");

    }

}
