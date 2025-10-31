package no.ntnu.zoo.server.controller;

import java.io.File;
import java.nio.file.Path;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;

import zoo.core.Cart;
import zoo.core.ZooData;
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

    public void saveCartToFile(@RequestBody Cart cart) {
        // Legg til json fil med ny informasjon fra @requestbody

        ObjectMapper mapper = new ObjectMapper();

        try {
            File file = Path.of(System.getProperty("user.dir"), "animals.json").toFile();
            ZooData data = new ZooData(cart.getTotalPrice(), cart.getCartItems().keySet().stream().toList());

            mapper.writerWithDefaultPrettyPrinter().writeValue(file, data);
            System.out.println("Lagret animals.json på: " + file.getAbsolutePath());

        }

        catch (Exception e) {
            e.printStackTrace();
        }
    }

    @GetMapping("/api/mycart")
    public Cart getCart(@RequestBody String username) {
        return FileHandler.loadCartFromFile(username);
    }

    @PutMapping("/api/addcart")
    public void getCart(@RequestBody String username, @RequestBody Cart cart) {
        FileHandler.saveCartToFile(cart, username);
    }

}
