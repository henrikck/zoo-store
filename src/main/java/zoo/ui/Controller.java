package zoo.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.text.Text;
import zoo.core.Cart;
import zoo.core.FileHandling;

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
