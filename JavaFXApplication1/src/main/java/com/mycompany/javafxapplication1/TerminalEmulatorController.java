package com.mycompany.javafxapplication1;

import com.jcraft.jsch.Channel;
import com.jcraft.jsch.ChannelExec;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class TerminalEmulatorController {
    @FXML
    private ComboBox<String> containerComboBox;
    @FXML
    private TextArea commandTextArea;
    @FXML
    private TextArea outputTextArea;

    private Map<String, String> containerIdsToIpMap = new HashMap<>();

    @FXML
    public void initialize() {
        containerIdsToIpMap.put("comp20081-simple1-container", "172.18.0.4");
        containerIdsToIpMap.put("comp20081-simple-container", "172.18.0.5");
        containerIdsToIpMap.put("comp20081-simple3-container", "172.18.0.2");
        containerIdsToIpMap.put("comp20081-simple2-container", "172.18.0.3");

        containerComboBox.getItems().addAll(containerIdsToIpMap.keySet());
    }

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
                commandToExecute = command;
                executeNonInteractiveCommand(selectedContainerIp, commandToExecute);
                break;
            case "nano":
                commandToExecute = command;
                executeInteractiveCommand(selectedContainerIp, commandToExecute);
                break;
            default:
                outputTextArea.appendText("Invalid command\n");
                return;
        }
    }

    private void executeNonInteractiveCommand(String host, String command) {
        try {
            ProcessBuilder pb = new ProcessBuilder("ssh", "root@" + host, command);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                outputTextArea.appendText(line + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void executeInteractiveCommand(String host, String command) {
    try {
        JSch jsch = new JSch();
        Session session = jsch.getSession("root", host, 22);
        session.setConfig("StrictHostKeyChecking", "no");
        session.connect();

        Channel channel = session.openChannel("exec");
        ((ChannelExec) channel).setCommand(command);
        channel.setInputStream(null);
        ((ChannelExec) channel).setErrStream(System.err);

        InputStream in = channel.getInputStream();
        channel.connect();

        // Read the output of the command and display it in the outputTextArea
        BufferedReader reader = new BufferedReader(new InputStreamReader(in));
        String line;
        while ((line = reader.readLine()) != null) {
            outputTextArea.appendText(line + "\n");
        }

        channel.disconnect();
        session.disconnect();
    } catch (Exception e) {
        e.printStackTrace();
    }
    }
    @FXML
    private void clearOutput() {
        outputTextArea.clear();
    }
}
    
