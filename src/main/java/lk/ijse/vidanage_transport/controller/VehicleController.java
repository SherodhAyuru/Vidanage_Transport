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
import lk.ijse.vidanage_transport.model.Vehicle;
import lk.ijse.vidanage_transport.model.VehicleCategory;
import lk.ijse.vidanage_transport.model.tables.CategoryTbl;
import lk.ijse.vidanage_transport.model.tables.VehicleTbl;
import lk.ijse.vidanage_transport.service.VehicleService;
import lk.ijse.vidanage_transport.util.AlertUtil;
import lk.ijse.vidanage_transport.util.SessionContext;
import lk.ijse.vidanage_transport.util.ValidationUtil;

public class VehicleController implements Initializable {

    @FXML private Label lblTotalVehicles;
    @FXML private Label lblDate;
    @FXML private ComboBox<String> cmbSearchType;
    @FXML private TextField txtSearch;

    @FXML private TextField txtVehicleId;
    @FXML private TextField txtRegNumber;
    @FXML private ComboBox<VehicleCategory> cmbCategory;
    @FXML private TextField txtMakeModel;
    @FXML private TextField txtSeats;
    @FXML private ComboBox<String> cmbFuelType;
    @FXML private ComboBox<String> cmbStatus;
    @FXML private TextField txtCurrentMeter;
    @FXML private DatePicker dpInsuranceExpiry;
    @FXML private DatePicker dpRevenueExpiry;
    @FXML private DatePicker dpNextServiceDate;
    @FXML private TextField txtNextServiceMeter;

    @FXML private Button btnAddVehicle;
    @FXML private Button btnUpdateVehicle;
    @FXML private Button btnDeactivateVehicle;

    @FXML private TableView<VehicleTbl> tblVehicles;
    @FXML private TableColumn<VehicleTbl, Integer> colVehicleId;
    @FXML private TableColumn<VehicleTbl, String> colRegNo;
    @FXML private TableColumn<VehicleTbl, String> colCategory;
    @FXML private TableColumn<VehicleTbl, String> colMakeModel;
    @FXML private TableColumn<VehicleTbl, Integer> colSeats;
    @FXML private TableColumn<VehicleTbl, Integer> colMeter;
    @FXML private TableColumn<VehicleTbl, String> colVehicleStatus;
    @FXML private TableColumn<VehicleTbl, String> colInsExp;

    // Categories Tab
    @FXML private TextField txtCatId;
    @FXML private TextField txtCatName;
    @FXML private TextField txtDailyRate;
    @FXML private TextField txtPerKmRate;
    @FXML private TextField txtExtraHourRate;
    @FXML private ComboBox<String> cmbCatStatus;

    @FXML private Button btnAddCategory;
    @FXML private Button btnUpdateCategory;
    @FXML private Button btnDeactivateCategory;

    @FXML private TableView<CategoryTbl> tblCategories;
    @FXML private TableColumn<CategoryTbl, Integer> colCatId;
    @FXML private TableColumn<CategoryTbl, String> colCatName;
    @FXML private TableColumn<CategoryTbl, Double> colDailyRate;
    @FXML private TableColumn<CategoryTbl, Double> colPerKmRate;
    @FXML private TableColumn<CategoryTbl, Double> colExtraHrRate;
    @FXML private TableColumn<CategoryTbl, String> colCatStatus;

