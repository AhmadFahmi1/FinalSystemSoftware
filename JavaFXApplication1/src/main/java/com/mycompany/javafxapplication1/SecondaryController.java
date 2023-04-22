package com.mycompany.javafxapplication1;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
//import javafx.scene.contol.button;
import javafx.stage.Stage;

public class SecondaryController {
    
    @FXML
    public Button logoutBtn;
    
    @FXML
    public Button terminalBtn;

    @FXML
    private void logout(ActionEvent event) {
        Stage secondaryStage = new Stage();
        Stage primaryStage = (Stage) logoutBtn.getScene().getWindow();
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("primary.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 640, 480);
            secondaryStage.setScene(scene);
            secondaryStage.setTitle("Login");
            secondaryStage.show();
            primaryStage.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    public void openTerminal() throws IOException {
        // Load the TerminalEmulator.fxml file
        Parent root = FXMLLoader.load(getClass().getResource("TerminalEmulator.fxml"));
        Scene scene = new Scene(root);

        // Create a new stage and set the scene
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.show();
    }
    
    
    
    @FXML
    public void openEditProfile() throws IOException {
        // Load the TerminalEmulator.fxml file
        Parent root = FXMLLoader.load(getClass().getResource("EditProfile.fxml"));
        Scene scene = new Scene(root);

        // Create a new stage and set the scene
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.show();
    }
    
    @FXML
    
    public void openfilehand()throws IOException{
         // Load the TerminalEmulator.fxml file
        Parent root = FXMLLoader.load(getClass().getResource("file_handling_ui.fxml"));
        Scene scene = new Scene(root);

        // Create a new stage and set the scene
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.show();
        
    }
}
