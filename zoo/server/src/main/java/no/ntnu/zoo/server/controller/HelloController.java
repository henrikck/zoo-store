package no.ntnu.zoo.server.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

@RestController
public class HelloController {

    @CrossOrigin(origins = "http://localhost:5173")
    @GetMapping("/api/hello")
    public String hello() {
        return "Zoo REST API is working";
    }
}