    private final VehicleService vehicleService = new VehicleService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));

        colVehicleId.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        colRegNo.setCellValueFactory(new PropertyValueFactory<>("regNumber"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        colMakeModel.setCellValueFactory(new PropertyValueFactory<>("makeModel"));
        colSeats.setCellValueFactory(new PropertyValueFactory<>("seats"));
        colMeter.setCellValueFactory(new PropertyValueFactory<>("currentMeter"));
        colVehicleStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colInsExp.setCellValueFactory(new PropertyValueFactory<>("insuranceExpiry"));

        colCatId.setCellValueFactory(new PropertyValueFactory<>("categoryId"));
        colCatName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colDailyRate.setCellValueFactory(new PropertyValueFactory<>("dailyRate"));
        colPerKmRate.setCellValueFactory(new PropertyValueFactory<>("ratePerKm"));
        colExtraHrRate.setCellValueFactory(new PropertyValueFactory<>("extraHourRate"));
        colCatStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        cmbSearchType.setItems(FXCollections.observableArrayList("By Reg Number", "By Make & Model", "By Category", "By Status"));
        cmbSearchType.getSelectionModel().selectFirst();

        cmbFuelType.setItems(FXCollections.observableArrayList("PETROL", "DIESEL", "HYBRID", "ELECTRIC"));
        cmbFuelType.getSelectionModel().selectFirst();

        cmbStatus.setItems(FXCollections.observableArrayList("AVAILABLE", "BOOKED", "ON_HIRE", "IN_SERVICE", "INACTIVE"));
        cmbStatus.getSelectionModel().selectFirst();

        cmbCatStatus.setItems(FXCollections.observableArrayList("ACTIVE", "INACTIVE"));
        cmbCatStatus.getSelectionModel().selectFirst();

        tblVehicles.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                populateVehicleForm(newV.getVehicleId());
            }
        });

        tblCategories.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                populateCategoryForm(newV.getCategoryId());
            }
        });

        applyRolePermissions();
        loadCategories();
        loadVehicles();
    }

    private void applyRolePermissions() {
        boolean isOwner = SessionContext.isOwner();
        btnAddVehicle.setDisable(!isOwner);
        btnUpdateVehicle.setDisable(!isOwner);
        btnDeactivateVehicle.setDisable(!isOwner);
        btnAddCategory.setDisable(!isOwner);
        btnUpdateCategory.setDisable(!isOwner);
        btnDeactivateCategory.setDisable(!isOwner);
    }

    private void loadCategories() {
        try {
            List<VehicleCategory> active = vehicleService.getActiveCategories();
            cmbCategory.setItems(FXCollections.observableArrayList(active));
            tblCategories.setItems(FXCollections.observableArrayList(vehicleService.getAllCategoriesTable()));
        } catch (SQLException e) {
            AlertUtil.error("Database Error", "Unable to load categories: " + e.getMessage());
        }
    }

    private void loadVehicles() {
        try {
            List<VehicleTbl> list = vehicleService.searchVehicles(cmbSearchType.getValue(), txtSearch.getText());
            tblVehicles.setItems(FXCollections.observableArrayList(list));
            lblTotalVehicles.setText(String.valueOf(list.size()));
        } catch (SQLException e) {
            AlertUtil.error("Database Error", "Unable to load vehicles: " + e.getMessage());
        }
    }

    private void populateVehicleForm(int id) {
        try {
            Vehicle v = vehicleService.getVehicleById(id);
            if (v == null) return;
            txtVehicleId.setText(String.valueOf(v.getVehicleId()));
            txtRegNumber.setText(v.getRegNumber());
            for (VehicleCategory cat : cmbCategory.getItems()) {
                if (cat.getCategoryId() == v.getCategoryId()) {
                    cmbCategory.setValue(cat);
                    break;
                }
            }
            txtMakeModel.setText(v.getMakeModel());
            txtSeats.setText(String.valueOf(v.getSeats()));
            cmbFuelType.setValue(v.getFuelType());
            cmbStatus.setValue(v.getStatus());
            txtCurrentMeter.setText(String.valueOf(v.getCurrentMeter()));
            dpInsuranceExpiry.setValue(v.getInsuranceExpiry());
            dpRevenueExpiry.setValue(v.getRevenueLicenceExpiry());
            dpNextServiceDate.setValue(v.getNextServiceDate());
            txtNextServiceMeter.setText(v.getNextServiceMeter() == null ? "" : String.valueOf(v.getNextServiceMeter()));
        } catch (SQLException e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    private void populateCategoryForm(int catId) {
        try {
            VehicleCategory c = vehicleService.getCategoryById(catId);
            if (c == null) return;
            txtCatId.setText(String.valueOf(c.getCategoryId()));
            txtCatName.setText(c.getName());
            txtDailyRate.setText(c.getDailyRate().toPlainString());
            txtPerKmRate.setText(c.getRatePerKm().toPlainString());
            txtExtraHourRate.setText(c.getExtraHourRate().toPlainString());
            cmbCatStatus.setValue(c.getStatus());
        } catch (SQLException e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    private Vehicle readVehicleForm() {
        if (!ValidationUtil.isValidInt(txtSeats.getText())) {
            throw new IllegalArgumentException("Seats must be a whole number.");
        }
        if (!ValidationUtil.isValidInt(txtCurrentMeter.getText())) {
            throw new IllegalArgumentException("Current meter must be a whole number.");
        }
        String nextSvcMeterStr = txtNextServiceMeter.getText().trim();
        if (!nextSvcMeterStr.isEmpty() && !ValidationUtil.isValidInt(nextSvcMeterStr)) {
            throw new IllegalArgumentException("Next service meter must be a whole number.");
        }
        VehicleCategory cat = cmbCategory.getValue();
        if (cat == null) {
            throw new IllegalArgumentException("Please select a Vehicle Category.");
        }

        Vehicle v = new Vehicle();
        v.setRegNumber(txtRegNumber.getText().trim());
        v.setCategoryId(cat.getCategoryId());
        v.setMakeModel(txtMakeModel.getText().trim());
        v.setSeats(Integer.parseInt(txtSeats.getText().trim()));
        v.setFuelType(cmbFuelType.getValue());
        v.setStatus(cmbStatus.getValue());
        v.setCurrentMeter(Integer.parseInt(txtCurrentMeter.getText().trim()));
        v.setInsuranceExpiry(dpInsuranceExpiry.getValue());
        v.setRevenueLicenceExpiry(dpRevenueExpiry.getValue());
        v.setNextServiceDate(dpNextServiceDate.getValue());
        v.setNextServiceMeter(nextSvcMeterStr.isEmpty() ? null : Integer.parseInt(nextSvcMeterStr));
        return v;
    }

    @FXML
    void clickAddVehicle(ActionEvent event) {
        try {
            Vehicle v = readVehicleForm();
            vehicleService.saveVehicle(v);
            AlertUtil.info("Success", "Vehicle added successfully!");
            clickClearVehicle(null);
            loadVehicles();
        } catch (SQLIntegrityConstraintViolationException e) {
            AlertUtil.warn("Duplicate", "A vehicle with this Registration Number already exists.");
        } catch (Exception e) {
            AlertUtil.warn("Validation / Error", e.getMessage());
        }
    }

    @FXML
    void clickUpdateVehicle(ActionEvent event) {
        if (txtVehicleId.getText().trim().isEmpty()) {
            AlertUtil.warn("Selection Required", "Please select a vehicle from the table first.");
            return;
        }
        try {
            Vehicle v = readVehicleForm();
            v.setVehicleId(Integer.parseInt(txtVehicleId.getText().trim()));
            vehicleService.updateVehicle(v);
            AlertUtil.info("Success", "Vehicle updated successfully!");
            clickClearVehicle(null);
            loadVehicles();
        } catch (SQLIntegrityConstraintViolationException e) {
            AlertUtil.warn("Duplicate", "A vehicle with this Registration Number already exists.");
        } catch (Exception e) {
            AlertUtil.warn("Validation / Error", e.getMessage());
        }
    }

    @FXML
    void clickDeactivateVehicle(ActionEvent event) {
        if (txtVehicleId.getText().trim().isEmpty()) {
            AlertUtil.warn("Selection Required", "Select a vehicle from the table first.");
            return;
        }
        if (AlertUtil.confirm("Confirm Deactivate", "Mark this vehicle as INACTIVE? Historical bookings remain intact.")) {
            try {
                vehicleService.deactivateVehicle(Integer.parseInt(txtVehicleId.getText().trim()));
                AlertUtil.info("Deactivated", "Vehicle marked as INACTIVE.");
                clickClearVehicle(null);
                loadVehicles();
            } catch (Exception e) {
                AlertUtil.error("Error", e.getMessage());
            }
        }
    }

    @FXML
    void clickSearchVehicle(ActionEvent event) {
        loadVehicles();
    }

    @FXML
    void clickClearVehicle(ActionEvent event) {
        txtVehicleId.clear();
        txtRegNumber.clear();
        cmbCategory.setValue(null);
        txtMakeModel.clear();
        txtSeats.clear();
        cmbFuelType.getSelectionModel().selectFirst();
        cmbStatus.getSelectionModel().selectFirst();
        txtCurrentMeter.clear();
        dpInsuranceExpiry.setValue(null);
        dpRevenueExpiry.setValue(null);
        dpNextServiceDate.setValue(null);
        txtNextServiceMeter.clear();
        tblVehicles.getSelectionModel().clearSelection();
    }

    private VehicleCategory readCategoryForm() {
        if (!ValidationUtil.isValidMoney(txtDailyRate.getText())
                || !ValidationUtil.isValidMoney(txtPerKmRate.getText())
                || !ValidationUtil.isValidMoney(txtExtraHourRate.getText())) {
            throw new IllegalArgumentException("Rates must be valid numeric values (e.g. 7500.00).");
        }
        VehicleCategory c = new VehicleCategory();
        c.setName(txtCatName.getText().trim());
        c.setDailyRate(new BigDecimal(txtDailyRate.getText().trim()));
        c.setRatePerKm(new BigDecimal(txtPerKmRate.getText().trim()));
        c.setExtraHourRate(new BigDecimal(txtExtraHourRate.getText().trim()));
        c.setStatus(cmbCatStatus.getValue());
        return c;
    }

    @FXML
    void clickAddCategory(ActionEvent event) {
        try {
            vehicleService.saveCategory(readCategoryForm());
            AlertUtil.info("Success", "Category & rates added successfully!");
            clickClearCategory(null);
            loadCategories();
        } catch (SQLIntegrityConstraintViolationException e) {
            AlertUtil.warn("Duplicate", "This category name already exists.");
        } catch (Exception e) {
            AlertUtil.warn("Validation / Error", e.getMessage());
        }
    }

    @FXML
    void clickUpdateCategory(ActionEvent event) {
        if (txtCatId.getText().trim().isEmpty()) {
            AlertUtil.warn("Selection Required", "Select a category from the table first.");
            return;
        }
        try {
            VehicleCategory c = readCategoryForm();
            c.setCategoryId(Integer.parseInt(txtCatId.getText().trim()));
            vehicleService.updateCategory(c);
            AlertUtil.info("Success", "Category & rates updated successfully!");
            clickClearCategory(null);
            loadCategories();
            loadVehicles();
        } catch (Exception e) {
            AlertUtil.warn("Validation / Error", e.getMessage());
        }
    }

    @FXML
    void clickDeactivateCategory(ActionEvent event) {
        if (txtCatId.getText().trim().isEmpty()) {
            AlertUtil.warn("Selection Required", "Select a category from the table first.");
            return;
        }
        if (AlertUtil.confirm("Confirm Deactivate", "Mark this category as INACTIVE?")) {
            try {
                vehicleService.deactivateCategory(Integer.parseInt(txtCatId.getText().trim()));
                AlertUtil.info("Deactivated", "Category marked as INACTIVE.");
                clickClearCategory(null);
                loadCategories();
            } catch (Exception e) {
                AlertUtil.error("Error", e.getMessage());
            }
        }
    }

    @FXML
    void clickClearCategory(ActionEvent event) {
        txtCatId.clear();
        txtCatName.clear();
        txtDailyRate.clear();
        txtPerKmRate.clear();
        txtExtraHourRate.clear();
        cmbCatStatus.getSelectionModel().selectFirst();
        tblCategories.getSelectionModel().clearSelection();
    }
}
