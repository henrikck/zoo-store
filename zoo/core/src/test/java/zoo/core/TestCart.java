package zoo.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class TestCart {

    Animal tiger = new Animal(
        "Tiger",
        12000,
        Animal.Diet.CARNIVORE,
        "src/main/resources/zoo/fxui/pictures/Lion.png"
    );
    Animal lion = new Animal(
        "Lion",
        10000,
        Animal.Diet.CARNIVORE,
        "src/main/resources/zoo/fxui/pictures/Lion.png"
    );
    Animal elephant = new Animal(
        "Elephant",
        5000,
        Animal.Diet.HERBIVORE,
        "src/main/resources/zoo/fxui/pictures/Elephant.png"
    );
    Animal zebra = new Animal(
        "Zebra",
        1000,
        Animal.Diet.HERBIVORE,
        "src/main/resources/zoo/fxui/pictures/Zebra.png"
    );
    Animal giraffe = new Animal(
        "Giraffe",
        7000,
        Animal.Diet.HERBIVORE,
        "src/main/resources/zoo/fxui/pictures/Giraffe.png"
    );
    Animal rhino = new Animal(
        "Rhino",
        8000,
        Animal.Diet.HERBIVORE,
        "src/main/resources/zoo/fxui/pictures/Rhino.png"
    );

    @Test
    public void JohannesUlvangFirst() {
        Cart cart = new Cart();

        cart.addItem(tiger);
        cart.addItem(tiger);
        cart.addItem(lion);
        cart.addItem(lion);
        cart.addItem(lion);
        cart.addItem(lion);

        Integer total = 2 * 12000 + 4 * 10000;
        assertEquals(6, cart.getTotalItems());
        assertEquals(total, cart.getTotalPrice());
    }

    @Test
    public void MiriamJohansonFirst() {
        Cart cart = new Cart();
        cart.addItem(lion);
        cart.addItem(tiger);
        cart.addItem(tiger);
        cart.addItem(tiger);

        Integer total = 10000 + 3 * 12000;
        assertEquals(4, cart.getTotalItems());
        assertEquals(total, cart.getTotalPrice());
    }

    @Test
    public void JohannesUlvangSecond() {
        Cart cart = new Cart();
        for (int i = 0; i < 8; i++) {
            cart.addItem(zebra);
        }
        assertEquals(8, cart.getTotalItems());

        cart.removeItem(zebra);
        Integer total = 7 * 1000;
        assertEquals(7, cart.getTotalItems());
        assertEquals(total, cart.getTotalPrice());
    }

    @Test
    public void MiriamJohansonSecond() {
        Cart cart = new Cart();
        cart.addItem(elephant);
        cart.addItem(elephant);
        cart.addItem(elephant);

        Integer total = 3 * 5000;
        assertEquals(3, cart.getTotalItems());
        assertEquals(total, cart.getTotalPrice());
    }

    @Test
    public void PederAndresen() {
        Cart cart = new Cart();
        cart.addItem(rhino);
        cart.addItem(giraffe);
        cart.addItem(lion);
        cart.addItem(zebra);
        System.out.println(cart.getCartItems().toString());
        System.out.println(cart.getTotalPrice());
        Integer total = 8000 + 7000 + 10000 + 1000;
        assertEquals(total, cart.getTotalPrice());
        total -= 1000;
        cart.removeItem(zebra);
        assertEquals(total, cart.getTotalPrice());
        assertTrue(cart.getTotalPrice() <= 25000);
    }

    @Test
    public void Empty() {
        Cart cart = new Cart();
        assertTrue(cart.isEmpty());
        assertEquals(0, cart.getTotalItems());
        assertEquals(0, cart.getTotalPrice());
    }

    @Test
    public void RemoveAll() {
        Cart cart = new Cart();

        cart.addItem(lion);
        cart.addItem(lion);
        cart.addItem(lion);

        assertEquals(3, cart.getTotalItems());

        cart.removeAllOfItem(lion);

        assertTrue(cart.isEmpty());
        assertEquals(0, cart.getTotalItems());
    }
}
