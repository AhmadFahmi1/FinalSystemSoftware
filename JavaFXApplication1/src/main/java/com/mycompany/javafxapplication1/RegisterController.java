/**
    * The RegisterController class controls the registration of a new user in the system.
    **/
package com.mycompany.javafxapplication1;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class RegisterController {

    @FXML
    private Button registerBtn;

    @FXML
    private Button backLoginBtn;

    @FXML
    private PasswordField passPasswordField;

    @FXML
    private PasswordField rePassPasswordField;

    @FXML
    private TextField userTextField;

    @FXML
    private Text fileText;

    @FXML
    private Button selectBtn;
    
    /**
 * Checks whether the given password meets the minimum requirements for password strength.
 * @param password The password to check.
 * @return true if the password meets the requirements; false otherwise.
 */

    private boolean isPasswordValid(String password) {
        if (password.length() < 8) {
            return false;
        }

        Pattern upperCasePattern = Pattern.compile("[A-Z]");
        Pattern lowerCasePattern = Pattern.compile("[a-z]");
        Pattern symbolPattern = Pattern.compile("[^a-zA-Z0-9]");

        Matcher hasUpperCase = upperCasePattern.matcher(password);
        Matcher hasLowerCase = lowerCasePattern.matcher(password);
        Matcher hasSymbol = symbolPattern.matcher(password);

        return hasUpperCase.find() && hasLowerCase.find() && hasSymbol.find();
    }
    /**
 * Displays an alert dialog with the specified title, header, and content.
 * @param type The type of alert dialog to display.
 * @param title The title of the alert dialog.
 * @param header The header text of the alert dialog.
 * @param content The content text of the alert dialog.
 */

    private void displayAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
/**
 * Handles the register button click event.
 * @param event The event object that triggered this method.
 */
    @FXML
    private void registerBtnHandler(ActionEvent event) {
        Stage secondaryStage = new Stage();
        Stage primaryStage = (Stage) registerBtn.getScene().getWindow();
        try {
            FXMLLoader loader = new FXMLLoader();
            DB myObj = new DB();

            if (!isPasswordValid(passPasswordField.getText())) {
                displayAlert(Alert.AlertType.WARNING, "Invalid Password", "Password requirements not met",
                        "The password must be at least 8 characters long, contain at least 1 uppercase letter, 1 lowercase letter, and 1 symbol.");
                return;
            }

            if (passPasswordField.getText().equals(rePassPasswordField.getText())) {
                myObj.addDataToDB(userTextField.getText(), passPasswordField.getText());
                displayAlert(Alert.AlertType.INFORMATION, "Registration Successful", "Adding information to the database",
                        "User registration was successful!");
                String[] credentials = {userTextField.getText(), passPasswordField.getText()};
                loader.setLocation(getClass().getResource("primary.fxml"));
                Parent root = loader.load();
                Scene scene = new Scene(root);
                secondaryStage.setScene(scene);
                SecondaryController controller = loader.getController();
                secondaryStage.setTitle("Main Menu");

            } else {
                displayAlert(Alert.AlertType.WARNING, "Passwords Mismatch", "Passwords do not match",
                        "Please make sure both password fields have the same value.");
                loader.setLocation(getClass().getResource("register.fxml"));
                Parent root = loader.load();
                Scene scene = new Scene(root, 640, 480);
                secondaryStage.setScene(scene);
                secondaryStage.setTitle("Register a new User");
            }
            secondaryStage.show();
            primaryStage.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
 * Handles the back button click event.
 * @param event The event object that triggered this method.
 */

    @FXML
    private void backLoginBtnHandler(ActionEvent event) {
        Stage secondaryStage = new Stage();
        Stage primaryStage = (Stage) backLoginBtn.getScene().getWindow();
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("primary.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            secondaryStage.setScene(scene);
            secondaryStage.setTitle("Login");
            secondaryStage.show();
            primaryStage.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
