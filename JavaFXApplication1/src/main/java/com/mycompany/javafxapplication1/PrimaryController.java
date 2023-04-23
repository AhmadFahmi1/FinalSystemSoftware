/**
 * @file PrimaryController.java
 *
 * This file contains the PrimaryController class, which is the controller for the primary scene of the JavaFX application.
 */

package com.mycompany.javafxapplication1;

import java.io.IOException;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;

/**
 * The PrimaryController class is the controller for the primary scene of the JavaFX application.
 */
public class PrimaryController {

    @FXML
    private Button registerBtn; /**< The register button. */

    @FXML
    private TextField userTextField; /**< The user text field. */

    @FXML
    private PasswordField passPasswordField; /**< The password field. */
    


    /**
     * This method handles the click event of the register button.
     *
     * @param event The event object.
     */
    @FXML
    private void registerBtnHandler(ActionEvent event) {
        Stage secondaryStage = new Stage();
        Stage primaryStage = (Stage) registerBtn.getScene().getWindow();
        DB myObj = new DB();
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("register.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 640, 480);
            secondaryStage.setScene(scene);
            secondaryStage.setTitle("Register a new User");
            secondaryStage.show();
            primaryStage.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * This method displays a confirmation dialog with the specified header and content messages.
     *
     * @param headerMsg The header message.
     * @param contentMsg The content message.
     */
    private void dialogue(String headerMsg, String contentMsg) {
        Stage secondaryStage = new Stage();
        Group root = new Group();
        Scene scene = new Scene(root, 300, 300, Color.DARKGRAY);

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Confirmation Dialog");
        alert.setHeaderText(headerMsg);
        alert.setContentText(contentMsg);

        Optional<ButtonType> result = alert.showAndWait();
    }

    /**
     * This method switches to the secondary scene when the login button is clicked.
     */
    @FXML
    private void switchToSecondary() {
    try {
        DB myObj = new DB();
        String[] credentials = {userTextField.getText(), passPasswordField.getText()};
        if(myObj.validateUser(userTextField.getText(), passPasswordField.getText())) {
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("secondary.fxml"));
            Parent root = loader.load();
            Stage secondaryStage = new Stage();
            secondaryStage.setScene(new Scene(root));
            secondaryStage.show();

            // close the primary stage
            Stage primaryStage = (Stage) registerBtn.getScene().getWindow();
            primaryStage.close();
        }
        else{
            dialogue("Invalid User Name / Password","Please try again!");
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}

}
