/**
 * @file FileHandlingController.java
 * @brief This file contains the FileHandlingController class, which is the controller for the file handling scene of the JavaFX application.
 */
package com.mycompany.javafxapplication1;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.FileChooser;
import java.text.DateFormat;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Alert;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javafx.scene.control.Alert.AlertType;
import java.io.BufferedReader;
import java.io.InputStreamReader;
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
/**
 * @brief The FileHandlingController class is the controller for the file handling scene of the JavaFX application.
 */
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

    /**
     * @brief Initializes the FileHandlingController.
     */
@FXML
public void initialize() throws InterruptedException {
    
        eraseFileAfter30Days();
    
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

 /**
     * @brief Loads the list of files into the fileListView.
     */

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
   /**
     * @brief Creates a new file.
     */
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


    /**
     * @brief Refreshes the list of files in the fileListView.
     */
@FXML
private void refreshFileList() {
    fileListView.getItems().clear();
    try {
        loadFileList();
    } catch (IOException | InterruptedException e) {
        e.printStackTrace();
    }
}


/**
 * @brief Uploads the selected file to the containers after splitting it into chunks
 */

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

/**
 * @brief Renames the selected file and its chunks
 */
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

/**
 * @brief copies the selected file to a location
 */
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


/**

    *Displays an error alert dialog box with the given title and message.
    *@param title the title of the error alert dialog box
    *@param message the message to be displayed in the error alert dialog box
    **/

private void showErrorAlert(String title, String message) {
    Alert alert = new Alert(AlertType.ERROR);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
}

/**

    *Downloads the selected file in chunks from multiple containers, merges them into the original file,

    *and moves the merged file to the "downloaded files" folder on the desktop.

    *If no file is selected, prints "No file selected" to the console.

    *This method also updates the fileNameToLocalPathMap with the path of the moved merged file.

    *Note: This method is intended to be called when the "Download" button is clicked.
    **/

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



/**

    *Downloads a file from a container to the local file system.

    *@param fileName the name of the file to download

    *@param containerIp the IP address of the container to download from

    *@return a File object representing the downloaded file
    **/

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


/**

    *Moves a chunk file to the "deleted_files" folder in a container.

    *@param chunkFileName the name of the chunk file to move

    *@param containerIp the IP address of the container to move the chunk from
    **/
private void moveChunkToDeletedFilesFolder(String chunkFileName, String containerIp) {
    try {
        ProcessBuilder pbMkdir = new ProcessBuilder("ssh", "root@" + containerIp, "mkdir -p /container/chunks /container/deleted_files");
        pbMkdir.redirectErrorStream(true);
        Process processMkdir = pbMkdir.start();
        processMkdir.waitFor();

        ProcessBuilder pb = new ProcessBuilder("ssh", "root@" + containerIp, "mv /container/chunks/" + chunkFileName + " /container/deleted_files/");
        pb.redirectErrorStream(true);
        Process process = pb.start();
        process.waitFor();
    } catch (IOException | InterruptedException e) {
        e.printStackTrace();
    }
}

/**

    *Deletes a chunk file from a container by moving it to the "deleted_files" folder.
    *@param chunkFileName the name of the chunk file to delete
    *@param containerIp the IP address of the container to delete the chunk from
    **/
private void deleteChunkFromContainer(String chunkFileName, String containerIp) {
    moveChunkToDeletedFilesFolder(chunkFileName, containerIp);
}


/**

    Deletes a selected file from all containers.
    */
@FXML
private void deleteFile() {
    String selectedFileName = fileListView.getSelectionModel().getSelectedItem();

    if (selectedFileName != null) {
        for (int i = 0; i < containerIps.size(); i++) {
            String containerIp = getContainerIpByIndex(i);
            String chunkFileName = selectedFileName + "_chunk" + (i + 1);
            System.out.println("Deleting chunk: " + chunkFileName + " from container: " + containerIp);
            deleteChunkFromContainer(chunkFileName, containerIp);
        }
    }
}

/**

    *Deletes files from the "deleted_files" folder that are older than 30 days in all containers.
    **/
private void eraseFileAfter30Days() {
    // Run the task every day
    ScheduledExecutorService executor = Executors.newScheduledThreadPool(1);
    executor.scheduleAtFixedRate(() -> {
        for (String containerIp : containerIps) {
            try {
                // Get the list of files in the "deleted_files" folder
                ProcessBuilder pbList = new ProcessBuilder("ssh", "root@" + containerIp, "ls -lt /container/deleted_files");
                pbList.redirectErrorStream(true);
                Process processList = pbList.start();

                BufferedReader reader = new BufferedReader(new InputStreamReader(processList.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    // Check if the line starts with the expected format
                    if (line.startsWith("-")) {
                        // Parse the output to get the file creation date
                        // Assuming the output format is: -rw-r--r-- 1 root root 4096 Jun 30 18:01 file_chunk1
                        String[] parts = line.split(" ");
                        if (parts.length > 8) {
                            String dateStr = parts[5] + " " + parts[6] + " " + parts[7];
                            DateFormat dateFormat = new SimpleDateFormat("MMM dd HH:mm");
                            Date fileDate = dateFormat.parse(dateStr);
                            Date currentDate = new Date();
                            long diff = currentDate.getTime() - fileDate.getTime();
//                            long daysDiff = TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
//                            if (daysDiff > 30) {
                            long minutesDiff = TimeUnit.MINUTES.convert(diff, TimeUnit.MILLISECONDS);
                            if (minutesDiff > 1) {
                                // If the file is older than 30 days, completely erase it
                                String fileName = parts[8];
                                ProcessBuilder pbErase = new ProcessBuilder("ssh", "root@" + containerIp, "rm -f /container/deleted_files/" + fileName);
                                pbErase.redirectErrorStream(true);
                                Process processErase = pbErase.start();
                                processErase.waitFor();
                                System.out.println("Erased file: " + fileName + " from container: " + containerIp);
                            }
                        }
                    }
                }

                processList.waitFor();
            } catch (IOException | InterruptedException | ParseException e) {
                e.printStackTrace();
            }
        }
    }, 0, 1, TimeUnit.MINUTES);
}

//0, 1, TimeUnit.DAYS);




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


