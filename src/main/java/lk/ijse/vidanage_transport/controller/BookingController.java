package lk.ijse.vidanage_transport.controller;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.util.Pair;
import lk.ijse.vidanage_transport.model.Booking;
import lk.ijse.vidanage_transport.model.Customer;
import lk.ijse.vidanage_transport.model.Driver;
import lk.ijse.vidanage_transport.model.Vehicle;
import lk.ijse.vidanage_transport.model.VehicleCategory;
import lk.ijse.vidanage_transport.model.tables.BookingTbl;
import lk.ijse.vidanage_transport.service.BookingService;
import lk.ijse.vidanage_transport.service.CustomerService;
import lk.ijse.vidanage_transport.service.DriverService;
import lk.ijse.vidanage_transport.service.VehicleService;
import lk.ijse.vidanage_transport.util.AlertUtil;
import lk.ijse.vidanage_transport.util.ReportUtil;
import lk.ijse.vidanage_transport.util.SessionContext;
import lk.ijse.vidanage_transport.util.ValidationUtil;

public class BookingController implements Initializable {

    @FXML private Label lblBookingIdHeader;
    @FXML private Label lblDate;
    @FXML private ComboBox<String> cmbSearchType;
    @FXML private TextField txtSearch;

    @FXML private TextField txtBookingId;
    @FXML private DatePicker dpPickup;
    @FXML private TextField txtPickupTime;
    @FXML private DatePicker dpReturn;
    @FXML private TextField txtReturnTime;
    @FXML private ComboBox<String> cmbCategoryFilter;
    @FXML private ComboBox<String> cmbHireType;
    @FXML private ComboBox<String> cmbCustomer;
    @FXML private ComboBox<String> cmbVehicle;
    @FXML private ComboBox<String> cmbDriver;
    @FXML private TextField txtPickupLocation;
    @FXML private TextField txtAdvance;
    @FXML private ComboBox<String> cmbPayMethod;
    @FXML private Label lblEstimatedTotal;
    @FXML private TextField txtNotes;
    @FXML private Button btnCreateBooking;
    @FXML private Button btnUpdateBooking;
    @FXML private Button btnCancelBooking;

    @FXML private TableView<BookingTbl> tblBookings;
    @FXML private TableColumn<BookingTbl, String> colBookingId;
    @FXML private TableColumn<BookingTbl, String> colCustomer;
    @FXML private TableColumn<BookingTbl, String> colVehicle;
    @FXML private TableColumn<BookingTbl, String> colDriver;
    @FXML private TableColumn<BookingTbl, String> colPickup;
    @FXML private TableColumn<BookingTbl, String> colReturn;
    @FXML private TableColumn<BookingTbl, Double> colAdvance;
    @FXML private TableColumn<BookingTbl, String> colStatus;

    private final BookingService bookingService = new BookingService();
    private final CustomerService customerService = new CustomerService();
    private final VehicleService vehicleService = new VehicleService();
    private final DriverService driverService = new DriverService();

