package zoo;

import org.junit.jupiter.api.Test;
import zoo.core.Animal;
import zoo.core.Cart;

import static org.junit.jupiter.api.Assertions.*;

public class UITest {

    @Test
    public void testCartAddItem() {
        Cart cart = new Cart();
        Animal testAnimal = new Animal("Lion", 10000, Animal.Diet.CARNIVORE, "/zoo/fxui/pictures/Lion.png");

        assertTrue(cart.isEmpty());
        assertEquals(0, cart.getTotalItems());

        cart.addItem(testAnimal);
        assertFalse(cart.isEmpty());
        assertEquals(1, cart.getTotalItems());
    }

    @Test
    public void testCartRemoveItem() {
        Cart cart = new Cart();
        Animal testAnimal = new Animal("Tiger", 12000, Animal.Diet.CARNIVORE, "/zoo/fxui/pictures/Tiger.png");

        cart.addItem(testAnimal);
        cart.addItem(testAnimal);
        assertEquals(2, cart.getTotalItems());

        cart.removeItem(testAnimal);
        assertEquals(1, cart.getTotalItems());

        cart.removeItem(testAnimal);
        assertTrue(cart.isEmpty());
    }

    @Test
    public void testCartClear() {
        Cart cart = new Cart();
        Animal animal1 = new Animal("Elephant", 5000, Animal.Diet.HERBIVORE, "/zoo/fxui/pictures/Elefant.png");
        Animal animal2 = new Animal("Giraffe", 7000, Animal.Diet.HERBIVORE, "/zoo/fxui/pictures/Sjiraff.png");

        cart.addItem(animal1);
        cart.addItem(animal2);
        assertFalse(cart.isEmpty());

        cart.clear();
        assertTrue(cart.isEmpty());
        assertEquals(0, cart.getTotalItems());
    }

    @Test
    public void testCartMultipleSameItems() {
        Cart cart = new Cart();
        Animal testAnimal = new Animal("Zebra", 1000, Animal.Diet.HERBIVORE, "/zoo/fxui/pictures/Zebra.png");

        cart.addItem(testAnimal);
        cart.addItem(testAnimal);
        cart.addItem(testAnimal);

        assertEquals(3, cart.getTotalItems());
        assertEquals(3, cart.getTotalAmount());
    }

    @Test
    public void testCartDifferentItems() {
        Cart cart = new Cart();
        Animal animal1 = new Animal("Zebra", 1000, Animal.Diet.HERBIVORE, "/zoo/fxui/pictures/Zebra.png");
        Animal animal2 = new Animal("Rhino", 8000, Animal.Diet.HERBIVORE, "/zoo/fxui/pictures/Nesehorn.png");

        cart.addItem(animal1);
        cart.addItem(animal2);

        assertEquals(2, cart.getTotalItems());
        assertNotNull(cart.getCartItems());
        assertTrue(cart.getCartItems().containsKey(animal1));
        assertTrue(cart.getCartItems().containsKey(animal2));
    }

    @Test
    public void testCartTotalCalculation() {
        Cart cart = new Cart();
        Animal Rhino = new Animal("Rhino", 8000, Animal.Diet.HERBIVORE, "/zoo/fxui/pictures/Nesehorn.png");
        Animal Elephant = new Animal("Elephant", 5000, Animal.Diet.HERBIVORE, "/zoo/fxui/pictures/Elefant.png");

        cart.addItem(Rhino);
        cart.addItem(Elephant);
        cart.addItem(Rhino);

        int expectedTotal = 2 * 8000 + 5000;
        int actualTotal = 0;

        // Start chatGPT written code
        for (Animal animal : cart.getCartItems().keySet()) {
            int quantity = cart.getCartItems().get(animal);
            actualTotal += animal.getPrice() * quantity;
        }
        //End chatGPT written code

        assertEquals(expectedTotal, actualTotal);
    }

    @Test
    public void testAnimalCreation() {
        String name = "Lion";
        int price = 10000;
        Animal.Diet diet = Animal.Diet.CARNIVORE;
        String imagePath = "/zoo/fxui/pictures/Lion.png";

        Animal animal = new Animal(name, price, diet, imagePath);

        assertNotNull(animal);
        assertEquals(name, animal.getDisplayName());
        assertEquals(price, animal.getPrice());
        assertNotNull(animal.getImagePath());
    }

    @Test
    public void testAnimalFormattedPrice() {
        Animal animal = new Animal("Elephant", 5000, Animal.Diet.HERBIVORE, "/zoo/fxui/pictures/Elefant.png");

        String formattedPrice = animal.getFormattedPrice();
        assertNotNull(formattedPrice);
        assertTrue(formattedPrice.contains("5000"));
    }

    @Test
    public void testCartRemoveAllOfItem() {
        Cart cart = new Cart();
        Animal animal1 = new Animal("Lion", 10000, Animal.Diet.CARNIVORE, "/zoo/fxui/pictures/Lion.png");
        Animal animal2 = new Animal("Tiger", 12000, Animal.Diet.CARNIVORE, "/zoo/fxui/pictures/Tiger.png");

        cart.addItem(animal1);
        cart.addItem(animal1);
        cart.addItem(animal1);
        cart.addItem(animal2);

        assertEquals(4, cart.getTotalItems());

        cart.removeAllOfItem(animal1);

        assertEquals(1, cart.getTotalItems());
        assertFalse(cart.getCartItems().containsKey(animal1));
        assertTrue(cart.getCartItems().containsKey(animal2));
    }

    @Test
    public void testCartInitiallyEmpty() {
        Cart cart = new Cart();

        assertTrue(cart.isEmpty());
        assertEquals(0, cart.getTotalItems());
        assertEquals(0, cart.getTotalAmount());
    }

    @Test
    public void testCartGetSummary() {
        Cart cart = new Cart();
        Animal animal = new Animal("Giraffe", 7000, Animal.Diet.HERBIVORE, "/zoo/fxui/pictures/Sjiraff.png");

        cart.addItem(animal);

        String summary = cart.getSummary();
        assertNotNull(summary);
        assertFalse(summary.isEmpty());
    }

    @Test
    public void testAnimalDiet() {
        Animal carnivore = new Animal("Lion", 10000, Animal.Diet.CARNIVORE, "/zoo/fxui/pictures/Lion.png");
        Animal herbivore = new Animal("Elephant", 5000, Animal.Diet.HERBIVORE, "/zoo/fxui/pictures/Elefant.png");

        assertEquals(Animal.Diet.CARNIVORE, carnivore.getDiet());
        assertEquals(Animal.Diet.HERBIVORE, herbivore.getDiet());
    }
}
