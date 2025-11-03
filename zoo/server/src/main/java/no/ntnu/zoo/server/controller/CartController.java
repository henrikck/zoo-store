package no.ntnu.zoo.server.controller;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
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

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import zoo.core.Animal;
import zoo.core.Cart;
import zoo.core.Animal.Diet;
import zoo.persistance.*;

/**
* Controller responsible for receiving cart data from the frontend
* and storing it on disk as a JSON file.
* <p>
* The endpoint is exposed at {@code /api/cart} with CORS support for the
* local development client running on {@code http://localhost:5173}.
*/
@RestController
@RequestMapping("/api/cart")
@CrossOrigin("http://localhost:5173")
public class CartController {

    /**
* Handles a PUT request to persist the current shopping cart state.
* The cart is serialized to a pretty-printed JSON file named {@code animals.json}
* in the application's working directory.
*
* @param cart the cart payload received from the client containing
* item quantities and total price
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

@PutMapping("/addcart")
public void setCart(@RequestParam String username, @RequestBody Object c) {
    //Cart c = new Cart();
    //c.addItem(cart.species);
    //ObjectMapper mapper = new ObjectMapper();
    //Map<Animal, Integer> cart = mapper.convertValue(c, HashMap<Animal, Integer>);
    //FileHandler.saveCartToFile(cart, username);

    Map<String, Object> cartMap = (Map<String, Object>) c;
    List<Map<String, Object>> cartItems = (List<Map<String, Object>>) cartMap.get("cartItems");

    Cart cart = new Cart();

    for (Map<String, Object> item : cartItems) {
        System.out.println(item.get("diet"));
        String species = (String) item.get("species");
        Integer price = (Integer) item.get("price");
        Integer quantity = (Integer) item.get("quantity");
        String imagepath = (String) item.get("imagePath");
        Animal a = new Animal(species, price, Diet.CARNIVORE, imagepath);
        for(int i = 0; i < quantity; i++) {
            cart.addItem(a);
        }
    }

    //System.out.println(cart);  

    FileHandler.saveCartToFile(cart, username);//, "../zoo/persistance/src/main/resources/zoo/persistance/saving.json");

    //System.out.println("Here");  
}

}
