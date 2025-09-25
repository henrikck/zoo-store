package zoo.ui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Cell;
import javafx.scene.text.Text;
import zoo.core.Animal;
import zoo.core.Cart;
import zoo.core.FileHandling;
import zoo.core.Filter;
import zoo.core.Animal.Diet;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.GridPane;

public class Controller {

    private Cart cart = new Cart();

    @FXML
    private Button myButton;

    @FXML
    private Text LøveAntallText;

    @FXML
    private Text TigerAntallText;

    @FXML
    private Text SumText;

    // SORTBOX START

    @FXML
    private ComboBox<String> sortBox;

    @FXML
    private GridPane grid;

    private final List<Animal> animals = new ArrayList<>();

    private final Map<Animal, List<Node>> nodesByAnimal = new HashMap<>();

    private static final int COLS = 2;

    // START: Generert for å løse bug - kildehenvis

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

    private static int colOf(Node n) {
        Integer c = GridPane.getColumnIndex(n);
        return c == null ? 0 : c;
    }

    private static int rowOf(Node n) {
        Integer r = GridPane.getRowIndex(n);
        return r == null ? 0 : r;
    }

    // SLUTT: Generert for å løse bug - kildehenvis

    @FXML
    public void initialize() {

        animals.addAll(List.of(
                new Animal("Løve", "10000", Diet.CARNIVORE),
                new Animal("Tiger", "12000", Diet.CARNIVORE),
                new Animal("Nesehorn", "8000", Diet.HERBIVORE),
                new Animal("Elefant", "5000", Diet.HERBIVORE),
                new Animal("Zebra", "1000", Diet.HERBIVORE),
                new Animal("Sjiraff", "7000", Diet.HERBIVORE)));

        // START: Generert for å løse bug - kildehenvis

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

        // SLUTT: Generert for å løse bug - kildehenvis

        for (int i = 0; i < animals.size(); i++) {
            Animal a = animals.get(i);
            List<Node> nodes = byCell.get(cellsInVisualOrder.get(i));
            nodesByAnimal.put(a, nodes);
            for (Node n : nodes)
                n.setUserData(a);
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

        if (choice.equals("A-Z")) {
            ordered = Filter.sortAZ(animals);
        } else if (choice.equals("Z-A")) {
            ordered = Filter.sortZA(animals);
        } else if (choice.equals("Low-High")) {
            ordered = Filter.sortPriceLowHigh(animals);
        } else {
            ordered = Filter.sortPriceHighLow(animals);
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

    // SORTBOX END

    @FXML
    private void handleClick() {
        myButton.setText("Clicked!");
    }

    @FXML
    private void handleKjøpLøveClick() {
        this.cart.addLion();
        this.LøveAntallText.setText(String.valueOf(this.cart.getNumberOfLions()));
        this.SumText.setText(this.cart.getTotal());
        FileHandling.saveCartToFile(this.cart.getNumberOfLions(), this.cart.getNumberOfTigers(), "cart.txt");
    }

    @FXML
    private void handleKjøpTigerClick() {
        this.cart.addTiger();
        this.TigerAntallText.setText(String.valueOf(this.cart.getNumberOfTigers()));
        this.SumText.setText(this.cart.getTotal());
        FileHandling.saveCartToFile(this.cart.getNumberOfLions(), this.cart.getNumberOfTigers(), "cart.txt");
    }

    @FXML
    private void handleBetalClick() {
        System.out.println("Betaling trykket");
        this.cart.resetCart();
        this.LøveAntallText.setText(String.valueOf(this.cart.getNumberOfLions()));
        this.TigerAntallText.setText(String.valueOf(this.cart.getNumberOfTigers()));
        this.SumText.setText(this.cart.getTotal());
        FileHandling.saveCartToFile(this.cart.getNumberOfLions(), this.cart.getNumberOfTigers(), "cart.txt");

    }

}
