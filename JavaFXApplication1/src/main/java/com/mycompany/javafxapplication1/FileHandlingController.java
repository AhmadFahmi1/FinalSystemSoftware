package com.mycompany.javafxapplication1;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.FileChooser;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
    private Map<String, String> fileNameToLocalPathMap = new HashMap<>();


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
private void createNewFile() {
    TextInputDialog dialog = new TextInputDialog("new_file.txt");
    dialog.setTitle("Create New File");
    dialog.setHeaderText("Enter a name for the new file:");
    Optional<String> result = dialog.showAndWait();

    System.out.println("Dialog closed, checking result...");

    result.ifPresent(name -> {
        try {
            System.out.println("Creating new file: " + name);
            File newFile = new File(System.getProperty("java.io.tmpdir"), name);
            if (newFile.createNewFile()) {
                System.out.println("File created successfully");

                fileListView.getItems().add(newFile.getName());
                fileNameToLocalPathMap.put(newFile.getName(), newFile.getAbsolutePath());

                openFile(newFile);

                System.out.println("Splitting file into chunks...");
                List<File> fileChunks = splitFile(newFile);
                System.out.println("File split into " + fileChunks.size() + " chunks");

                for (int i = 0; i < fileChunks.size(); i++) {
                    File chunk = fileChunks.get(i);
                    String containerIp = getContainerIpByIndex(i);

                    System.out.println("Uploading chunk " + (i + 1) + " to container at IP " + containerIp);
                    uploadChunkToContainer(chunk, containerIp);
                    System.out.println("Chunk " + (i + 1) + " uploaded");
                }

                System.out.println("Checking for 'created files' folder...");
                File createdFilesFolder = new File("/home/ntu-user/Desktop/created_files");
                if (!createdFilesFolder.exists()) {
                    if (createdFilesFolder.mkdir()) {
                        System.out.println("Created 'created files' folder on the desktop");
                    } else {
                        System.err.println("Failed to create 'created files' folder on the desktop");
                    }
                }

                System.out.println("Copying file to 'created files' folder...");
                Path sourcePath = newFile.toPath();
                Path targetPath = createdFilesFolder.toPath().resolve(newFile.getName());
                Files.copy(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Copied file to: " + targetPath.toString());

            } else {
                showErrorAlert("Error", "Could not create the new file.");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    });
}



@FXML
private void refreshFileList() {
    fileListView.getItems().clear();
    try {
        loadFileList();
    } catch (IOException | InterruptedException e) {
        e.printStackTrace();
    }
}

@FXML
private void deleteFile() {
        String selectedFileName = fileListView.getSelectionModel().getSelectedItem();

        if (selectedFileName != null) {
            // Iterate through the containers to delete the file chunks
            for (int i = 0; i < containerIps.size(); i++) {
                String containerIp = getContainerIpByIndex(i);
                String chunkFileName = selectedFileName + "_chunk" + (i + 1);

                // Delete the chunk from the container
                deleteChunkFromContainer(chunkFileName, containerIp);
            }

            // Remove the file name from the ListView
            fileListView.getItems().remove(selectedFileName);
            fileNameToLocalPathMap.remove(selectedFileName);
        }
    }

private void deleteChunkFromContainer(String chunkFileName, String containerIp) {
        try {
            ProcessBuilder pb = new ProcessBuilder("ssh", "root@" + containerIp, "rm -f /container/chunks/" + chunkFileName);
            pb.redirectErrorStream(true);
            Process process = pb.start();
            process.waitFor();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

@FXML
private void uploadFile() {
    File file = fileChooser.showOpenDialog(uploadFileButton.getScene().getWindow());
    if (file != null) {
        // Store the file path in the map
        fileNameToLocalPathMap.put(file.getName(), file.getAbsolutePath());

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
private void renameFile() {
    String selectedFileName = fileListView.getSelectionModel().getSelectedItem();

    if (selectedFileName != null) {
        TextInputDialog dialog = new TextInputDialog(selectedFileName);
        dialog.setTitle("Rename File");
        dialog.setHeaderText("Enter a new name for the file:");
        Optional<String> result = dialog.showAndWait();

        result.ifPresent(newName -> {
            // Iterate through the containers to rename the file chunks
            for (int i = 0; i < containerIps.size(); i++) {
                String containerIp = getContainerIpByIndex(i);
                String oldChunkFileName = selectedFileName + "_chunk" + (i + 1);
                String newChunkFileName = newName + "_chunk" + (i + 1);

                // Rename the chunk on the container
                renameChunkInContainer(oldChunkFileName, newChunkFileName, containerIp);
            }

            // Update the ListView
            fileListView.getItems().remove(selectedFileName);
            fileListView.getItems().add(newName);
        });
    }
}

private void renameChunkInContainer(String oldChunkFileName, String newChunkFileName, String containerIp) {
    try {
        ProcessBuilder pb = new ProcessBuilder("ssh", "root@" + containerIp, "mv /container/chunks/" + oldChunkFileName + " /container/chunks/" + newChunkFileName);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        process.waitFor();
    } catch (IOException | InterruptedException e) {
        e.printStackTrace();
    }
}


@FXML
private void moveFile() {
    showErrorAlert("Error", "Move file functionality is not supported in this example.");
}

@FXML
private void copyFile() {
    String selectedFileName = fileListView.getSelectionModel().getSelectedItem();

    if (selectedFileName != null) {
        // Get the file path from the map
        String filePath = fileNameToLocalPathMap.get(selectedFileName);

        if (filePath != null) {
            File sourceFile = new File(filePath);
            File copiedFile = new File(sourceFile.getParent(), "copy_of_" + sourceFile.getName());

            try (FileInputStream fis = new FileInputStream(sourceFile);
                 FileOutputStream fos = new FileOutputStream(copiedFile)) {
                byte[] buffer = new byte[1024];
                int bytesRead;

                while ((bytesRead = fis.read(buffer)) != -1) {
                    fos.write(buffer, 0, bytesRead);
                }

                fileNameToLocalPathMap.put(copiedFile.getName(), copiedFile.getAbsolutePath());
                fileListView.getItems().add(copiedFile.getName());
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            showErrorAlert("Error", "File path not found for: " + selectedFileName);
        }
    }
}

private void showErrorAlert(String title, String message) {
    Alert alert = new Alert(AlertType.ERROR);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
}



@FXML
private void downloadFile() {
    System.out.println("Download button clicked");
    String selectedFileName = fileListView.getSelectionModel().getSelectedItem();
    System.out.println("Selected file: " + selectedFileName);

    if (selectedFileName != null) {
        List<File> fileChunks = new ArrayList<>();
        for (int i = 0; i < containerIps.size(); i++) {
            String containerIp = getContainerIpByIndex(i);
            String chunkFileName = selectedFileName + "_chunk" + (i + 1);

            System.out.println("Downloading chunk: " + chunkFileName + " from container: " + containerIp);

            // Download the chunk from the container
            File chunk = downloadChunkFromContainer(chunkFileName, containerIp);
            System.out.println("Downloaded chunk: " + chunk.getAbsolutePath());
            fileChunks.add(chunk);
        }

        try {
            System.out.println("Merging file chunks");
            // Merge the chunks to get the original file
            File mergedFile = mergeChunks(fileChunks);
            System.out.println("Merged file: " + mergedFile.getAbsolutePath());

            // Create the "downloaded files" folder on the desktop
//            String userHome = System.getProperty("user.home");
            File downloadFolder = new File("/home/ntu-user/Desktop/downloaded_files");
            if (!downloadFolder.exists()) {
                if (downloadFolder.mkdir()) {
                    System.out.println("Created 'downloaded files' folder on the desktop");
                } else {
                    System.err.println("Failed to create 'downloaded files' folder on the desktop");
                }
            }

            // Move the merged file to the "downloaded files" folder
            Path sourcePath = mergedFile.toPath();
            Path targetPath = downloadFolder.toPath().resolve(mergedFile.getName());
            Files.move(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Moved merged file to: " + targetPath.toString());

            // Add the moved file path to the fileNameToLocalPathMap
            fileNameToLocalPathMap.put(mergedFile.getName(), targetPath.toString());
        } catch (IOException e) {
            System.err.println("Error merging, moving or creating the folder: " + e.getMessage());
            e.printStackTrace();
        }
    } else {
        System.out.println("No file selected");
    }
}





private File downloadFileFromContainer(String fileName, String containerIp) {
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
    System.out.println("Opening file: " + file.getName());

    if (!Desktop.isDesktopSupported()) {
        System.err.println("Desktop is not supported, cannot open the file.");
        return;
    }

    Desktop desktop = Desktop.getDesktop();
    if (file.exists()) {
        new Thread(() -> {
            try {
                desktop.open(file);
            } catch (IOException e) {
                System.err.println("Error opening file: " + e.getMessage());
            }
        }).start();
        System.out.println("File opened successfully");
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

