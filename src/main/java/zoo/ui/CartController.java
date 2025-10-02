package zoo.ui;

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
import zoo.persistance.FileHandler;

// --- END ---

import java.util.Map;


public class CartController {

    private Cart cart;
    private Runnable onCartUpdated;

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

    public void setCart(Cart cart, Runnable onCartUpdated) {
        this.cart = cart;
        this.onCartUpdated = onCartUpdated;
        updateCartDisplay();
    }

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

    private void showEmptyCart() {
        if (emptyCartLabel != null) {
            emptyCartLabel.setVisible(true);
            emptyCartLabel.setManaged(true);
        }
        if (checkoutButton != null) {
            checkoutButton.setDisable(true);
        }
    }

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

    private HBox createAnimalRow(Animal animal, Integer quantity) {
        HBox itemRow = new HBox(10);
        itemRow.setAlignment(Pos.CENTER_LEFT);

        VBox animalInfo = createAnimalInfoSection(animal, quantity);


        HBox controls = createControlsSection(animal, quantity);

        itemRow.getChildren().addAll(animalInfo, controls);
        HBox.setHgrow(animalInfo, Priority.ALWAYS);

        return itemRow;
    }

    private VBox createAnimalInfoSection(Animal animal, Integer quantity) {
        VBox animalInfo = new VBox(2);


        Label nameLabel = new Label(animal.getDisplayName());

        Label descLabel = new Label(animal.getDescription());


        Label priceInfo = new Label(animal.getPrice() + " kr × " + quantity + " = " + (animal.getPrice() * quantity) + " kr");

        animalInfo.getChildren().addAll(nameLabel, descLabel, priceInfo);
        return animalInfo;
    }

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

        controls.getChildren().addAll(minusButton, quantityLabel, plusButton, removeAllButton);
        return controls;
    }

    private void updateTotals() {
        if (cart != null && totalPriceText != null) {
            totalPriceText.setText(cart.getFormattedTotal());
        }
    }

    private void notifyCartUpdated() {
        if (onCartUpdated != null) {
            onCartUpdated.run();
        }
    }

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

    @FXML
    private void handleClearCart() {
        if (cart != null) {
            cart.clear();
            updateCartDisplay();
            notifyCartUpdated();
        }
        //Cart c = FileHandler.loadCartFromFile("src/main/resources/zoo/core/saving.json");
        //setCart(c, onCartUpdated);
    }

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