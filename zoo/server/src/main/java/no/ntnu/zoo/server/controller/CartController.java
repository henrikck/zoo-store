package no.ntnu.zoo.server.controller;

import java.io.File;
import java.nio.file.Path;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;

import zoo.core.Cart;
import zoo.core.ZooData;

@RestController("/api/cart")
@CrossOrigin("http://localhost:5173")
public class CartController {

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

}
