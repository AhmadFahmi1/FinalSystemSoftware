/**

    *The TerminalEmulatorController class represents a controller for a simple terminal emulator application.
    *This class handles the user's input commands and displays the output of the command executed inside a container.
    **/
package com.mycompany.javafxapplication1;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class TerminalEmulatorController {
    @FXML private ComboBox<String> containerComboBox;
    @FXML private TextArea commandTextArea;
    @FXML private TextArea outputTextArea;

    private Map<String, String> containerIdsToIpMap = new HashMap<>();
    
    /**
    * This method initializes the containerComboBox with container names and their IPs.
    */

    @FXML
    public void initialize() {
        // Initialize the containerComboBox with container names
        containerIdsToIpMap.put("comp20081-simple1-container", "172.18.0.4");
        containerIdsToIpMap.put("comp20081-simple-container", "172.18.0.5");
        containerIdsToIpMap.put("comp20081-simple3-container", "172.18.0.2");
        containerIdsToIpMap.put("comp20081-simple2-container", "172.18.0.3");

        containerComboBox.getItems().addAll(containerIdsToIpMap.keySet());
    }
    
    /**
    * This method executes the command entered by the user inside the selected container.
    * If the command is invalid, an error message is displayed.
    */

    @FXML
    private void executeCommand() {
        String selectedContainerId = containerComboBox.getValue();
        String selectedContainerIp = containerIdsToIpMap.get(selectedContainerId);
        String command = commandTextArea.getText();
        String[] commandParts = command.split(" ");

        String commandToExecute;

        switch (commandParts[0]) {
            case "mv":
            case "cp":
            case "ls":
            case "mkdir":
            case "ps":
            case "whoami":
            case "tree":
            case "nano":
                commandToExecute = command;
                break;
            default:
                outputTextArea.appendText("Invalid command\n");
                return;
        }

        try {
            // Execute the command inside the container using ProcessBuilder
            ProcessBuilder pb = new ProcessBuilder("ssh", "root@" + selectedContainerIp, commandToExecute);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            // Read the output of the command and display it in the outputTextArea
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                outputTextArea.appendText(line + "\n");
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    /**
     * This method clears the outputTextArea.
     */
    @FXML
    private void clearOutput() {
        outputTextArea.clear();
    }
}
