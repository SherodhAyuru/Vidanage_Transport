package lk.ijse.vidanage_transport.controller;

import java.io.File;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import lk.ijse.vidanage_transport.model.tables.BackupLogTbl;
import lk.ijse.vidanage_transport.service.BackupService;
import lk.ijse.vidanage_transport.util.AlertUtil;

public class BackupRestoreController implements Initializable {

    @FXML private Label lblDate;
    @FXML private TextField txtBackupPath;
    @FXML private TextField txtRestorePath;

    @FXML private TableView<BackupLogTbl> tblLog;
    @FXML private TableColumn<BackupLogTbl, Integer> colId;
    @FXML private TableColumn<BackupLogTbl, String> colFile;
    @FXML private TableColumn<BackupLogTbl, String> colDate;
    @FXML private TableColumn<BackupLogTbl, String> colTime;
    @FXML private TableColumn<BackupLogTbl, String> colDoneBy;
    @FXML private TableColumn<BackupLogTbl, String> colStatus;

    private final BackupService backupService = new BackupService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));

        colId.setCellValueFactory(new PropertyValueFactory<>("logId"));
        colFile.setCellValueFactory(new PropertyValueFactory<>("fileName"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("logDate"));
        colTime.setCellValueFactory(new PropertyValueFactory<>("logTime"));
        colDoneBy.setCellValueFactory(new PropertyValueFactory<>("doneBy"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        loadLogs();
    }

    private void loadLogs() {
        try {
            tblLog.setItems(FXCollections.observableArrayList(backupService.getBackupLogs()));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void clickBrowseBackup(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Backup File");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("SQL Files", "*.sql"));
        chooser.setInitialFileName("vidanage_transport_" + LocalDate.now() + ".sql");
        File file = chooser.showSaveDialog(txtBackupPath.getScene().getWindow());
        if (file != null) {
            txtBackupPath.setText(file.getAbsolutePath());
        }
    }

    @FXML
    void clickBackupNow(ActionEvent event) {
        String path = txtBackupPath.getText().trim();
        if (path.isEmpty()) {
            AlertUtil.warn("Warning", "Please select a backup destination first.");
            return;
        }
        File backupFile = new File(path);
        new Thread(() -> {
            try {
                boolean ok = backupService.executeBackup(backupFile);
                Platform.runLater(() -> {
                    loadLogs();
                    if (ok) {
                        txtBackupPath.clear();
                        AlertUtil.info("Success", "Database backup completed:\n" + backupFile.getAbsolutePath());
                    } else {
                        AlertUtil.error("Failed", "Backup failed. Verify MySQL credentials and mysqldump availability.");
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    backupService.logOperation(backupFile.getName(), "Backup Failed");
                    loadLogs();
                    AlertUtil.error("Error", e.getMessage());
                });
            }
        }).start();
    }

    @FXML
    void clickBrowseRestore(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Backup File");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("SQL Files", "*.sql"));
        File file = chooser.showOpenDialog(txtRestorePath.getScene().getWindow());
        if (file != null) {
            txtRestorePath.setText(file.getAbsolutePath());
        }
    }

    @FXML
    void clickRestoreNow(ActionEvent event) {
        String path = txtRestorePath.getText().trim();
        if (path.isEmpty()) {
            AlertUtil.warn("Warning", "Please select an SQL file to restore.");
            return;
        }
        File sqlFile = new File(path);
        if (!sqlFile.exists()) {
            AlertUtil.error("Error", "Selected file does not exist.");
            return;
        }
        if (!AlertUtil.confirm("Confirm Restore", "Are you sure? Current data in vidanage_transport will be replaced.")) {
            return;
        }

        new Thread(() -> {
            try {
                boolean ok = backupService.executeRestore(sqlFile);
                Platform.runLater(() -> {
                    loadLogs();
                    if (ok) {
                        txtRestorePath.clear();
                        AlertUtil.info("Success", "Database restored successfully!");
                    } else {
                        AlertUtil.error("Failed", "Restore failed. Verify MySQL credentials and SQL file.");
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    backupService.logOperation(sqlFile.getName(), "Restore Failed");
                    loadLogs();
                    AlertUtil.error("Error", e.getMessage());
                });
            }
        }).start();
    }
}
