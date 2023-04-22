package com.mycompany.javafxapplication1;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.SftpException;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.FileChooser;
import java.io.BufferedReader;
import javafx.concurrent.Task;
import javafx.application.Platform;
import java.io.InputStreamReader;
import javafx.concurrent.Service;
import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FileHandlingController {
    @FXML
    private ListView<String> fileListView;
    @FXML
    private Button uploadFileButton;
    @FXML
    private Button downloadFileButton;

    private Map<String, String> containerNamesToIpMap = new HashMap<>();
    private List<String> containerIps = new ArrayList<>();
    private FileChooser fileChooser = new FileChooser();

    @FXML
    public void initialize() throws InterruptedException {
        containerNamesToIpMap.put("comp20081-simple3-container", "172.18.0.2");
        containerNamesToIpMap.put("comp20081-simple1-container", "172.18.0.4");
        containerNamesToIpMap.put("comp20081-simple-container", "172.18.0.5");
        containerNamesToIpMap.put("comp20081-simple2-container", "172.18.0.3");

        containerIps.addAll(containerNamesToIpMap.values()); 
    
    try {
        loadFileList();
    } catch (IOException e) {
        e.printStackTrace();
    }
}

private void loadFileList() throws IOException, InterruptedException {
    // Use the first container as a reference to get the list of files
    String containerIp = getContainerIpByIndex(0);

    ProcessBuilder pb = new ProcessBuilder("ssh", "root@" + containerIp, "ls /container/chunks");
    pb.redirectErrorStream(true);
    Process process = pb.start();

    BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
    String line;
    while ((line = reader.readLine()) != null) {
        // Remove the '_chunk1' part from the file name and add it to the ListView
        fileListView.getItems().add(line.replaceAll("_chunk1", ""));
    }

    process.waitFor();
}

    @FXML
    private void uploadFile() {
        File file = fileChooser.showOpenDialog(uploadFileButton.getScene().getWindow());
        if (file != null) {
            // Split the file into 4 chunks and upload them to the respective containers
            try {
                List<File> fileChunks = splitFile(file);

                for (int i = 0; i < fileChunks.size(); i++) {
                    File chunk = fileChunks.get(i);
                    String containerIp = getContainerIpByIndex(i);
                    // Upload the chunk to the container using SCP, SFTP, or another method
                    uploadChunkToContainer(chunk, containerIp);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

@FXML
private void downloadFile() throws IOException {
    String selectedFileName = fileListView.getSelectionModel().getSelectedItem();

    if (selectedFileName != null) {
        Service<Void> downloadService = new Service<Void>() {
            @Override
            protected Task<Void> createTask() {
                return new Task<Void>() {
                    @Override
                    protected Void call() throws Exception {
                        List<File> downloadedChunks = new ArrayList<>();

                        // Download all chunks from the respective containers
                        for (int i = 0; i < containerIps.size(); i++) {
                            String containerIp = getContainerIpByIndex(i);
                            File chunk = downloadChunkFromContainer(selectedFileName + "_chunk" + (i + 1), containerIp);
                            downloadedChunks.add(chunk);
                        }

                        // Merge the chunks into a single file
                        File mergedFile = mergeChunks(downloadedChunks);

                        // Open the merged file
                        Platform.runLater(() -> openFile(mergedFile));

                        return null;
                    }
                };
            }
        };

        downloadService.start();
    }
}





    private List<File> splitFile(File file) throws IOException {
        List<File> fileChunks = new ArrayList<>();
        int chunkSize = (int) file.length() / 4;
        byte[] buffer = new byte[chunkSize];

        try (FileInputStream fis = new FileInputStream(file)) {
            for (int i = 0; i < 4; i++) {
                File chunk = new File(System.getProperty("java.io.tmpdir"), file.getName() + "_chunk" + (i + 1));
                try (FileOutputStream fos = new FileOutputStream(chunk)) {
                    int bytesRead = fis.read(buffer);
                    if (bytesRead != -1) {
                        fos.write(buffer, 0, bytesRead);
                    }
                }
                fileChunks.add(chunk);
            }
        }

        return fileChunks;
    }


    private String getContainerIpByIndex(int index) {
        return new ArrayList<>(containerNamesToIpMap.values()).get(index);
    }




private File mergeChunks(List<File> fileChunks) throws IOException {
    File mergedFile = new File(System.getProperty("java.io.tmpdir"), "merged_" + fileChunks.get(0).getName());

    try (FileOutputStream fos = new FileOutputStream(mergedFile)) {
        for (File chunk : fileChunks) {
            try (FileInputStream fis = new FileInputStream(chunk)) {
                byte[] buffer = new byte[1024];
                int bytesRead;

                while ((bytesRead = fis.read(buffer)) != -1) {
                    fos.write(buffer, 0, bytesRead);
                }
            }
        }
    }

    return mergedFile;
}


private void openFile(File file) {
    if (!Desktop.isDesktopSupported()) {
        System.err.println("Desktop is not supported, cannot open the file.");
        return;
    }

    Desktop desktop = Desktop.getDesktop();
    if (file.exists()) {
        try {
            desktop.open(file);
        } catch (IOException e) {
            System.err.println("Error opening file: " + e.getMessage());
        }
    } else {
        System.err.println("File does not exist.");
    }
}

private void uploadChunkToContainer(File chunk, String containerIp) {
    try {
        System.out.println("Uploading chunk: " + chunk.getName() + " to container: " + containerIp);

        // Log in to the container
        ProcessBuilder pbLogin = new ProcessBuilder("ssh", "root@" + containerIp, "echo Logged in");
        pbLogin.redirectErrorStream(false);
        Process processLogin = pbLogin.start();

        BufferedReader loginReader = new BufferedReader(new InputStreamReader(processLogin.getInputStream()));
        String loginLine;
        while ((loginLine = loginReader.readLine()) != null) {
            System.out.println("Login: " + loginLine);
        }

        processLogin.waitFor();
        int loginExitValue = processLogin.exitValue();
        System.out.println("Login exit value: " + loginExitValue);

        // Create the directory to store the chunks (if it doesn't already exist)
        ProcessBuilder pbCreateDir = new ProcessBuilder("ssh", "root@" + containerIp, "mkdir -p /container/chunks");
        pbCreateDir.redirectErrorStream(false);
        Process processCreateDir = pbCreateDir.start();

        BufferedReader createDirReader = new BufferedReader(new InputStreamReader(processCreateDir.getInputStream()));
        String createDirLine;
        while ((createDirLine = createDirReader.readLine()) != null) {
            System.out.println("Create Dir: " + createDirLine);
        }

        processCreateDir.waitFor();
        int createDirExitValue = processCreateDir.exitValue();
        System.out.println("Create Dir exit value: " + createDirExitValue);

        // Upload the chunk to the container
        ProcessBuilder pbUpload = new ProcessBuilder("rsync", chunk.getAbsolutePath(), "root@" + containerIp + ":/container/chunks/" + chunk.getName());
        pbUpload.redirectErrorStream(true);
        Process processUpload = pbUpload.start();

        BufferedReader errorReader = new BufferedReader(new InputStreamReader(processUpload.getErrorStream()));
        String errorLine;
        while ((errorLine = errorReader.readLine()) != null) {
            System.out.println("Error: " + errorLine);
        }

        processUpload.waitFor();
        int uploadExitValue = processUpload.exitValue();
        System.out.println("Upload exit value: " + uploadExitValue);

    } catch (IOException | InterruptedException e) {
        e.printStackTrace();
    }
}




private File downloadChunkFromContainer(String fileName, String containerIp) {
        File localFile = new File(System.getProperty("java.io.tmpdir"), fileName);
        try {
            ProcessBuilder pb = new ProcessBuilder("scp", "root@" + containerIp + ":/container/chunks/" + fileName, localFile.getAbsolutePath());
            pb.redirectErrorStream(true);
            Process process = pb.start();
            process.waitFor();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }

        return localFile;
    }
}
