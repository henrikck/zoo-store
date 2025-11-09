package zoo.server.controller;

import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import zoo.core.Animal;
import zoo.fxui.ZooHelper;

/**
 * Controller that handles incoming requests for animal data.
 * <p>
 * REST controller responsible for exposing animal data from the
 * Zoo application. Provides a read-only endpoint that returns a
 * list of available animals.
 * The endpoint is exposed at {@code /api/animals} and supports
 * CORS for the development frontend at
 * {@code http://localhost:5173}.
 */
@RestController
@RequestMapping("/api/animals")
@CrossOrigin("http://localhost:5173")
public class AnimalController {

  /**
   * Retrieves a list of all animals defined in the system.
   * The data is generated from a JSON source via
   * {@link ZooHelper}.
   *
   * @return a list of {@link Animal} objects representing
   *         available animals
   */
  @GetMapping
  public List<Animal> getAnimals() {
    return ZooHelper.generateAnimalsFromJSON();
  }
}

