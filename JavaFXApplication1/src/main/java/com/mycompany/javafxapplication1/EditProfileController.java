package com.mycompany.javafxapplication1;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.security.spec.InvalidKeySpecException;
import java.util.Optional;
import javafx.scene.control.ButtonType;


public class EditProfileController {
    private String database = "jdbc:sqlite:comp20081.db";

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
    void handleSaveButton(ActionEvent event) throws InvalidKeySpecException, ClassNotFoundException {
        DB myObj = new DB();
        String newPassword = newPasswordField.getText();
        String retypePassword = confirmNewPasswordField.getText();
        String newUsername = usernameField.getText();


        int userId = UserID.getInstance().getLoggedInID();

        // update the user's password and/or username in the database
        String newPasswordHash = myObj.generateSecurePassword(newPassword);
        try {
            Class.forName("org.sqlite.JDBC");
            Connection connection = DriverManager.getConnection(database);
            Statement statement = connection.createStatement();
            String query = "UPDATE " + myObj.getTableName() + " SET ";
            if (!newPassword.isEmpty()) {
                query += "password='" + newPasswordHash + "'";
            }
            if (!newUsername.isEmpty()) {
                if (!newPassword.isEmpty()) {
                    query += ", ";
                }
                query += "name='" + newUsername + "'";
            }
            query += " WHERE id=" + userId;
            statement.executeUpdate(query);
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Information Dialog");
            alert.setHeaderText("Profile Updated");
            alert.setContentText("Your profile has been successfully updated.");
            alert.showAndWait();
            connection.close();
        } catch (SQLException ex) {
            if (ex.getMessage().contains("UNIQUE constraint failed")) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error Dialog");
                alert.setHeaderText("Username Already Exists");
                alert.setContentText("Please choose a different username.");
                alert.showAndWait();
            } else {
                Logger.getLogger(DB.class.getName()).log(Level.SEVERE, null, ex);
            }
        }

        try {
            // get the current stage
            Stage stage = (Stage) backButton.getScene().getWindow();
            // load the FXML file for the login page
            FXMLLoader loader = new FXMLLoader(getClass().getResource("editprofile.fxml"));
            Parent root = loader.load();
            // create a new scene with the loaded FXML file
            Scene scene = new Scene(root);
            // set the new scene to the current stage
            stage.setScene(scene);
            // show the stage
            stage.show();
        } catch (IOException ex) {
            // handle the exception
        }
    }

    @FXML
    void handleDeleteButton(ActionEvent event) {
        DB myObj = new DB();
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation Dialog");
        alert.setHeaderText("Delete Account");
        alert.setContentText("Are you sure you want to delete your account?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.get() == ButtonType.OK){
            int userId = UserID.getInstance().getLoggedInID();
            try {
                Class.forName("org.sqlite.JDBC");
                Connection connection = DriverManager.getConnection(database);
                Statement statement = connection.createStatement();
                String query = "DELETE FROM " + myObj.getTableName() + " WHERE id=" + userId;
                statement.executeUpdate(query);
                connection.close();
            } catch (SQLException ex) {
                Logger.getLogger(DB.class.getName()).log(Level.SEVERE, null, ex);
            } catch (ClassNotFoundException ex) {
                Logger.getLogger(EditProfileController.class.getName()).log(Level.SEVERE, null, ex);
            }

            UserID.getInstance().logOut();

            try {
                // get the current stage
                Stage stage = (Stage) backButton.getScene().getWindow();
                // load the FXML file for the login page
                FXMLLoader loader = new FXMLLoader(getClass().getResource("primary.fxml"));
                Parent root = loader.load();
                // create a new scene with the loaded FXML file
                Scene scene = new Scene(root);
                // set the new scene to the current stage
                stage.setScene(scene);
                // show the stage
                stage.show();
            } catch (IOException ex) {
                // handle the exception
            }
        }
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
