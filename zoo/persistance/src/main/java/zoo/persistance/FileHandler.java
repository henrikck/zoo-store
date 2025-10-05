package zoo.persistance;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;

import java.io.File;
import java.io.IOException;

import zoo.core.Animal;
import zoo.core.Cart;

public class FileHandler {

    /**
     * Writes the given {@link Cart} object to a file as JSON.
     * <p>
     * This method uses Jackson's {@link ObjectMapper} to serialize the cart
     * and save it to the specified file. If an error occurs during writing,
     * the exception stack trace is printed.
     *
     * @param cart     the cart to serialize and save
     * @param filename the name (or path) of the file where the cart will be stored
     */
    public static void saveCartToFile(Cart cart, String filename) {
        ObjectMapper mapper = new ObjectMapper();
        File file = new File(filename);

        try {
            mapper.writeValue(file, cart);
            System.out.println(" Cart successfully saved to: " + file.getAbsolutePath());
        } catch (IOException e) {
            System.err.println(" Failed to save cart to file: " + file.getAbsolutePath());
            e.printStackTrace();
        }
    }

    /**
     * Loads a {@link Cart} object from a JSON file.
     * <p>
     * Uses Jackson's {@link ObjectMapper} with a custom
     * {@link AnimalKeyDeserializer} to correctly deserialize map keys
     * of type {@link Animal}. Unknown JSON properties are ignored.
     * <p>
     * If reading or parsing fails, an empty {@link Cart} is returned.
     *
     * @param filename the name or path of the file to read from
     * @return the deserialized {@link Cart}, or an empty one if loading fails
     */
    public static Cart loadCartFromFile(String filename) {
        ObjectMapper mapper = new ObjectMapper();
        SimpleModule module = new SimpleModule();
        module.addKeyDeserializer(Animal.class, new AnimalKeyDeserializer());
        mapper.registerModule(module);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        File file = new File(filename);

        try {
            Cart loadedCart = mapper.readValue(file, Cart.class);
            System.out.println(" Cart successfully loaded from: " + file.getAbsolutePath());
            return loadedCart;
        } catch (IOException e) {
            System.err.println("Failed to load cart from file: " + file.getAbsolutePath());
            e.printStackTrace();
            return new Cart();
        }
    }

}
