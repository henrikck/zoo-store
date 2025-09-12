package zoo.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;


public class Controller {

    @FXML
    private Button myButton;

    @FXML
    private void handleClick() {
        myButton.setText("Clicked!");
    }
}
