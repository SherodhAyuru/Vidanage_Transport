package lk.ijse.vidanage_transport.controller;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.ijse.vidanage_transport.model.Booking;
import lk.ijse.vidanage_transport.model.HireAgreement;
import lk.ijse.vidanage_transport.model.HireCalculationResult;
import lk.ijse.vidanage_transport.model.Vehicle;
import lk.ijse.vidanage_transport.model.tables.HireTbl;
import lk.ijse.vidanage_transport.service.BookingService;
import lk.ijse.vidanage_transport.service.HireService;
import lk.ijse.vidanage_transport.service.PaymentService;
import lk.ijse.vidanage_transport.service.VehicleService;
import lk.ijse.vidanage_transport.util.AlertUtil;
import lk.ijse.vidanage_transport.util.ReportUtil;
import lk.ijse.vidanage_transport.util.SessionContext;
import lk.ijse.vidanage_transport.util.ValidationUtil;

public class HireController implements Initializable {

    @FXML private Label lblNextAgreement;
    @FXML private Label lblDate;
    @FXML private TabPane tabPane;
    @FXML private Tab tabReturn;

    // Issue tab
    @FXML private ComboBox<String> cmbIssueBooking;
    @FXML private TextField txtIssueVehicleInfo;
    @FXML private TextField txtIssueDriverInfo;
    @FXML private TextField txtStartMeter;
    @FXML private TextField txtIssueCondition;
    @FXML private TextField txtSearchHire;

    @FXML private TableView<HireTbl> tblHires;
    @FXML private TableColumn<HireTbl, String> colAgrId;
    @FXML private TableColumn<HireTbl, String> colBookId;
    @FXML private TableColumn<HireTbl, String> colCust;
    @FXML private TableColumn<HireTbl, String> colVeh;
    @FXML private TableColumn<HireTbl, Integer> colStartM;
    @FXML private TableColumn<HireTbl, String> colEndM;
    @FXML private TableColumn<HireTbl, Double> colTotal;
    @FXML private TableColumn<HireTbl, String> colAgrStatus;

    // Return tab
    @FXML private TextField txtReturnAgrId;
    @FXML private TextField txtReturnStartMeter;
    @FXML private TextField txtReturnEndMeter;
    @FXML private DatePicker dpActualReturn;
    @FXML private TextField txtActualReturnTime;
    @FXML private TextField txtExtraHours;
    @FXML private TextField txtExtraCharges;
    @FXML private TextField txtDamageCharges;
    @FXML private TextField txtDiscount;
    @FXML private TextField txtReturnCondition;
    @FXML private TextField txtFinalPayment;
    @FXML private ComboBox<String> cmbFinalPayMethod;

    @FXML private Label lblCalcRental;
    @FXML private Label lblCalcDistance;
    @FXML private Label lblCalcDriver;
    @FXML private Label lblCalcExtraHr;
    @FXML private Label lblCalcOther;
    @FXML private Label lblCalcDiscount;
    @FXML private Label lblCalcNetTotal;
    @FXML private Label lblCalcAlreadyPaid;
    @FXML private Label lblCalcBalance;

    private final HireService hireService = new HireService();
    private final BookingService bookingService = new BookingService();
    private final VehicleService vehicleService = new VehicleService();
    private final PaymentService paymentService = new PaymentService();

