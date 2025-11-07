package zoo.core;

import java.util.HashMap;
import java.util.Map;

public class Cart {
    private Map<Animal, Integer> cartItems = new HashMap<>();

    public void addItem(Animal animal) {

        Animal existingAnimal = findExistingAnimal(animal);
        if (existingAnimal != null) {
            cartItems.put(existingAnimal, cartItems.get(existingAnimal) + 1);
        } else {
            cartItems.put(animal, 1);
        }
    }

    public void removeItem(Animal animal) {
        Animal existingAnimal = findExistingAnimal(animal);
        if (existingAnimal != null) {
            int currentQuantity = cartItems.get(existingAnimal);
            if (currentQuantity > 1) {
                cartItems.put(existingAnimal, currentQuantity - 1);
            } else {
                cartItems.remove(existingAnimal);
            }
        }
    }

    public void removeAllOfItem(Animal animal) {
        Animal existingAnimal = findExistingAnimal(animal);
        if (existingAnimal != null) {
            cartItems.remove(existingAnimal);
        }
    }

    /**
     * Finds an existing animal in the cart that is equal to the given one.
     * <p>
     * This ensures that animals considered equal (by {@link Animal#equals(Object)})
     * are treated as the same key in the cart.
     *
     * @param animal the animal to look for
     * @return the matching animal from the cart, or {@code null} if not found
     */

    private Animal findExistingAnimal(Animal animal) {
        return cartItems.keySet().stream().filter(existingAnimal -> existingAnimal.equals(animal)).findFirst()
                .orElse(null);
    }

    public Map<Animal, Integer> getCartItems() {
        return new HashMap<>(cartItems);
    }

    public int getTotalItems() {
        return cartItems.values().stream().mapToInt(Integer::intValue).sum();
    }

    public int getTotalPrice() {
        return cartItems.entrySet().stream().mapToInt(entry -> entry.getKey().getPrice() * entry.getValue()).sum();
    }

    public int getTotalAmount() {
        return cartItems.entrySet().stream().mapToInt(entry -> entry.getValue()).sum();
    }

    public String getFormattedTotal() {
        return getTotalPrice() + " kr";
    }

    public void clear() {
        cartItems.clear();
    }

    public boolean isEmpty() {
        return cartItems.isEmpty();
    }

    /**
     * Builds a human-readable summary of the cart.
     * <p>
     * If the cart is empty, returns "Tom handlekurv". Otherwise, lists each animal
     * with quantity, price, and the total.
     *
     * @return a formatted summary of the cart contents
     */
    public String getSummary() {
        if (isEmpty()) {
            return "Tom handlekurv";
        }

        StringBuilder summary = new StringBuilder();
        summary.append("Handlekurv (").append(getTotalItems()).append(" dyr):\n");

        for (Map.Entry<Animal, Integer> entry : cartItems.entrySet()) {
            Animal animal = entry.getKey();
            Integer quantity = entry.getValue();
            summary.append("- ").append(quantity).append("x ").append(animal.getDisplayName()).append(" (")
                    .append(animal.getPrice()).append(" kr hver)\n");
        }

        summary.append("Total: ").append(getFormattedTotal());
        return summary.toString();
    }

    @Override
    public String toString() {
        return getSummary();
    }
}