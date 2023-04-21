package com.mycompany.javafxapplication1;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class EditProfileController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField newPasswordField;

    @FXML
    private PasswordField confirmNewPasswordField;

    @FXML
    private Button saveButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Button backButton;

    private DB db;
    private String currentUsername;

    public void initialize() {
        db = new DB();
    }

    public void setCurrentUsername(String currentUsername) {
        this.currentUsername = currentUsername;
        usernameField.setText(currentUsername);
    }

    @FXML
    void handleSaveButton(ActionEvent event) {
        // Add code to handle updating the user's username and password
        // Use the DB class to update the username and password in the database
        // Check if the new password and confirm new password fields match before updating the password
        // Use the encryption functions from the DB class to store the new password
    }

    @FXML
    void handleDeleteButton(ActionEvent event) {
        // Add code to handle deleting the user's account
        // Use the DB class to delete the user from the database
    }

        @FXML
    void handleBackButton(ActionEvent event) throws IOException {
        Stage stage = (Stage) backButton.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("secondary.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
}
