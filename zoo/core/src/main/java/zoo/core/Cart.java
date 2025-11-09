package zoo.core;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a shopping cart that holds animals and their quantities.
 */
public class Cart {
  private Map<Animal, Integer> cartItems = new HashMap<>();

  /**
   * Adds one animal to the cart.
   *
   * @param animal the animal to add
   */
  public void addItem(final Animal animal) {
    Animal existingAnimal = findExistingAnimal(animal);
    if (existingAnimal != null) {
      cartItems.put(existingAnimal,
          cartItems.get(existingAnimal) + 1);
    } else {
      cartItems.put(animal, 1);
    }
  }

  /**
   * Removes one animal from the cart.
   *
   * @param animal the animal to remove
   */
  public void removeItem(final Animal animal) {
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

  /**
   * Removes all instances of an animal from the cart.
   *
   * @param animal the animal to remove completely
   */
  public void removeAllOfItem(final Animal animal) {
    Animal existingAnimal = findExistingAnimal(animal);
    if (existingAnimal != null) {
      cartItems.remove(existingAnimal);
    }
  }

  /**
   * Finds an existing animal in the cart that is equal to the given one.
   *
   * <p>This ensures that animals considered equal (by
   * {@link Animal#equals(Object)}) are treated as the same key in the cart.
   *
   * @param animal the animal to look for
   * @return the matching animal from the cart, or {@code null} if not found
   */
  private Animal findExistingAnimal(final Animal animal) {
    return cartItems.keySet().stream()
        .filter(existingAnimal -> existingAnimal.equals(animal))
        .findFirst()
        .orElse(null);
  }

  /**
   * Gets all cart items.
   *
   * @return a copy of the cart items map
   */
  public Map<Animal, Integer> getCartItems() {
    return new HashMap<>(cartItems);
  }

  /**
   * Gets total items.
   *
   * @return the total number of items in the cart
   */
  public int getTotalItems() {
    return cartItems.values().stream()
        .mapToInt(Integer::intValue).sum();
  }

  /**
   * Gets total price.
   *
   * @return the total price of all items in the cart
   */
  public int getTotalPrice() {
    return cartItems.entrySet().stream()
        .mapToInt(entry -> entry.getKey().getPrice()
            * entry.getValue()).sum();
  }

  /**
   * Gets total amount.
   *
   * @return the total amount of items
   */
  public int getTotalAmount() {
    return cartItems.entrySet().stream()
        .mapToInt(entry -> entry.getValue()).sum();
  }

  /**
   * Gets formatted total.
   *
   * @return the formatted total price
   */
  public String getFormattedTotal() {
    return getTotalPrice() + " kr";
  }

  /**
   * Clears the cart.
   */
  public void clear() {
    cartItems.clear();
  }

  /**
   * Checks if cart is empty.
   *
   * @return true if cart is empty, false otherwise
   */
  public boolean isEmpty() {
    return cartItems.isEmpty();
  }

  /**
   * Builds a human-readable summary of the cart.
   *
   * <p>If the cart is empty, returns "Tom handlekurv". Otherwise,
   * lists each animal with quantity, price, and the total.
   *
   * @return a formatted summary of the cart contents
   */
  public String getSummary() {
    if (isEmpty()) {
      return "Tom handlekurv";
    }

    StringBuilder summary = new StringBuilder();
    summary.append("Handlekurv (").append(getTotalItems())
        .append(" dyr):\n");

    for (Map.Entry<Animal, Integer> entry : cartItems.entrySet()) {
      Animal animal = entry.getKey();
      Integer quantity = entry.getValue();
      summary.append("- ").append(quantity).append("x ")
          .append(animal.getDisplayName()).append(" (")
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
