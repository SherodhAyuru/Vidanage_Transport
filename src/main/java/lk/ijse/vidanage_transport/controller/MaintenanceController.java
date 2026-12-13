package lk.ijse.vidanage_transport.controller;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
import lk.ijse.vidanage_transport.model.Maintenance;
import lk.ijse.vidanage_transport.model.Vehicle;
import lk.ijse.vidanage_transport.model.tables.AlertTbl;
import lk.ijse.vidanage_transport.model.tables.MaintenanceTbl;
import lk.ijse.vidanage_transport.service.MaintenanceAlertService;
import lk.ijse.vidanage_transport.service.VehicleService;
import lk.ijse.vidanage_transport.util.AlertUtil;
import lk.ijse.vidanage_transport.util.SessionContext;
import lk.ijse.vidanage_transport.util.ValidationUtil;

public class MaintenanceController implements Initializable {

    @FXML private Label lblAlertTotal;
    @FXML private Label lblDate;

    @FXML private TableView<AlertTbl> tblAlerts;
    @FXML private TableColumn<AlertTbl, String> colAlertCat;
    @FXML private TableColumn<AlertTbl, String> colAlertTarget;
    @FXML private TableColumn<AlertTbl, String> colAlertType;
    @FXML private TableColumn<AlertTbl, String> colAlertDue;
    @FXML private TableColumn<AlertTbl, String> colAlertSeverity;

    @FXML private TextField txtMaintId;
    @FXML private ComboBox<String> cmbVehicle;
    @FXML private DatePicker dpServiceDate;
    @FXML private ComboBox<String> cmbServiceType;
    @FXML private TextField txtDescription;
    @FXML private TextField txtMeterReading;
    @FXML private TextField txtCost;
    @FXML private DatePicker dpNextServiceDate;
    @FXML private TextField txtNextServiceMeter;
    @FXML private ComboBox<String> cmbStatus;
    @FXML private TextField txtSearchMaint;

    @FXML private Button btnAddMaint;
    @FXML private Button btnUpdateMaint;

    @FXML private TableView<MaintenanceTbl> tblMaintenance;
    @FXML private TableColumn<MaintenanceTbl, Integer> colMId;
    @FXML private TableColumn<MaintenanceTbl, String> colMVeh;
    @FXML private TableColumn<MaintenanceTbl, String> colMDate;
    @FXML private TableColumn<MaintenanceTbl, String> colMType;
    @FXML private TableColumn<MaintenanceTbl, String> colMDesc;
    @FXML private TableColumn<MaintenanceTbl, Double> colMCost;
    @FXML private TableColumn<MaintenanceTbl, String> colMStatus;

