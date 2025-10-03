package zoo.persistance;

import java.io.IOException;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.KeyDeserializer;

import zoo.core.Animal;

public class AnimalKeyDeserializer extends KeyDeserializer { // animal key deserialzer for jackson object mapper
    @Override
    public Object deserializeKey(String key, DeserializationContext ctxt) throws IOException {
        try {
            String[] parts = key.split(" \\(");
            String species = parts[0];
            String inside = parts[1].replace(")", "");
            String[] subparts = inside.split(", ");
            
            int price = Integer.parseInt(subparts[0].replace(" kr", ""));
            String dietStr = subparts[1];
            Animal.Diet diet = null;
            for (Animal.Diet d : Animal.Diet.values()) {
                if (d.getDisplayName().equals(dietStr)) {
                    diet = d;
                    break;
                }
            }
            
            return new Animal(species, price, diet, null); // might want to add the image path here
        } catch (Exception e) {
            throw new IOException("Failed to parse Animal key: " + key, e);
        }
    }
}