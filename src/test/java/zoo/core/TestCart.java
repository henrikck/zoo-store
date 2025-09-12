package zoo.core;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestCart {
    @Test
    public void JohannesUlvang() {
        Cart cart = new Cart();
        cart.addTiger();
        cart.addTiger();
        cart.addLion();
        cart.addLion();
        cart.addLion();
        cart.addLion();
        Integer total = 2*600 + 4*500;
        assertEquals(2, cart.getNumberOfTigers());
        assertEquals(4, cart.getNumberOfLions());
        assertEquals(total.toString(), cart.getTotal());
    }
    @Test
    public void MiriamJohanson() {
        Cart cart = new Cart();
        cart.addTiger();
        cart.addTiger();
        cart.addTiger();
        cart.addLion();
        Integer total = 3*600 + 500;
        assertEquals(1, cart.getNumberOfLions());
        assertEquals(3, cart.getNumberOfTigers());
        assertEquals(total.toString(), cart.getTotal());
    }
}
