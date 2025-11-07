package zoo.fxui;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for the login screen.
 * Handles user authentication (currently just username validation).
 */
public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private Button loginButton;

    @FXML
    private Label errorLabel;

    private ApiService apiService;

    @FXML
    public void initialize() {
        this.apiService = new ApiService();

        // Enable login on Enter key
        usernameField.setOnAction(e -> handleLogin());
    }

    /**
     * Handles the login action when the user clicks the login button.
     * Validates the username and transitions to the main shop view.
     */
    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();

        if (username.isEmpty()) {
            showError("Vennligst skriv inn et brukernavn");
            return;
        }

        // Disable button during login
        loginButton.setDisable(true);
        errorLabel.setVisible(false);

        // Verify API connectivity by fetching animals
        new Thread(() -> {
            try {
                var animals = apiService.getAnimals();

                Platform.runLater(() -> {
                    if (animals.isEmpty()) {
                        showError("Kunne ikke koble til serveren. Er den i gang?");
                        loginButton.setDisable(false);
                    } else {
                        // Login successful, proceed to main view
                        openMainView(username);
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showError("Feil ved tilkobling til server: " + e.getMessage());
                    loginButton.setDisable(false);
                });
            }
        }).start();
    }

    /**
     * Opens the main shop view after successful login.
     *
     * @param username the logged-in username
     */
    private void openMainView(String username) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/zoo/fxui/ZooMainView.fxml"));
            Parent root = loader.load();

            Controller controller = loader.getController();
            controller.setUsername(username);
            controller.setApiService(apiService);

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("ZOO STORE - " + username);

        } catch (IOException e) {
            showError("Kunne ikke laste hovedvisning: " + e.getMessage());
            loginButton.setDisable(false);
            e.printStackTrace();
        }
    }

    /**
     * Displays an error message to the user.
     *
     * @param message the error message to display
     */
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}