    private final Map<String, Integer> categoryIdMap = new LinkedHashMap<>();
    private final Map<String, Integer> customerIdMap = new LinkedHashMap<>();
    private final Map<String, Vehicle> availableVehicleMap = new LinkedHashMap<>();
    private final Map<String, Driver> availableDriverMap = new LinkedHashMap<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));

        colBookingId.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customer"));
        colVehicle.setCellValueFactory(new PropertyValueFactory<>("vehicle"));
        colDriver.setCellValueFactory(new PropertyValueFactory<>("driver"));
        colPickup.setCellValueFactory(new PropertyValueFactory<>("pickup"));
        colReturn.setCellValueFactory(new PropertyValueFactory<>("returnDt"));
        colAdvance.setCellValueFactory(new PropertyValueFactory<>("advance"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        cmbSearchType.setItems(FXCollections.observableArrayList("By Customer", "By Booking ID", "By Vehicle", "By Status"));
        cmbSearchType.getSelectionModel().selectFirst();

        cmbHireType.setItems(FXCollections.observableArrayList("WITH_DRIVER", "SELF_DRIVE"));
        cmbHireType.getSelectionModel().selectFirst();
        cmbHireType.setOnAction(e -> {
            boolean withDrv = "WITH_DRIVER".equals(cmbHireType.getValue());
            cmbDriver.setDisable(!withDrv);
            if (!withDrv) cmbDriver.setValue(null);
            recalculateEstimate();
        });

        cmbPayMethod.setItems(FXCollections.observableArrayList("CASH", "CARD", "BANK_TRANSFER"));
        cmbPayMethod.getSelectionModel().selectFirst();

        cmbVehicle.setOnAction(e -> recalculateEstimate());
        cmbDriver.setOnAction(e -> recalculateEstimate());

        dpPickup.setValue(LocalDate.now());
        txtPickupTime.setText("08:30");
        dpReturn.setValue(LocalDate.now().plusDays(1));
        txtReturnTime.setText("18:00");

        tblBookings.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                populateForm(newV.getBookingId());
            }
        });

        loadInitialLookups();
        refreshAvailability(null);
        loadBookingsTable();
        refreshNextBookingId();
    }

    private void loadInitialLookups() {
        try {
            categoryIdMap.clear();
            categoryIdMap.put("All Categories", null);
            for (VehicleCategory cat : vehicleService.getActiveCategories()) {
                categoryIdMap.put(cat.getName(), cat.getCategoryId());
            }
            cmbCategoryFilter.setItems(FXCollections.observableArrayList(categoryIdMap.keySet()));
            cmbCategoryFilter.getSelectionModel().selectFirst();

            customerIdMap.clear();
            for (Customer c : customerService.getActiveCustomers()) {
                customerIdMap.put(c.getCustomerId() + " - " + c.getName() + " (" + c.getPhone() + ")", c.getCustomerId());
            }
            cmbCustomer.setItems(FXCollections.observableArrayList(customerIdMap.keySet()));
        } catch (SQLException e) {
            AlertUtil.error("Database Error", "Unable to load lookup lists: " + e.getMessage());
        }
    }

    private void refreshNextBookingId() {
        try {
            lblBookingIdHeader.setText(bookingService.nextBookingId());
        } catch (SQLException e) {
            lblBookingIdHeader.setText("BK001");
        }
    }

    private void loadBookingsTable() {
        try {
            List<BookingTbl> rows = bookingService.searchBookings(cmbSearchType.getValue(), txtSearch.getText());
            tblBookings.setItems(FXCollections.observableArrayList(rows));
        } catch (SQLException e) {
            AlertUtil.error("Error", "Unable to load bookings: " + e.getMessage());
        }
    }

    @FXML
    void clickCheckAvailability(ActionEvent event) {
        String excludeId = txtBookingId.getText().trim().isEmpty() ? null : txtBookingId.getText().trim();
        refreshAvailability(excludeId);
    }

    private void refreshAvailability(String excludeBookingId) {
        try {
            LocalDateTime pickup = ValidationUtil.combineDateAndTime(dpPickup.getValue(), txtPickupTime.getText());
            LocalDateTime ret = ValidationUtil.combineDateAndTime(dpReturn.getValue(), txtReturnTime.getText());
            Integer catId = categoryIdMap.get(cmbCategoryFilter.getValue());

            List<Vehicle> freeVehicles = bookingService.findAvailableVehicles(pickup, ret, catId, excludeBookingId);
            availableVehicleMap.clear();
            for (Vehicle v : freeVehicles) {
                availableVehicleMap.put(v.getRegNumber() + " - " + v.getMakeModel() + " (" + v.getCategoryName() + ")", v);
            }
            cmbVehicle.setItems(FXCollections.observableArrayList(availableVehicleMap.keySet()));

            List<Driver> freeDrivers = bookingService.findAvailableDrivers(pickup, ret, excludeBookingId);
            availableDriverMap.clear();
            for (Driver d : freeDrivers) {
                availableDriverMap.put(d.getName() + " (Rs. " + d.getDailyCharge() + "/day)", d);
            }
            cmbDriver.setItems(FXCollections.observableArrayList(availableDriverMap.keySet()));
            recalculateEstimate();
        } catch (Exception e) {
            AlertUtil.warn("Availability Check", e.getMessage());
        }
    }

    private void recalculateEstimate() {
        try {
            if (dpPickup.getValue() == null || dpReturn.getValue() == null) return;
            LocalDateTime pickup = ValidationUtil.combineDateAndTime(dpPickup.getValue(), txtPickupTime.getText());
            LocalDateTime ret = ValidationUtil.combineDateAndTime(dpReturn.getValue(), txtReturnTime.getText());
            if (!ret.isAfter(pickup)) {
                lblEstimatedTotal.setText("Rs. 0.00");
                return;
            }
            Vehicle v = availableVehicleMap.get(cmbVehicle.getValue());
            if (v == null) {
                lblEstimatedTotal.setText("Rs. 0.00");
                return;
            }
            VehicleCategory cat = vehicleService.getCategoryById(v.getCategoryId());
            boolean withDriver = "WITH_DRIVER".equals(cmbHireType.getValue());
            Driver d = withDriver ? availableDriverMap.get(cmbDriver.getValue()) : null;
            BigDecimal drvDaily = d != null ? d.getDailyCharge() : BigDecimal.ZERO;
            BigDecimal est = BookingService.estimateTotal(pickup, ret, cat.getDailyRate(), drvDaily, withDriver);
            lblEstimatedTotal.setText(String.format("Rs. %,.2f", est));
        } catch (Exception ignored) {
            lblEstimatedTotal.setText("Rs. 0.00");
        }
    }

    private void populateForm(String bookingId) {
        try {
            Booking b = bookingService.getBookingById(bookingId);
            if (b == null) return;

            txtBookingId.setText(b.getBookingId());
            dpPickup.setValue(b.getPickupDatetime().toLocalDate());
            txtPickupTime.setText(b.getPickupDatetime().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")));
            dpReturn.setValue(b.getReturnDatetime().toLocalDate());
            txtReturnTime.setText(b.getReturnDatetime().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")));
            cmbHireType.setValue(b.getHireType());

            for (Map.Entry<String, Integer> e : customerIdMap.entrySet()) {
                if (e.getValue() == b.getCustomerId()) {
                    cmbCustomer.setValue(e.getKey());
                    break;
                }
            }

            refreshAvailability(b.getBookingId());
            Vehicle currentV = vehicleService.getVehicleById(b.getVehicleId());
            if (currentV != null) {
                String vLabel = currentV.getRegNumber() + " - " + currentV.getMakeModel() + " (" + currentV.getCategoryName() + ")";
                if (!availableVehicleMap.containsKey(vLabel)) {
                    availableVehicleMap.put(vLabel, currentV);
                    cmbVehicle.getItems().add(vLabel);
                }
                cmbVehicle.setValue(vLabel);
            }

            if (b.getDriverId() != null) {
                Driver currentD = driverService.getDriverById(b.getDriverId());
                if (currentD != null) {
                    String dLabel = currentD.getName() + " (Rs. " + currentD.getDailyCharge() + "/day)";
                    if (!availableDriverMap.containsKey(dLabel)) {
                        availableDriverMap.put(dLabel, currentD);
                        cmbDriver.getItems().add(dLabel);
                    }
                    cmbDriver.setValue(dLabel);
                }
            } else {
                cmbDriver.setValue(null);
            }

            txtPickupLocation.setText(b.getPickupLocation());
            txtAdvance.setText(b.getAdvanceAmount().toPlainString());
            lblEstimatedTotal.setText(String.format("Rs. %,.2f", b.getEstimatedTotal()));
            txtNotes.setText(b.getNotes() == null ? "" : b.getNotes());
        } catch (SQLException e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    private Booking readForm() {
        String custKey = cmbCustomer.getValue();
        if (custKey == null || !customerIdMap.containsKey(custKey)) {
            throw new IllegalArgumentException("Please select a Customer.");
        }
        Vehicle v = availableVehicleMap.get(cmbVehicle.getValue());
        if (v == null) {
            throw new IllegalArgumentException("Please select an Available Vehicle.");
        }
        String advStr = txtAdvance.getText().trim().isEmpty() ? "0.00" : txtAdvance.getText().trim();
        if (!ValidationUtil.isValidMoney(advStr)) {
            throw new IllegalArgumentException("Invalid Advance amount.");
        }

        Booking b = new Booking();
        b.setCustomerId(customerIdMap.get(custKey));
        b.setVehicleId(v.getVehicleId());
        b.setHireType(cmbHireType.getValue());
        if ("WITH_DRIVER".equals(b.getHireType())) {
            Driver d = availableDriverMap.get(cmbDriver.getValue());
            if (d == null) {
                throw new IllegalArgumentException("Please select an Available Driver.");
            }
            b.setDriverId(d.getDriverId());
        }
        b.setPickupDatetime(ValidationUtil.combineDateAndTime(dpPickup.getValue(), txtPickupTime.getText()));
        b.setReturnDatetime(ValidationUtil.combineDateAndTime(dpReturn.getValue(), txtReturnTime.getText()));
        b.setPickupLocation(txtPickupLocation.getText().trim());
        b.setAdvanceAmount(new BigDecimal(advStr));
        b.setNotes(txtNotes.getText().trim());
        return b;
    }

    @FXML
    void clickCreateBooking(ActionEvent event) {
        if (!txtBookingId.getText().trim().isEmpty()) {
            AlertUtil.warn("Clear First", "Click Clear before creating a brand-new booking.");
            return;
        }
        try {
            Booking b = readForm();
            String advancePayId = bookingService.createBooking(b, cmbPayMethod.getValue());
            AlertUtil.info("Booking Confirmed", "Booking " + b.getBookingId() + " saved successfully!");

            if (advancePayId != null) {
                Map<String, Object> params = new HashMap<>();
                params.put("PAYMENT_ID", advancePayId);
                ReportUtil.viewReportAsync("payment_receipt", params, "Advance Receipt - " + advancePayId);
            }

            clickClear(null);
            loadBookingsTable();
            refreshNextBookingId();
        } catch (Exception e) {
            AlertUtil.warn("Booking Failed", e.getMessage());
        }
    }

    @FXML
    void clickUpdateBooking(ActionEvent event) {
        String id = txtBookingId.getText().trim();
        if (id.isEmpty()) {
            AlertUtil.warn("Selection Required", "Select a CONFIRMED booking from the table first.");
            return;
        }
        try {
            Booking b = readForm();
            b.setBookingId(id);
            bookingService.updateBooking(b);
            AlertUtil.info("Updated", "Booking " + id + " updated successfully!");
            clickClear(null);
            loadBookingsTable();
        } catch (Exception e) {
            AlertUtil.warn("Update Failed", e.getMessage());
        }
    }

    @FXML
    void clickCancelBooking(ActionEvent event) {
        String id = txtBookingId.getText().trim();
        if (id.isEmpty()) {
            AlertUtil.warn("Selection Required", "Select a CONFIRMED booking from the table first.");
            return;
        }
        if (!AlertUtil.confirm("Cancel Booking", "Are you sure you want to cancel booking " + id + "?")) {
            return;
        }

        String ownerUser = null;
        String ownerPass = null;
        if (!SessionContext.isOwner()) {
            Optional<Pair<String, String>> creds = promptOwnerApproval();
            if (creds.isEmpty()) {
                return;
            }
            ownerUser = creds.get().getKey();
            ownerPass = creds.get().getValue();
        }

        try {
            bookingService.cancelBooking(id, ownerUser, ownerPass);
            AlertUtil.info("Cancelled", "Booking " + id + " has been cancelled.");
            clickClear(null);
            loadBookingsTable();
        } catch (Exception e) {
            AlertUtil.error("Cancellation Blocked", e.getMessage());
        }
    }

    private Optional<Pair<String, String>> promptOwnerApproval() {
        Dialog<Pair<String, String>> dialog = new Dialog<>();
        dialog.setTitle("Owner Approval Required");
        dialog.setHeaderText("Employee cancellation requires Owner authorization.");

        ButtonType approveBtn = new ButtonType("Authorize", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(approveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16, 16, 10, 16));

        TextField userField = new TextField();
        userField.setPromptText("Owner username");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Owner password");

        grid.add(new Label("Owner Username:"), 0, 0);
        grid.add(userField, 1, 0);
        grid.add(new Label("Owner Password:"), 0, 1);
        grid.add(passField, 1, 1);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> btn == approveBtn ? new Pair<>(userField.getText(), passField.getText()) : null);
        return dialog.showAndWait();
    }

    @FXML
    void clickSearchBookings(ActionEvent event) {
        loadBookingsTable();
    }

    @FXML
    void clickClear(ActionEvent event) {
        txtBookingId.clear();
        dpPickup.setValue(LocalDate.now());
        txtPickupTime.setText("08:30");
        dpReturn.setValue(LocalDate.now().plusDays(1));
        txtReturnTime.setText("18:00");
        cmbCategoryFilter.getSelectionModel().selectFirst();
        cmbHireType.getSelectionModel().selectFirst();
        cmbDriver.setDisable(false);
        cmbCustomer.setValue(null);
        cmbVehicle.setValue(null);
        cmbDriver.setValue(null);
        txtPickupLocation.clear();
        txtAdvance.clear();
        txtNotes.clear();
        lblEstimatedTotal.setText("Rs. 0.00");
        tblBookings.getSelectionModel().clearSelection();
        refreshAvailability(null);
        refreshNextBookingId();
    }
}
