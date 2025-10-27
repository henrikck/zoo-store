package no.ntnu.zoo.server.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import zoo.core.Animal;
import zoo.ui.*;

@RestController("/api/animals")
@CrossOrigin("http://localhost:5173")
public class AnimalController {

    @GetMapping
    public List<Animal> getAnimals() {
        return ZooHelper.generateAnimalsFromJSON();
    }
}