package zoo.core;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Animal {
    private final String species;
    private final int price;
    private final Diet diet;
    private final String description;
    private String imagePath;

    
    @JsonCreator
    public Animal(@JsonProperty("species") String species, @JsonProperty("price") int price, @JsonProperty("diet") Diet diet, @JsonProperty("imagePath") String imagePath) {
        this.species = species;
        this.price = price;
        this.diet = diet;
        this.description = generateDescription();
        this.imagePath = imagePath;
    }

    public String getDisplayName() {
        return species;
    }
    
    public int getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }

    public String getSpecies() {
        return species;
    }

    public Diet getDiet() {
        return diet;
    }

    private String generateDescription() {
        return "En " + species.toLowerCase() + " som er " + diet.getDisplayName().toLowerCase();
    }

    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Animal)) return false;
        Animal animal = (Animal) o;
        return price == animal.price &&
                Objects.equals(species, animal.species) &&
                diet == animal.diet;
    }

    public int hashCode() {
        return Objects.hash(species, price, diet);
    }

    public String toString() {
        return species + " (" + getFormattedPrice() + ", " + diet.getDisplayName() + ")";
    }

    private String getFormattedPrice() {
        return price + " kr";
    }

    public enum Diet {
        CARNIVORE("Kjøtteter"),
        HERBIVORE("Planteeter"),
        OMNIVORE("Spiser alt");

        private final String displayName;

        Diet(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
    
    public String getImagePath() {
        return imagePath;
    }
}
