package zoo.ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import zoo.core.Animal;
import zoo.core.utils.ZooHelper;
import zoo.persistance.FileHandler;
import zoo.core.Cart;
import zoo.core.Filter;

import java.util.*;
import java.util.stream.Collectors;

/*
import com.fasterxml.jackson.core.exc.StreamWriteException;
import com.fasterxml.jackson.databind.DatabindException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
*/

public class Controller {

    private static final int COLS = 2;
    private List<Animal> animals = ZooHelper.generateAnimalsFromJSON();
    private final Map<Animal, List<Node>> nodesByAnimal = new HashMap<>();
    private final Cart cart = new Cart();
  
    private static final String SAVING_PATH = "src/main/resources/zoo/core/saving.json";

    @FXML
    private ComboBox<String> sortBox;

    @FXML
    private StackPane stackPane;

    private static int colOf(Node n) {
        Integer c = GridPane.getColumnIndex(n);
        return c == null ? 0 : c;
    }

    private static int rowOf(Node n) {
        Integer r = GridPane.getRowIndex(n);
        return r == null ? 0 : r;
    }

    @FXML
    private Label cartItemCount;

    @FXML
    private Circle cartItemCountCircle;

    @FXML
    public void initialize() {

        GridPane grid = ZooHelper.generateGridPaneFromAnimals(animals);
        stackPane.getChildren().add(grid);
      
        updateCartCounter();

        Map<Cell, List<Node>> byCell = grid.getChildren().stream()
                .collect(Collectors.groupingBy(n -> new Cell(colOf(n), rowOf(n))));

        List<Cell> cellsInVisualOrder = new ArrayList<>(byCell.keySet());
        cellsInVisualOrder.sort(Comparator
                .comparingInt((Cell c) -> c.row)
                .thenComparingInt(c -> c.col));

        if (cellsInVisualOrder.size() != animals.size()) {
            throw new IllegalStateException(
                    "Forventer " + animals.size() + " ruter i GridPane, fant " + cellsInVisualOrder.size());
        }

        for (int i = 0; i < animals.size(); i++) {
            Animal animal = animals.get(i);
            List<Node> nodes = byCell.get(cellsInVisualOrder.get(i));
            nodesByAnimal.put(animal, nodes);
            for (Node node : nodes) {
                HBox hBox = (HBox) node;
                ArrayList<Node> children = ZooHelper.getAllNodes(hBox);
                for (Node child : children) {
                    if (child instanceof Button) {
                        Button button = (Button) child;
                        button.setOnAction(e -> {
                        cart.addItem(animal);
                        updateMainWindowDisplay();
                        System.out.println("La til " + animal.getDisplayName() + " i handlekurven! Antall dyr: "
                                + cart.getTotalItems());
                    });
                    }
                }
            }

        }

        sortBox.getItems().setAll("A-Z", "Z-A", "Low-High", "High-Low");
        sortBox.setValue("A-Z");
        sortBox.setOnAction(e -> onSortChanged());

        onSortChanged();
    }
    /**
     * Handles the action event triggered when the user selects a new sort option
     * from the {@link #sortBox} combo box.
     * <p>
     * Based on the selected option, this method calls the appropriate sorting
     * method in {@link Filter} to produce a new ordered list of {@link Animal}
     * objects. The resulting list is then passed to
     * {@link #relayoutByOrder(List)} to update the visual arrangement of the
     * tiles in the grid.
     * </p>
     *
     * <p>
     * Supported sort options:
     * <ul>
     * <li>"A-Z" – sorts animals alphabetically by species name (ascending).</li>
     * <li>"Z-A" – sorts animals alphabetically by species name (descending).</li>
     * <li>"Low-High" – sorts animals by price in ascending order.</li>
     * <li>"High-Low" – sorts animals by price in descending order.</li>
     * </ul>
     * </p>
     */
    @FXML
    private void onSortChanged() {
        String choice = sortBox.getSelectionModel().getSelectedItem();

        List<Animal> ordered;

        switch (choice) {
            case "A-Z":
                ordered = Filter.sortAZ(animals);
                break;
            case "Z-A":
                ordered = Filter.sortZA(animals);
                break;
            case "Low-High":
                ordered = Filter.sortPriceLowHigh(animals);
                break;
            default:
                ordered = Filter.sortPriceHighLow(animals);
                break;
        }

        relayoutByOrder(ordered);
    }

    /**
     * Re-arranges the nodes in the {@link GridPane} so that their layout matches
     * the order of the given list of {@link Animal} objects.
     * <p>
     * Each {@code Animal} is mapped to a group of {@link Node}s (labels, images,
     * buttons, etc.) that together represent one tile in the grid. This method
     * updates the grid constraints ({@code row} and {@code col}) of all nodes
     * in each group so that tiles are displayed in the same sequence as in the
     * provided {@code order} list.
     * </p>
     *
     * <p>
     * The layout is calculated row by row, using the constant {@code COLS} to
     * determine how many columns the grid should have. Visibility and layout
     * management of each node are also enforced to ensure they are displayed.
     * </p>
     *
     * @param order the list of animals defining the new display order.
     *              Must match the animals previously registered in
     *              {@code nodesByAnimal}.
     */