    private final Map<String, Booking> confirmedBookingMap = new LinkedHashMap<>();
    private BigDecimal currentAlreadyPaid = BigDecimal.ZERO;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));

        colAgrId.setCellValueFactory(new PropertyValueFactory<>("agreementId"));
        colBookId.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        colCust.setCellValueFactory(new PropertyValueFactory<>("customer"));
        colVeh.setCellValueFactory(new PropertyValueFactory<>("vehicle"));
        colStartM.setCellValueFactory(new PropertyValueFactory<>("startMeter"));
        colEndM.setCellValueFactory(new PropertyValueFactory<>("endMeter"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colAgrStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        cmbFinalPayMethod.setItems(FXCollections.observableArrayList("CASH", "CARD", "BANK_TRANSFER"));
        cmbFinalPayMethod.getSelectionModel().selectFirst();

        cmbIssueBooking.setOnAction(e -> onBookingSelectedForIssue());

        dpActualReturn.setValue(LocalDate.now());
        txtActualReturnTime.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));

        if (!SessionContext.isOwner()) {
            txtDiscount.setText("0.00");
            txtDiscount.setDisable(true);
        }

        loadConfirmedBookings();
        loadHireTable();
        refreshNextAgreementId();
    }

    private void refreshNextAgreementId() {
        try {
            lblNextAgreement.setText(hireService.nextAgreementId());
        } catch (SQLException e) {
            lblNextAgreement.setText("AG001");
        }
    }

    private void loadConfirmedBookings() {
        try {
            confirmedBookingMap.clear();
            for (Booking b : bookingService.getConfirmedBookings()) {
                String label = b.getBookingId() + " — " + b.getCustomerName() + " (" + b.getVehicleLabel() + ")";
                confirmedBookingMap.put(label, b);
            }
            cmbIssueBooking.setItems(FXCollections.observableArrayList(confirmedBookingMap.keySet()));
        } catch (SQLException e) {
            AlertUtil.error("Error", "Unable to load confirmed bookings: " + e.getMessage());
        }
    }

    private void onBookingSelectedForIssue() {
        Booking b = confirmedBookingMap.get(cmbIssueBooking.getValue());
        if (b == null) {
            txtIssueVehicleInfo.clear();
            txtIssueDriverInfo.clear();
            txtStartMeter.clear();
            return;
        }
        txtIssueVehicleInfo.setText(b.getVehicleLabel());
        txtIssueDriverInfo.setText(b.getHireType() + " — " + b.getDriverName());
        try {
            Vehicle v = vehicleService.getVehicleById(b.getVehicleId());
            if (v != null) {
                txtStartMeter.setText(String.valueOf(v.getCurrentMeter()));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadHireTable() {
        try {
            List<HireTbl> list = hireService.searchAgreements(txtSearchHire.getText());
            tblHires.setItems(FXCollections.observableArrayList(list));
        } catch (SQLException e) {
            AlertUtil.error("Error", "Unable to load hire agreements: " + e.getMessage());
        }
    }

    @FXML
    void clickIssueVehicle(ActionEvent event) {
        Booking b = confirmedBookingMap.get(cmbIssueBooking.getValue());
        if (b == null) {
            AlertUtil.warn("Validation", "Please select a Confirmed Booking.");
            return;
        }
        if (!ValidationUtil.isValidInt(txtStartMeter.getText())) {
            AlertUtil.warn("Validation", "Start meter must be a valid whole number.");
            return;
        }
        try {
            String agrId = hireService.issueVehicle(
                    b.getBookingId(),
                    LocalDateTime.now(),
                    Integer.parseInt(txtStartMeter.getText().trim()),
                    txtIssueCondition.getText().trim()
            );
            AlertUtil.info("Vehicle Issued", "Hire Agreement " + agrId + " created. Vehicle status updated to ON_HIRE.");
            cmbIssueBooking.setValue(null);
            txtIssueVehicleInfo.clear();
            txtIssueDriverInfo.clear();
            txtStartMeter.clear();
            txtIssueCondition.clear();
            loadConfirmedBookings();
            loadHireTable();
            refreshNextAgreementId();
        } catch (Exception e) {
            AlertUtil.warn("Issue Failed", e.getMessage());
        }
    }

    @FXML
    void clickSearchHire(ActionEvent event) {
        loadHireTable();
    }

    @FXML
    void clickRefreshHires(ActionEvent event) {
        loadConfirmedBookings();
        loadHireTable();
        refreshNextAgreementId();
    }

    @FXML
    void clickLoadIntoReturnTab(ActionEvent event) {
        HireTbl selected = tblHires.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.warn("Selection Required", "Select an ISSUED agreement from the table first.");
            return;
        }
        if (!"ISSUED".equalsIgnoreCase(selected.getStatus())) {
            AlertUtil.warn("Already Returned", "Agreement " + selected.getAgreementId() + " has already been returned.");
            return;
        }
        try {
            HireAgreement agr = hireService.getAgreementById(selected.getAgreementId());
            Booking b = bookingService.getBookingById(agr.getBookingId());
            currentAlreadyPaid = paymentService.getTotalPaidForBooking(b.getBookingId());

            txtReturnAgrId.setText(agr.getAgreementId());
            txtReturnStartMeter.setText(String.valueOf(agr.getStartMeter()));
            txtReturnEndMeter.setText(String.valueOf(agr.getStartMeter()));
            dpActualReturn.setValue(LocalDate.now());
            txtActualReturnTime.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
            BigDecimal autoExtraHrs = HireService.calculateExtraHours(b.getReturnDatetime(), LocalDateTime.now());
            txtExtraHours.setText(autoExtraHrs.toPlainString());
            txtExtraCharges.setText("0.00");
            txtDamageCharges.setText("0.00");
            txtDiscount.setText("0.00");
            txtReturnCondition.clear();
            txtFinalPayment.setText("0.00");

            lblCalcAlreadyPaid.setText(String.format("Rs. %,.2f", currentAlreadyPaid));
            tabPane.getSelectionModel().select(tabReturn);
            clickCalculateCharges(null);
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    void clickCalculateCharges(ActionEvent event) {
        String agrId = txtReturnAgrId.getText().trim();
        if (agrId.isEmpty()) {
            AlertUtil.warn("Selection Required", "Load an ISSUED agreement into the Return tab first.");
            return;
        }
        try {
            HireCalculationResult res = computePreview(agrId);
            lblCalcRental.setText(String.format("%d day(s) — Rs. %,.2f", res.getBillableDays(), res.getRentalCharge()));
            lblCalcDistance.setText(String.format("%d km — Rs. %,.2f", res.getDistanceKm(), res.getDistanceCharge()));
            lblCalcDriver.setText(String.format("Rs. %,.2f", res.getDriverCharge()));
            lblCalcExtraHr.setText(String.format("%s hr(s) — Rs. %,.2f", res.getExtraHours().toPlainString(), res.getExtraHourCharge()));
            lblCalcOther.setText(String.format("Rs. %,.2f", res.getExtraCharges().add(res.getDamageCharges())));
            lblCalcDiscount.setText(String.format("- Rs. %,.2f", res.getDiscountAmount()));
            lblCalcNetTotal.setText(String.format("Rs. %,.2f", res.getNetTotal()));

            BigDecimal finalPay = ValidationUtil.parseMoney(txtFinalPayment.getText());
            BigDecimal balance = res.getNetTotal().subtract(currentAlreadyPaid).subtract(finalPay);
            lblCalcBalance.setText(String.format("Rs. %,.2f", balance));
        } catch (Exception e) {
            AlertUtil.warn("Calculation Notice", e.getMessage());
        }
    }

    private HireCalculationResult computePreview(String agrId) throws SQLException {
        if (!ValidationUtil.isValidInt(txtReturnEndMeter.getText())) {
            throw new IllegalArgumentException("End meter must be a valid whole number.");
        }
        int endMeter = Integer.parseInt(txtReturnEndMeter.getText().trim());
        LocalDateTime actualRet = ValidationUtil.combineDateAndTime(dpActualReturn.getValue(), txtActualReturnTime.getText());
        BigDecimal extraHrs = txtExtraHours.getText().trim().isEmpty() ? null : ValidationUtil.parseMoney(txtExtraHours.getText());
        BigDecimal extraChg = ValidationUtil.parseMoney(txtExtraCharges.getText());
        BigDecimal dmgChg = ValidationUtil.parseMoney(txtDamageCharges.getText());
        BigDecimal discount = SessionContext.isOwner() ? ValidationUtil.parseMoney(txtDiscount.getText()) : BigDecimal.ZERO;

        return hireService.previewReturnCalculation(agrId, endMeter, actualRet, extraHrs, extraChg, dmgChg, discount);
    }

    @FXML
    void clickCompleteReturn(ActionEvent event) {
        String agrId = txtReturnAgrId.getText().trim();
        if (agrId.isEmpty()) {
            AlertUtil.warn("Selection Required", "Load an ISSUED agreement first.");
            return;
        }
        try {
            if (!ValidationUtil.isValidInt(txtReturnEndMeter.getText())) {
                throw new IllegalArgumentException("End meter must be a valid whole number.");
            }
            String finalPayStr = txtFinalPayment.getText().trim().isEmpty() ? "0.00" : txtFinalPayment.getText().trim();
            if (!ValidationUtil.isValidMoney(finalPayStr)) {
                throw new IllegalArgumentException("Final payment must be a valid monetary amount.");
            }
            int endMeter = Integer.parseInt(txtReturnEndMeter.getText().trim());
            LocalDateTime actualRet = ValidationUtil.combineDateAndTime(dpActualReturn.getValue(), txtActualReturnTime.getText());
            BigDecimal extraHrs = txtExtraHours.getText().trim().isEmpty() ? null : ValidationUtil.parseMoney(txtExtraHours.getText());
            BigDecimal extraChg = ValidationUtil.parseMoney(txtExtraCharges.getText());
            BigDecimal dmgChg = ValidationUtil.parseMoney(txtDamageCharges.getText());
            BigDecimal discount = SessionContext.isOwner() ? ValidationUtil.parseMoney(txtDiscount.getText()) : BigDecimal.ZERO;
            BigDecimal finalPay = new BigDecimal(finalPayStr);

            String invoiceId = hireService.returnVehicleAndGenerateInvoice(
                    agrId, endMeter, actualRet, txtReturnCondition.getText().trim(),
                    extraHrs, extraChg, dmgChg, discount, finalPay, cmbFinalPayMethod.getValue()
            );

            AlertUtil.info("Return Complete", "Vehicle returned & Invoice " + invoiceId + " generated!");

            Map<String, Object> params = new HashMap<>();
            params.put("INVOICE_ID", invoiceId);
            ReportUtil.viewReportAsync("hire_invoice", params, "Hire Invoice - " + invoiceId);

            clearReturnFields();
            loadConfirmedBookings();
            loadHireTable();
            tabPane.getSelectionModel().selectFirst();
        } catch (Exception e) {
            AlertUtil.warn("Return Failed", e.getMessage());
        }
    }

    @FXML
    void clickReprintInvoice(ActionEvent event) {
        HireTbl selected = tblHires.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.warn("Selection Required", "Select a RETURNED hire agreement to reprint its invoice.");
            return;
        }
        try {
            String invoiceId = hireService.findInvoiceIdForAgreement(selected.getAgreementId());
            if (invoiceId == null) {
                AlertUtil.warn("No Invoice", "This agreement has not been returned and invoiced yet.");
                return;
            }
            Map<String, Object> params = new HashMap<>();
            params.put("INVOICE_ID", invoiceId);
            ReportUtil.viewReportAsync("hire_invoice", params, "Hire Invoice - " + invoiceId);
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    private void clearReturnFields() {
        txtReturnAgrId.clear();
        txtReturnStartMeter.clear();
        txtReturnEndMeter.clear();
        txtExtraHours.clear();
        txtExtraCharges.clear();
        txtDamageCharges.clear();
        txtDiscount.setText("0.00");
        txtReturnCondition.clear();
        txtFinalPayment.clear();
        lblCalcRental.setText("Rs. 0.00");
        lblCalcDistance.setText("Rs. 0.00");
        lblCalcDriver.setText("Rs. 0.00");
        lblCalcExtraHr.setText("Rs. 0.00");
        lblCalcOther.setText("Rs. 0.00");
        lblCalcDiscount.setText("Rs. 0.00");
        lblCalcNetTotal.setText("Rs. 0.00");
        lblCalcAlreadyPaid.setText("Rs. 0.00");
        lblCalcBalance.setText("Rs. 0.00");
    }
}
