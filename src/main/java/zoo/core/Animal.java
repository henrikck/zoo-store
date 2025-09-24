package zoo.core;

public class Animal {

    public enum Diet {
        CARNIVORE,
        HERBIVORE,
        OMNIVORE
    }

    private String species;
    private String price;
    private Diet diet;

    public Animal(String species, String price, Diet diet) {
        this.species = species;
        this.price = price;
        this.diet = diet;
    }

    public String getSpecies() {
        return species;
    }

    public String getPrice() {
        return price;
    }

    public Diet getDiet() {
        return diet;
    } 
}
