package zoo.server.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AnimalController.class)
class AnimalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAnimals_ShouldReturnListOfAnimals() throws Exception {
        mockMvc.perform(get("/api/animals")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()) // HTTP 200 expected
                .andExpect(content().contentType(MediaType.APPLICATION_JSON)) // JSON response
                .andExpect(jsonPath("$").isArray()); // Response should be a JSON array
    }
}
