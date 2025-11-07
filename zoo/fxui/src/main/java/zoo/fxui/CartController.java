package zoo.fxui;

import java.util.Map;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import zoo.core.Animal;
import zoo.core.Cart;

// --- END ---

public class CartController {

    private Cart cart;
    private Runnable onCartUpdated;
    private String username;
    private ApiService apiService;

    @FXML
    private VBox cartItemsContainer;

    @FXML
    private Text totalPriceText;

    @FXML
    private Button checkoutButton;

    @FXML
    private Button closeButton;

    @FXML
    private Label emptyCartLabel;

    /**
     * Sets the cart and a callback to run when the cart updates.
     * Also refreshes the cart display right away.
     *
     * @param cart          the cart to display
     * @param onCartUpdated code to run when the cart changes
     */

    public void setCart(Cart cart, Runnable onCartUpdated) {
        this.cart = cart;
        this.onCartUpdated = onCartUpdated;
        updateCartDisplay();
    }

    /**
     * Sets the username for API communication.
     *
     * @param username the logged-in username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Sets the API service for REST communication.
     *
     * @param apiService the API service instance
     */
    public void setApiService(ApiService apiService) {
        this.apiService = apiService;
    }

    /**
     * Refreshes the cart display in the UI.
     * Clears old items, shows either an empty message or the cart items,
     * and updates the total price.
     */

    private void updateCartDisplay() {
        if (cartItemsContainer != null) {
            cartItemsContainer.getChildren().clear();
        }

        if (cart != null) {
            Map<Animal, Integer> cartItems = cart.getCartItems();

            if (cartItems.isEmpty()) {
                showEmptyCart();
            } else {
                showCartItems(cartItems);
            }

            updateTotals();
        }
    }

    /**
     * Shows the empty cart message and disables the checkout button.
     */
    private void showEmptyCart() {
        if (emptyCartLabel != null) {
            emptyCartLabel.setVisible(true);
            emptyCartLabel.setManaged(true);
        }
        if (checkoutButton != null) {
            checkoutButton.setDisable(true);
        }
    }

    /**
     * Displays the cart items in the UI.
     * Hides the empty message, enables checkout, and adds each item row.
     *
     * @param cartItems the items in the cart
     */
    private void showCartItems(Map<Animal, Integer> cartItems) {
        if (emptyCartLabel != null) {
            emptyCartLabel.setVisible(false);
            emptyCartLabel.setManaged(false);
        }
        if (checkoutButton != null) {
            checkoutButton.setDisable(false);
        }

        for (Map.Entry<Animal, Integer> itemEntry : cartItems.entrySet()) {
            Animal animal = itemEntry.getKey();
            Integer quantity = itemEntry.getValue();

            if (quantity > 0) {
                HBox itemRow = createAnimalRow(animal, quantity);
                if (cartItemsContainer != null) {
                    cartItemsContainer.getChildren().add(itemRow);
                }
            }
        }
    }

    /**
     * Creates a row in the cart UI for a given animal and quantity.
     * Includes animal info on the left and controls on the right.
     *
     * @param animal   the animal in the cart
     * @param quantity how many of this animal
     * @return an HBox representing the cart row
     */

    private HBox createAnimalRow(Animal animal, Integer quantity) {
        HBox itemRow = new HBox(10);
        itemRow.setAlignment(Pos.CENTER_LEFT);

        VBox animalInfo = createAnimalInfoSection(animal, quantity);

        HBox controls = createControlsSection(animal, quantity);

        itemRow.getChildren().addAll(animalInfo, controls);
        HBox.setHgrow(animalInfo, Priority.ALWAYS);

        return itemRow;
    }

    /**
     * Creates the info section for a cart item.
     * Shows name, description, and price calculation.
     *
     * @param animal   the animal in the cart
     * @param quantity how many of this animal
     * @return a VBox with the item info
     */

    private VBox createAnimalInfoSection(Animal animal, Integer quantity) {
        VBox animalInfo = new VBox(2);

        Label nameLabel = new Label(animal.getDisplayName());

        Label descLabel = new Label(animal.getDescription());

        Label priceInfo = new Label(
            animal.getPrice() +
                " kr × " +
                quantity +
                " = " +
                (animal.getPrice() * quantity) +
                " kr"
        );

        animalInfo.getChildren().addAll(nameLabel, descLabel, priceInfo);
        return animalInfo;
    }

    /**
     * Creates the control section for a cart item.
     * Lets the user increase, decrease, or remove the item.
     *
     * @param animal   the animal in the cart
     * @param quantity how many of this animal
     * @return an HBox with the item controls
     */
    private HBox createControlsSection(Animal animal, Integer quantity) {
        HBox controls = new HBox(5);
        controls.setAlignment(Pos.CENTER_RIGHT);

        Label quantityLabel = new Label("Antall: " + quantity);

        Button minusButton = new Button("−");
        minusButton.setOnAction(e -> {
            cart.removeItem(animal);
            updateCartDisplay();
            notifyCartUpdated();
        });

        Button plusButton = new Button("+");
        plusButton.setOnAction(e -> {
            cart.addItem(animal);
            updateCartDisplay();
            notifyCartUpdated();
        });

        Button removeAllButton = new Button("Slett alle");
        removeAllButton.setOnAction(e -> {
            cart.removeAllOfItem(animal);
            updateCartDisplay();
            notifyCartUpdated();
        });

        controls
            .getChildren()
            .addAll(minusButton, quantityLabel, plusButton, removeAllButton);
        return controls;
    }

    /**
     * Updates the total price text with the cart's current total.
     */
    private void updateTotals() {
        if (cart != null && totalPriceText != null) {
            totalPriceText.setText(cart.getFormattedTotal());
        }
    }

    /**
     * Runs the update callback if one is set.
     */

    private void notifyCartUpdated() {
        if (onCartUpdated != null) {
            onCartUpdated.run();
        }
    }

    /**
     * Handles the checkout action.
     * Prints the order, clears the cart, updates the display,
     * notifies listeners, and closes the window.
     */

    @FXML
    private void handleCheckout() {
        if (cart != null && !cart.isEmpty()) {
            System.out.println("Checkout: ");
            System.out.println(cart.getSummary());
            cart.clear();
            updateCartDisplay();
            notifyCartUpdated();
            System.out.println("Ordre mottatt! Takk for handelen.");
            handleClose();
        }
    }

    /**
     * Handles the clear cart action.
     * Empties the cart, updates the display, and notifies listeners.
     */
    @FXML
    private void handleClearCart() {
        if (cart != null) {
            cart.clear();
            updateCartDisplay();
            notifyCartUpdated();
        }
        //Cart c = FileHandler.loadCartFromFile("../core/src/main/resources/zoo/core/saving.json");
        //setCart(c, onCartUpdated);
    }

    /**
     * Handles closing the window.
     * Closes the stage if the close button exists, otherwise logs an error.
     */
    @FXML
    private void handleClose() {
        if (closeButton != null) {
            Stage stage = (Stage) closeButton.getScene().getWindow();
            stage.close();
        } else {
            System.out.println("Feil ved å lukke vindu - closeButton er null");
        }
    }
}
