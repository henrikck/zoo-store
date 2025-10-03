package zoo.persistance;

import com.fasterxml.jackson.core.exc.StreamWriteException;
import com.fasterxml.jackson.databind.DatabindException;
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
        try {
            mapper.writeValue(new File(filename), cart);
        } catch (StreamWriteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (DatabindException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }


    /**
     * Loads a {@link Cart} object from a JSON file.
     * <p>
     * Uses Jackson's {@link ObjectMapper} with a custom {@link AnimalKeyDeserializer}
     * to correctly deserialize map keys of type {@link Animal}. Unknown properties in
     * the JSON are ignored during deserialization.
     * <p>
     * If an error occurs while reading or parsing the file, the stack trace is printed
     * and an empty {@link Cart} is returned.
     *
     * @param filename the name (or path) of the file to read from
     * @return the deserialized {@link Cart}, or an empty one if reading fails
     */

    public static Cart loadCartFromFile(String filename) {
        ObjectMapper mapper = new ObjectMapper();
        SimpleModule module = new SimpleModule();

        module.addKeyDeserializer(Animal.class, new AnimalKeyDeserializer());
        mapper.registerModule(module);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        Cart loadCart = new Cart();
        try {
            loadCart = mapper.readValue(new File(filename), Cart.class);
        } catch (StreamWriteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (DatabindException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return loadCart;
    }
}