    private final MaintenanceAlertService maintService = new MaintenanceAlertService();
    private final VehicleService vehicleService = new VehicleService();
    private final Map<String, Integer> vehicleMap = new LinkedHashMap<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));

        colAlertCat.setCellValueFactory(new PropertyValueFactory<>("category"));
        colAlertTarget.setCellValueFactory(new PropertyValueFactory<>("target"));
        colAlertType.setCellValueFactory(new PropertyValueFactory<>("alertType"));
        colAlertDue.setCellValueFactory(new PropertyValueFactory<>("dueInfo"));
        colAlertSeverity.setCellValueFactory(new PropertyValueFactory<>("severity"));

        colMId.setCellValueFactory(new PropertyValueFactory<>("maintenanceId"));
        colMVeh.setCellValueFactory(new PropertyValueFactory<>("vehicle"));
        colMDate.setCellValueFactory(new PropertyValueFactory<>("serviceDate"));
        colMType.setCellValueFactory(new PropertyValueFactory<>("serviceType"));
        colMDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colMCost.setCellValueFactory(new PropertyValueFactory<>("cost"));
        colMStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        cmbServiceType.setItems(FXCollections.observableArrayList(
                "ROUTINE_SERVICE", "REPAIR", "TYRE_BATTERY", "DOCUMENT_RENEWAL"
        ));
        cmbServiceType.getSelectionModel().selectFirst();

        cmbStatus.setItems(FXCollections.observableArrayList("COMPLETED", "IN_PROGRESS"));
        cmbStatus.getSelectionModel().selectFirst();

        dpServiceDate.setValue(LocalDate.now());

        tblMaintenance.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                populateForm(newV.getMaintenanceId());
            }
        });

        boolean isOwner = SessionContext.isOwner();
        btnAddMaint.setDisable(!isOwner);
        btnUpdateMaint.setDisable(!isOwner);

        loadVehicles();
        loadAlerts();
        loadMaintenanceTable();
    }

    private void loadVehicles() {
        try {
            vehicleMap.clear();
            for (Vehicle v : vehicleService.getAllVehicleModels()) {
                vehicleMap.put(v.getRegNumber() + " - " + v.getMakeModel(), v.getVehicleId());
            }
            cmbVehicle.setItems(FXCollections.observableArrayList(vehicleMap.keySet()));
        } catch (SQLException e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    private void loadAlerts() {
        try {
            List<AlertTbl> alerts = maintService.getActiveAlerts();
            tblAlerts.setItems(FXCollections.observableArrayList(alerts));
            lblAlertTotal.setText(String.valueOf(alerts.size()));
        } catch (SQLException e) {
            AlertUtil.error("Error", "Unable to load alerts: " + e.getMessage());
        }
    }

    private void loadMaintenanceTable() {
        try {
            tblMaintenance.setItems(FXCollections.observableArrayList(
                    maintService.searchMaintenance(txtSearchMaint.getText())
            ));
        } catch (SQLException e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    private void populateForm(int id) {
        try {
            Maintenance m = maintService.getMaintenanceById(id);
            if (m == null) return;
            txtMaintId.setText(String.valueOf(m.getMaintenanceId()));
            for (Map.Entry<String, Integer> e : vehicleMap.entrySet()) {
                if (e.getValue() == m.getVehicleId()) {
                    cmbVehicle.setValue(e.getKey());
                    break;
                }
            }
            dpServiceDate.setValue(m.getServiceDate());
            cmbServiceType.setValue(m.getServiceType());
            txtDescription.setText(m.getDescription());
            txtMeterReading.setText(m.getMeterReading() == null ? "" : String.valueOf(m.getMeterReading()));
            txtCost.setText(m.getCost().toPlainString());
            dpNextServiceDate.setValue(m.getNextServiceDate());
            txtNextServiceMeter.setText(m.getNextServiceMeter() == null ? "" : String.valueOf(m.getNextServiceMeter()));
            cmbStatus.setValue(m.getStatus());
        } catch (SQLException e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    private Maintenance readForm() {
        String vKey = cmbVehicle.getValue();
        if (vKey == null || !vehicleMap.containsKey(vKey)) {
            throw new IllegalArgumentException("Please select a Vehicle.");
        }
        String costStr = txtCost.getText().trim().isEmpty() ? "0.00" : txtCost.getText().trim();
        if (!ValidationUtil.isValidMoney(costStr)) {
            throw new IllegalArgumentException("Cost must be a valid amount.");
        }
        String meterStr = txtMeterReading.getText().trim();
        if (!meterStr.isEmpty() && !ValidationUtil.isValidInt(meterStr)) {
            throw new IllegalArgumentException("Meter reading must be a whole number.");
        }
        String nextMeterStr = txtNextServiceMeter.getText().trim();
        if (!nextMeterStr.isEmpty() && !ValidationUtil.isValidInt(nextMeterStr)) {
            throw new IllegalArgumentException("Next service meter must be a whole number.");
        }

        Maintenance m = new Maintenance();
        m.setVehicleId(vehicleMap.get(vKey));
        m.setServiceDate(dpServiceDate.getValue());
        m.setServiceType(cmbServiceType.getValue());
        m.setDescription(txtDescription.getText().trim());
        m.setMeterReading(meterStr.isEmpty() ? null : Integer.parseInt(meterStr));
        m.setCost(new BigDecimal(costStr));
        m.setNextServiceDate(dpNextServiceDate.getValue());
        m.setNextServiceMeter(nextMeterStr.isEmpty() ? null : Integer.parseInt(nextMeterStr));
        m.setStatus(cmbStatus.getValue());
        return m;
    }

    @FXML
    void clickAddMaintenance(ActionEvent event) {
        try {
            maintService.saveMaintenance(readForm());
            AlertUtil.info("Saved", "Maintenance record saved and vehicle service status updated.");
            clickClearMaint(null);
            loadMaintenanceTable();
            loadAlerts();
        } catch (Exception e) {
            AlertUtil.warn("Validation / Error", e.getMessage());
        }
    }

    @FXML
    void clickUpdateMaintenance(ActionEvent event) {
        if (txtMaintId.getText().trim().isEmpty()) {
            AlertUtil.warn("Selection Required", "Select a maintenance record from the table first.");
            return;
        }
        try {
            Maintenance m = readForm();
            m.setMaintenanceId(Integer.parseInt(txtMaintId.getText().trim()));
            maintService.updateMaintenance(m);
            AlertUtil.info("Updated", "Maintenance record updated.");
            clickClearMaint(null);
            loadMaintenanceTable();
            loadAlerts();
        } catch (Exception e) {
            AlertUtil.warn("Validation / Error", e.getMessage());
        }
    }

    @FXML
    void clickSearchMaint(ActionEvent event) {
        loadMaintenanceTable();
    }

    @FXML
    void clickRefreshAlerts(ActionEvent event) {
        loadAlerts();
    }

    @FXML
    void clickClearMaint(ActionEvent event) {
        txtMaintId.clear();
        cmbVehicle.setValue(null);
        dpServiceDate.setValue(LocalDate.now());
        cmbServiceType.getSelectionModel().selectFirst();
        txtDescription.clear();
        txtMeterReading.clear();
        txtCost.clear();
        dpNextServiceDate.setValue(null);
        txtNextServiceMeter.clear();
        cmbStatus.getSelectionModel().selectFirst();
        tblMaintenance.getSelectionModel().clearSelection();
    }
}
