package lk.ijse.vidanage_transport.controller;

import java.math.BigDecimal;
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
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.ijse.vidanage_transport.model.Driver;
import lk.ijse.vidanage_transport.model.tables.DriverTbl;
import lk.ijse.vidanage_transport.service.DriverService;
import lk.ijse.vidanage_transport.util.AlertUtil;
import lk.ijse.vidanage_transport.util.SessionContext;
import lk.ijse.vidanage_transport.util.ValidationUtil;

public class DriverController implements Initializable {

    @FXML private Label lblTotalDrivers;
    @FXML private Label lblDate;
    @FXML private ComboBox<String> cmbSearchType;
    @FXML private TextField txtSearch;

    @FXML private TextField txtDriverId;
    @FXML private TextField txtName;
    @FXML private TextField txtNic;
    @FXML private TextField txtPhone;
    @FXML private TextField txtLicenceNo;
    @FXML private DatePicker dpLicenceExpiry;
    @FXML private TextField txtDailyCharge;
    @FXML private ComboBox<String> cmbStatus;

    @FXML private Button btnAdd;
    @FXML private Button btnUpdate;
    @FXML private Button btnDeactivate;

    @FXML private TableView<DriverTbl> tblDrivers;
    @FXML private TableColumn<DriverTbl, Integer> colId;
    @FXML private TableColumn<DriverTbl, String> colName;
    @FXML private TableColumn<DriverTbl, String> colNic;
    @FXML private TableColumn<DriverTbl, String> colPhone;
    @FXML private TableColumn<DriverTbl, String> colLicence;
    @FXML private TableColumn<DriverTbl, String> colExpiry;
    @FXML private TableColumn<DriverTbl, Double> colCharge;
    @FXML private TableColumn<DriverTbl, String> colStatus;

    private final DriverService driverService = new DriverService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));

        colId.setCellValueFactory(new PropertyValueFactory<>("driverId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colNic.setCellValueFactory(new PropertyValueFactory<>("nic"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colLicence.setCellValueFactory(new PropertyValueFactory<>("licenceNo"));
        colExpiry.setCellValueFactory(new PropertyValueFactory<>("licenceExpiry"));
        colCharge.setCellValueFactory(new PropertyValueFactory<>("dailyCharge"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        cmbSearchType.setItems(FXCollections.observableArrayList("By Name", "By NIC", "By Licence No", "By Status"));
        cmbSearchType.getSelectionModel().selectFirst();

        cmbStatus.setItems(FXCollections.observableArrayList("AVAILABLE", "ON_TRIP", "UNAVAILABLE", "INACTIVE"));
        cmbStatus.getSelectionModel().selectFirst();

        tblDrivers.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                populateForm(newV.getDriverId());
            }
        });

        boolean isOwner = SessionContext.isOwner();
        btnAdd.setDisable(!isOwner);
        btnUpdate.setDisable(!isOwner);
        btnDeactivate.setDisable(!isOwner);

        loadDrivers();
    }

    private void loadDrivers() {
        try {
            List<DriverTbl> list = driverService.searchDrivers(cmbSearchType.getValue(), txtSearch.getText());
            tblDrivers.setItems(FXCollections.observableArrayList(list));
            lblTotalDrivers.setText(String.valueOf(list.size()));
        } catch (SQLException e) {
            AlertUtil.error("Database Error", "Unable to load drivers: " + e.getMessage());
        }
    }

    private void populateForm(int driverId) {
        try {
            Driver d = driverService.getDriverById(driverId);
            if (d == null) return;
            txtDriverId.setText(String.valueOf(d.getDriverId()));
            txtName.setText(d.getName());
            txtNic.setText(d.getNic());
            txtPhone.setText(d.getPhone());
            txtLicenceNo.setText(d.getLicenceNo());
            dpLicenceExpiry.setValue(d.getLicenceExpiry());
            txtDailyCharge.setText(d.getDailyCharge().toPlainString());
            cmbStatus.setValue(d.getStatus());
        } catch (SQLException e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    private Driver readForm() {
        if (!ValidationUtil.isValidMoney(txtDailyCharge.getText())) {
            throw new IllegalArgumentException("Daily charge must be a valid amount.");
        }
        Driver d = new Driver();
        d.setName(txtName.getText().trim());
        d.setNic(txtNic.getText().trim());
        d.setPhone(txtPhone.getText().trim());
        d.setLicenceNo(txtLicenceNo.getText().trim());
        d.setLicenceExpiry(dpLicenceExpiry.getValue());
        d.setDailyCharge(new BigDecimal(txtDailyCharge.getText().trim()));
        d.setStatus(cmbStatus.getValue());
        return d;
    }

    @FXML
    void clickAddDriver(ActionEvent event) {
        try {
            driverService.saveDriver(readForm());
            AlertUtil.info("Success", "Driver added successfully!");
            clickClear(null);
            loadDrivers();
        } catch (SQLIntegrityConstraintViolationException e) {
            AlertUtil.warn("Duplicate", "A driver with this NIC or Licence Number already exists.");
        } catch (Exception e) {
            AlertUtil.warn("Validation / Error", e.getMessage());
        }
    }

    @FXML
    void clickUpdateDriver(ActionEvent event) {
        if (txtDriverId.getText().trim().isEmpty()) {
            AlertUtil.warn("Selection Required", "Please select a driver from the table first.");
            return;
        }
        try {
            Driver d = readForm();
            d.setDriverId(Integer.parseInt(txtDriverId.getText().trim()));
            driverService.updateDriver(d);
            AlertUtil.info("Success", "Driver updated successfully!");
            clickClear(null);
            loadDrivers();
        } catch (SQLIntegrityConstraintViolationException e) {
            AlertUtil.warn("Duplicate", "NIC or Licence Number already belongs to another driver.");
        } catch (Exception e) {
            AlertUtil.warn("Validation / Error", e.getMessage());
        }
    }

    @FXML
    void clickDeactivateDriver(ActionEvent event) {
        if (txtDriverId.getText().trim().isEmpty()) {
            AlertUtil.warn("Selection Required", "Please select a driver from the table first.");
            return;
        }
        if (AlertUtil.confirm("Confirm Deactivate", "Mark this driver as INACTIVE? Past trips will stay intact.")) {
            try {
                driverService.deactivateDriver(Integer.parseInt(txtDriverId.getText().trim()));
                AlertUtil.info("Deactivated", "Driver marked as INACTIVE.");
                clickClear(null);
                loadDrivers();
            } catch (Exception e) {
                AlertUtil.error("Error", e.getMessage());
            }
        }
    }

    @FXML
    void clickSearchDriver(ActionEvent event) {
        loadDrivers();
    }

    @FXML
    void clickClear(ActionEvent event) {
        txtDriverId.clear();
        txtName.clear();
        txtNic.clear();
        txtPhone.clear();
        txtLicenceNo.clear();
        dpLicenceExpiry.setValue(null);
        txtDailyCharge.clear();
        cmbStatus.getSelectionModel().selectFirst();
        tblDrivers.getSelectionModel().clearSelection();
    }
}
