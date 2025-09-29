package zoo.core.utils;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.io.FileUtils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import zoo.core.Animal;

public class ZooHelper {
    private static final String ANIMALS_PATH = "src/main/resources/zoo/core/animals.json";

    // PARTIAL HELP FROM TUTORIAL https://www.tutorialspoint.com/jackson/index.htm
    public static List<Animal> generateAnimalsFromJSON() {
        String JSONString = new String();
        try {
            JSONString = FileUtils.readFileToString(new File(ANIMALS_PATH), StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
        }

        ObjectMapper mapper = new ObjectMapper();
        List<Animal> dyrFraJSON = new ArrayList<Animal>() {
        };
        try {
            dyrFraJSON = mapper.readValue(JSONString, new TypeReference<List<Animal>>() {
            });
        } catch (Exception e) {
            e.printStackTrace();
        }

        for (Animal animal : dyrFraJSON) {
            System.out.println(animal.getSpecies());
        }

        return dyrFraJSON;
    }
    // END OF PARTIAL TUTORIAL HELP

    // GENERATED USING CHATGPT
    public static Image getImageFromPath(String path) {
        try {
            File file = new File(path);
            Image image = new Image(file.toURI().toURL().toString());
            return image;
        } catch (Exception e) {
            e.printStackTrace();
            throw new IllegalArgumentException("Couldnt find image");
        }
    }
    // END OF CHATGPT GENERATION

    public static GridPane generateGridPaneFromAnimals(List<Animal> animals) {
        GridPane gridPane = new GridPane();

        final int COLUMNS = 2;
        int counter = 0;

        // Gridpane settings
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setHgap(20);
        gridPane.setVgap(20);
        gridPane.setId("grid");

        for (Animal animal : animals) {
            // Making Javafx elements using animal properties
            Text speciesText = new Text(animal.getDisplayName());
            Text priceText = new Text(animal.getFormattedPrice());
            ImageView animalImage = new ImageView(getImageFromPath(animal.getImagePath()));
            ImageView buttonImage = new ImageView(getImageFromPath("src/main/resources/zoo/ui/pictures/add-icon.png"));
            Button button = new Button();
            VBox vBox = new VBox();
            HBox hBox = new HBox();

            vBox.getChildren().addAll(speciesText, priceText, button);
            hBox.getChildren().addAll(vBox, animalImage);

            // Javafx element settings
            animalImage.setFitWidth(160);
            animalImage.setFitHeight(120);
            buttonImage.setFitHeight(40);
            buttonImage.setFitWidth(40);
            button.setGraphic(buttonImage);

            VBox.setMargin(button, new Insets(10, 0, 0, 0));

            speciesText.setStyle(
                    "-fx-font-size: 20px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-fill: #333;");

            priceText.setStyle(
                    "-fx-font-size: 16px;" +
                            "-fx-text-fill: #666;" +
                            "-fx-font-style: italic;");

            gridPane.add(hBox, counter % COLUMNS, counter / 2);
            counter++;
        }
        return gridPane;
    }

    // TUTORIAL
    // https://stackoverflow.com/questions/24986776/how-do-i-get-all-nodes-in-a-parent-in-javafx
    public static ArrayList<Node> getAllNodes(Parent root) {
        ArrayList<Node> nodes = new ArrayList<Node>();
        addAllDescendents(root, nodes);
        return nodes;
    }

    private static void addAllDescendents(Parent parent, ArrayList<Node> nodes) {
        for (Node node : parent.getChildrenUnmodifiable()) {
            nodes.add(node);
            if (node instanceof Parent)
                addAllDescendents((Parent) node, nodes);
        }
    }
    // TUTORIAL END
}
