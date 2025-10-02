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
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import zoo.core.Animal;
import zoo.core.Animal.Diet;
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


    //private ObjectMapper mapper = new ObjectMapper();

    @FXML
    private ComboBox<String> sortBox;
    @FXML
    private GridPane grid;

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
        //ObjectMapper mapper = new ObjectMapper();
        //Cart loadCart = mapper.readValue(new File(SAVING_PATH), Cart.class);
        //CartController.setCart(loadCart, this::updateMainWindowDisplay);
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
                node.setUserData(animal);


                if (node instanceof Button) {
                    Button button = (Button) node;
                    button.setOnAction(e -> {
                        cart.addItem(animal);
                        updateMainWindowDisplay();
                        System.out.println("La til " + animal.getDisplayName() + " i handlekurven! Antall dyr: " + cart.getTotalItems());
                    });
                }
            }
        }


        sortBox.getItems().setAll("A-Z", "Z-A", "Low-High", "High-Low");
        sortBox.setValue("A-Z");
        sortBox.setOnAction(e -> onSortChanged());

        onSortChanged();
    }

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

    private Stage findMainStage() {
        if (sortBox != null && sortBox.getScene() != null) {
            return (Stage) sortBox.getScene().getWindow();
        }
        if (grid != null && grid.getScene() != null) {
            return (Stage) grid.getScene().getWindow();
        }
        return null;
    }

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