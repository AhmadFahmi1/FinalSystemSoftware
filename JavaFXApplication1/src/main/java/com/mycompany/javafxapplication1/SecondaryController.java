/**

   * The SecondaryController class is responsible for handling user interactions and controlling
    *the behavior of the secondary stage of the application.
    **/
package com.mycompany.javafxapplication1;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class SecondaryController {
    /**
     * The logoutBtn Button object represents the button used to logout of the application.
     */
    
    @FXML
    public Button logoutBtn;
    
    /**
    * The terminalBtn Button object represents the button used to open the terminal emulator.
    */
    
    @FXML
    public Button terminalBtn;
    
    /**
    * The logout method is called when the logoutBtn button is clicked. It opens the primary stage
    * of the application and closes the secondary stage.
    * @param event An ActionEvent object that is triggered when the logoutBtn button is clicked.
    */
    
    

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
    /**
    * The openTerminal method is called when the terminalBtn button is clicked. It opens a new stage
    * that contains the terminal emulator UI.
    * @throws IOException if the TerminalEmulator FXML  file cannot be loaded.
    */
    @FXML
    public void openTerminal() throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("TerminalEmulator.fxml"));
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.show();
    }
    

    
    @FXML
    public void openEditProfile() throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("EditProfile.fxml"));
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.show();
    }
    
    /**
    * This method is called when the fileHandlingBtn button is clicked. It opens a new stage
    * that contains the file handling UI.
    * @throws IOException if the file handling FXML file cannot be loaded.
    */
    
    @FXML
    
    public void openfilehand()throws IOException{
        Parent root = FXMLLoader.load(getClass().getResource("file_handling_ui.fxml"));
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.show();
        
    }
}
