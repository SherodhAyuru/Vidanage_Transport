package lk.ijse.vidanage_transport.controller;

import java.net.URL;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.ijse.vidanage_transport.model.User;
import lk.ijse.vidanage_transport.model.tables.UserTbl;
import lk.ijse.vidanage_transport.service.AuthService;
import lk.ijse.vidanage_transport.util.AlertUtil;

public class UserManagementController implements Initializable {

    @FXML private Label lblTotalUsers;
    @FXML private Label lblDate;
    @FXML private ComboBox<String> cmbSearchType;
    @FXML private TextField txtSearch;

    @FXML private TextField txtUserId;
    @FXML private TextField txtFullName;
    @FXML private TextField txtUsername;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> cmbRole;
    @FXML private ComboBox<String> cmbStatus;

    @FXML private TableView<UserTbl> tblUsers;
    @FXML private TableColumn<UserTbl, Integer> colId;
    @FXML private TableColumn<UserTbl, String> colFullName;
    @FXML private TableColumn<UserTbl, String> colUsername;
    @FXML private TableColumn<UserTbl, String> colEmail;
    @FXML private TableColumn<UserTbl, String> colRole;
    @FXML private TableColumn<UserTbl, String> colStatus;

    private final AuthService authService = new AuthService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        cmbSearchType.setItems(FXCollections.observableArrayList("By Username", "By Full Name", "By User ID"));
        cmbSearchType.getSelectionModel().selectFirst();

        cmbRole.setItems(FXCollections.observableArrayList("OWNER", "EMPLOYEE"));
        cmbRole.getSelectionModel().select("EMPLOYEE");

        cmbStatus.setItems(FXCollections.observableArrayList("ACTIVE", "INACTIVE"));
        cmbStatus.getSelectionModel().selectFirst();

        tblUsers.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                populateForm(newV.getId());
            }
        });

        loadUsers();
    }

    private void loadUsers() {
        try {
            List<UserTbl> list = authService.getUsers(cmbSearchType.getValue(), txtSearch.getText());
            tblUsers.setItems(FXCollections.observableArrayList(list));
            lblTotalUsers.setText(String.valueOf(list.size()));
        } catch (Exception e) {
            AlertUtil.warn("Error", e.getMessage());
        }
    }

    private void populateForm(int userId) {
        try {
            User u = authService.getUserById(userId);
            if (u == null) return;
            txtUserId.setText(String.valueOf(u.getUserId()));
            txtFullName.setText(u.getFullName());
            txtUsername.setText(u.getUsername());
            txtEmail.setText(u.getEmail() == null ? "" : u.getEmail());
            txtPassword.clear();
            cmbRole.setValue(u.getRole());
            cmbStatus.setValue(u.getStatus());
        } catch (SQLException e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    void clickAddUser(ActionEvent event) {
        try {
            authService.addUser(
                    txtFullName.getText(), txtUsername.getText(), txtEmail.getText(),
                    txtPassword.getText(), cmbRole.getValue(), cmbStatus.getValue()
            );
            AlertUtil.info("Success", "User added with hashed password!");
            clickClearBtn(null);
            loadUsers();
        } catch (SQLIntegrityConstraintViolationException e) {
            AlertUtil.warn("Duplicate", "This username already exists.");
        } catch (Exception e) {
            AlertUtil.warn("Validation / Error", e.getMessage());
        }
    }

    @FXML
    void clickUpdateUser(ActionEvent event) {
        if (txtUserId.getText().trim().isEmpty()) {
            AlertUtil.warn("Selection Required", "Select a user from the table first.");
            return;
        }
        try {
            authService.updateUser(
                    Integer.parseInt(txtUserId.getText().trim()),
                    txtFullName.getText(), txtUsername.getText(), txtEmail.getText(),
                    txtPassword.getText(), cmbRole.getValue(), cmbStatus.getValue()
            );
            AlertUtil.info("Success", "User updated successfully!");
            clickClearBtn(null);
            loadUsers();
        } catch (SQLIntegrityConstraintViolationException e) {
            AlertUtil.warn("Duplicate", "This username already exists.");
        } catch (Exception e) {
            AlertUtil.warn("Validation / Error", e.getMessage());
        }
    }

    @FXML
    void clickDeactivateUser(ActionEvent event) {
        if (txtUserId.getText().trim().isEmpty()) {
            AlertUtil.warn("Selection Required", "Select a user from the table first.");
            return;
        }
        if (AlertUtil.confirm("Confirm Deactivate", "Mark this user account as INACTIVE?")) {
            try {
                authService.deactivateUser(Integer.parseInt(txtUserId.getText().trim()));
                AlertUtil.info("Deactivated", "User account marked as INACTIVE.");
                clickClearBtn(null);
                loadUsers();
            } catch (Exception e) {
                AlertUtil.warn("Error", e.getMessage());
            }
        }
    }

    @FXML
    void clickSearchUser(ActionEvent event) {
        loadUsers();
    }

    @FXML
    void clickClearBtn(ActionEvent event) {
        txtUserId.clear();
        txtFullName.clear();
        txtUsername.clear();
        txtEmail.clear();
        txtPassword.clear();
        cmbRole.getSelectionModel().select("EMPLOYEE");
        cmbStatus.getSelectionModel().selectFirst();
        tblUsers.getSelectionModel().clearSelection();
    }
}