    private void relayoutByOrder(List<Animal> order) {
        for (int i = 0; i < order.size(); i++) {
            int col = i % COLS;
            int row = i / COLS;
            List<Node> group = nodesByAnimal.get(order.get(i));
            if (group == null)
                continue;
            for (Node tilePart : group) {
                GridPane.setColumnIndex(tilePart, col);
                GridPane.setRowIndex(tilePart, row);
                tilePart.setVisible(true);
                tilePart.setManaged(true);
            }
        }
    }

    /**
     * Opens the shopping cart view in a new modal window.
     * <p>
     * This method loads the {@code Cart.fxml} file using an {@link FXMLLoader},
     * retrieves its {@link CartController}, and injects the current cart object
     * together with a callback method to update the main window display when
     * changes occur. The cart view is displayed in a new {@link Stage} with
     * {@link Modality#APPLICATION_MODAL}, blocking interaction with the main
     * window until the cart window is closed.
     * </p>
     *
     * <p>
     * If the {@code CartController} cannot be loaded, or if an exception occurs
     * while opening the view, an error message is printed to {@code System.err}.
     * </p>
     *
     * <p>
     * The window title shows the current number of items in the cart, and the
     * main window is set as the owner of the cart window if available.
     * </p>
     */

    @FXML
    private void openCartView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/zoo/ui/Cart.fxml"));
            Parent root = loader.load();
            CartController cartController = loader.getController();
            if (cartController != null) {
                cartController.setCart(cart, this::updateMainWindowDisplay);
                
                
                //cartController.setCart(new Cart(), this::updateMainWindowDisplay);

                Stage cartStage = new Stage();
                cartStage.setTitle("Handlekurv - " + cart.getTotalItems() + " dyr");
                cartStage.setScene(new Scene(root, 2000, 1600.0));
                cartStage.initModality(Modality.APPLICATION_MODAL);
                Stage mainStage = findMainStage();
                if (mainStage != null) {
                    cartStage.initOwner(mainStage);
                }
                cartStage.showAndWait();
                updateMainWindowDisplay();
            } else {
                System.err.println("Failed to load cart controller from FXML");
            }

        } catch (Exception e) {
            System.err.println("feil ved å opne handlekurven: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Finds and returns the main application stage.
     * <p>
     * Tries to get the stage from {@code sortBox}, then from {@code grid}.
     * Returns {@code null} if no stage is found.
     * </p>
     *
     * @return the main stage, or {@code null} if not available
     */

    private Stage findMainStage() {
        if (sortBox != null && sortBox.getScene() != null) {
            return (Stage) sortBox.getScene().getWindow();
        }
        return null;
    }

    /**
     * Updates the main window display of the shopping cart.
     * <p>
     * Prints cart contents to the console and refreshes the cart counter.
     * </p>
     */
    private void updateMainWindowDisplay() {
        System.out.println("Handlekurv oppdatert:");
        if (cart.isEmpty()) {
            System.out.println("Handlekurven er tom.");
        } else {
            System.out.println("handlekurv:");
            Map<Animal, Integer> items = cart.getCartItems();
            for (Map.Entry<Animal, Integer> entry : items.entrySet()) {
                Animal animal = entry.getKey();
                Integer quantity = entry.getValue();
                System.out.println("- " + quantity + "x " + animal.getDisplayName() +
                        " (" + animal.getPrice() + " kr pr) - " + animal.getDiet().getDisplayName());
            }
            System.out.println("Totalt: " + cart.getFormattedTotal() + " (" + cart.getTotalItems() + " dyr)");
        }
        updateCartCounter();


        FileHandler.saveCartToFile(cart, SAVING_PATH);

        /*
        try {
            mapper.writeValue(new File(SAVING_PATH), cart);
        } catch (StreamWriteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (DatabindException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }*/

        System.out.println("==================");
    }

    /**
     * Updates the cart counter display.
     * <p>
     * Hides the counter if the cart is empty, otherwise shows it with the
     * current total item count.
     * </p>
     */
    private void updateCartCounter() {
        if (cart.isEmpty()) {
            cartItemCount.setVisible(false);
            cartItemCountCircle.setVisible(false);
        } else {
            cartItemCount.setVisible(true);
            cartItemCountCircle.setVisible(true);
            cartItemCount.setText(Integer.toString(cart.getTotalAmount()));
        }
    }

    private static final class Cell {
        final int col;
        final int row;

        Cell(int col, int row) {
            this.col = col;
            this.row = row;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Cell))
                return false;
            Cell c = (Cell) o;
            return col == c.col && row == c.row;
        }

        @Override
        public int hashCode() {
            return Objects.hash(col, row);
        }
    }
}