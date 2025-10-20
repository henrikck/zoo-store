package no.ntnu.zoo.server.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import zoo.core.Animal;
import zoo.ui.*;

@RestController
@CrossOrigin("http://localhost:5173")
public class HelloController {

    @CrossOrigin(origins = "http://localhost:5173")
    @GetMapping("/api/hello")
    public String hello() {
        return "Zoo REST API is working";
    }

    @GetMapping("/api/animals")
    public List<Animal> getAnimals() {
        return ZooHelper.generateAnimalsFromJSON();
    }
}