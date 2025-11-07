package zoo.fxui;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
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

    // PARTIAL HELP FROM TUTORIAL https://www.tutorialspoint.com/jackson/index.htm
    public static List<Animal> generateAnimalsFromJSON() {
        List<Animal> animalsFromJSON = new ArrayList<>();
        try {
            try (
                InputStream is = ZooHelper.class.getResourceAsStream(
                    "/zoo/fxui/animals.json"
                )
            ) {
                if (is == null) {
                    throw new IllegalArgumentException(
                        "Resource not found: /zoo/fxui/animals.json"
                    );
                }
                ObjectMapper mapper = new ObjectMapper();
                animalsFromJSON = mapper.readValue(
                    is,
                    new TypeReference<List<Animal>>() {}
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return animalsFromJSON;
    }

    // END OF PARTIAL TUTORIAL HELP

    // GENERATED USING CHATGPT
    public static Image getImageFromPath(String path) {
        // Sørger for at path starter med / og peker riktig i resources
        if (!path.startsWith("/")) {
            path = "/" + path;
        }

        // Bruk klasselasteren til ZooHelper for å hente fra classpath
        URL resource = ZooHelper.class.getResource(path);
        if (resource == null) {
            System.err.println("⚠️ Resource not found (classpath): " + path);
            throw new IllegalArgumentException("Couldn't load image: " + path);
        }

        return new Image(resource.toExternalForm());
    }

    // END OF CHATGPT GENERATION

    public static GridPane generateGridPaneFromAnimals(
        List<Animal> animals,
        Class<?> resourceClass
    ) {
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

            String imagePath = animal.getImagePath();
            System.out.println("Prøver å laste: " + imagePath);

            InputStream is = ZooHelper.class.getResourceAsStream(imagePath);
            System.out.println(is != null ? "Found!" : "Not found!");

            Image image;
            image = getImageFromPath(imagePath);
            ImageView animalImage = new ImageView(image);

            ImageView buttonImage = new ImageView(
                getImageFromPath("/zoo/fxui/pictures/add-icon.png")
            );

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
                    "-fx-fill: #333;"
            );

            priceText.setStyle(
                "-fx-font-size: 16px;" +
                    "-fx-text-fill: #666;" +
                    "-fx-font-style: italic;"
            );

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

    private static void addAllDescendents(
        Parent parent,
        ArrayList<Node> nodes
    ) {
        for (Node node : parent.getChildrenUnmodifiable()) {
            nodes.add(node);
            if (node instanceof Parent) addAllDescendents((Parent) node, nodes);
        }
    }
    // TUTORIAL END
}
