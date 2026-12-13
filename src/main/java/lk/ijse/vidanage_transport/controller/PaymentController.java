package lk.ijse.vidanage_transport.controller;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.ijse.vidanage_transport.model.Booking;
import lk.ijse.vidanage_transport.model.tables.InvoiceTbl;
import lk.ijse.vidanage_transport.model.tables.PaymentTbl;
import lk.ijse.vidanage_transport.service.BookingService;
import lk.ijse.vidanage_transport.service.PaymentService;
import lk.ijse.vidanage_transport.util.AlertUtil;
import lk.ijse.vidanage_transport.util.ReportUtil;
import lk.ijse.vidanage_transport.util.SessionContext;
import lk.ijse.vidanage_transport.util.ValidationUtil;

public class PaymentController implements Initializable {

    @FXML private Label lblNextPayId;
    @FXML private Label lblDate;

    @FXML private ComboBox<String> cmbBooking;
    @FXML private TextField txtBookingTotal;
    @FXML private TextField txtAlreadyPaid;
    @FXML private TextField txtBalanceDue;
    @FXML private ComboBox<String> cmbPaymentType;
    @FXML private ComboBox<String> cmbMethod;
    @FXML private TextField txtAmount;
    @FXML private TextField txtNote;
    @FXML private TextField txtSearchPay;

    @FXML private TableView<PaymentTbl> tblPayments;
    @FXML private TableColumn<PaymentTbl, String> colPayId;
    @FXML private TableColumn<PaymentTbl, String> colPayBooking;
    @FXML private TableColumn<PaymentTbl, String> colPayCustomer;
    @FXML private TableColumn<PaymentTbl, String> colPayDate;
    @FXML private TableColumn<PaymentTbl, String> colPayType;
    @FXML private TableColumn<PaymentTbl, String> colPayMethod;
    @FXML private TableColumn<PaymentTbl, Double> colPayAmount;

    @FXML private TextField txtSearchInv;
    @FXML private TableView<InvoiceTbl> tblInvoices;
    @FXML private TableColumn<InvoiceTbl, String> colInvId;
    @FXML private TableColumn<InvoiceTbl, String> colInvAgr;
    @FXML private TableColumn<InvoiceTbl, String> colInvBook;
    @FXML private TableColumn<InvoiceTbl, String> colInvCust;
    @FXML private TableColumn<InvoiceTbl, String> colInvDate;
    @FXML private TableColumn<InvoiceTbl, Double> colInvTotal;
    @FXML private TableColumn<InvoiceTbl, Double> colInvPaid;
    @FXML private TableColumn<InvoiceTbl, Double> colInvBal;

    private final PaymentService paymentService = new PaymentService();
    private final BookingService bookingService = new BookingService();
    private final Map<String, Booking> bookingMap = new LinkedHashMap<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));

        colPayId.setCellValueFactory(new PropertyValueFactory<>("paymentId"));
        colPayBooking.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        colPayCustomer.setCellValueFactory(new PropertyValueFactory<>("customer"));
        colPayDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colPayType.setCellValueFactory(new PropertyValueFactory<>("paymentType"));
        colPayMethod.setCellValueFactory(new PropertyValueFactory<>("method"));
        colPayAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));

        colInvId.setCellValueFactory(new PropertyValueFactory<>("invoiceId"));
        colInvAgr.setCellValueFactory(new PropertyValueFactory<>("agreementId"));
        colInvBook.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        colInvCust.setCellValueFactory(new PropertyValueFactory<>("customer"));
        colInvDate.setCellValueFactory(new PropertyValueFactory<>("issueDate"));
        colInvTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colInvPaid.setCellValueFactory(new PropertyValueFactory<>("paidAmount"));
        colInvBal.setCellValueFactory(new PropertyValueFactory<>("balance"));

        if (SessionContext.isOwner()) {
            cmbPaymentType.setItems(FXCollections.observableArrayList("ADVANCE", "DEPOSIT", "FINAL", "REFUND"));
        } else {
            cmbPaymentType.setItems(FXCollections.observableArrayList("ADVANCE", "DEPOSIT", "FINAL"));
        }
        cmbPaymentType.getSelectionModel().select("FINAL");

        cmbMethod.setItems(FXCollections.observableArrayList("CASH", "CARD", "BANK_TRANSFER"));
        cmbMethod.getSelectionModel().selectFirst();

        cmbBooking.setOnAction(e -> refreshBookingBalances());

        loadBookings();
        loadPayments();
        loadInvoices();
        refreshNextPayId();
    }

    private void refreshNextPayId() {
        try {
            lblNextPayId.setText(paymentService.nextPaymentId());
        } catch (SQLException e) {
            lblNextPayId.setText("PAY001");
        }
    }

    private void loadBookings() {
        try {
            bookingMap.clear();
            for (Booking b : bookingService.getActiveAndCompletedBookings()) {
                bookingMap.put(b.getBookingId() + " — " + b.getCustomerName() + " [" + b.getStatus() + "]", b);
            }
            cmbBooking.setItems(FXCollections.observableArrayList(bookingMap.keySet()));
        } catch (SQLException e) {
            AlertUtil.error("Error", "Unable to load bookings: " + e.getMessage());
        }
    }

    private void refreshBookingBalances() {
        Booking b = bookingMap.get(cmbBooking.getValue());
        if (b == null) {
            txtBookingTotal.clear();
            txtAlreadyPaid.clear();
            txtBalanceDue.clear();
            return;
        }
        try {
            BigDecimal total = paymentService.getTargetTotalForBooking(b.getBookingId());
            BigDecimal paid = paymentService.getTotalPaidForBooking(b.getBookingId());
            BigDecimal due = total.subtract(paid);
            txtBookingTotal.setText(String.format("%.2f", total));
            txtAlreadyPaid.setText(String.format("%.2f", paid));
            txtBalanceDue.setText(String.format("%.2f", due));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadPayments() {
        try {
            tblPayments.setItems(FXCollections.observableArrayList(paymentService.searchPayments(txtSearchPay.getText())));
        } catch (SQLException e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    private void loadInvoices() {
        try {
            tblInvoices.setItems(FXCollections.observableArrayList(paymentService.searchInvoices(txtSearchInv.getText())));
        } catch (SQLException e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    void clickSavePayment(ActionEvent event) {
        Booking b = bookingMap.get(cmbBooking.getValue());
        if (b == null) {
            AlertUtil.warn("Validation", "Please select a Booking.");
            return;
        }
        if (!ValidationUtil.isValidMoney(txtAmount.getText())) {
            AlertUtil.warn("Validation", "Please enter a valid payment amount.");
            return;
        }
        try {
            BigDecimal amount = new BigDecimal(txtAmount.getText().trim());
            String payId = paymentService.recordPayment(
                    b.getBookingId(), cmbPaymentType.getValue(), cmbMethod.getValue(), amount, txtNote.getText()
            );
            AlertUtil.info("Payment Recorded", "Payment " + payId + " recorded successfully!");

            Map<String, Object> params = new HashMap<>();
            params.put("PAYMENT_ID", payId);
            ReportUtil.viewReportAsync("payment_receipt", params, "Payment Receipt - " + payId);

            clickClearPayment(null);
            loadPayments();
            loadInvoices();
            refreshNextPayId();
        } catch (Exception e) {
            AlertUtil.warn("Payment Error", e.getMessage());
        }
    }

    @FXML
    void clickPrintReceipt(ActionEvent event) {
        PaymentTbl selected = tblPayments.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.warn("Selection Required", "Select a payment from the table first.");
            return;
        }
        Map<String, Object> params = new HashMap<>();
        params.put("PAYMENT_ID", selected.getPaymentId());
        ReportUtil.viewReportAsync("payment_receipt", params, "Payment Receipt - " + selected.getPaymentId());
    }

    @FXML
    void clickReprintSelectedInvoice(ActionEvent event) {
        InvoiceTbl selected = tblInvoices.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.warn("Selection Required", "Select an invoice from the table first.");
            return;
        }
        Map<String, Object> params = new HashMap<>();
        params.put("INVOICE_ID", selected.getInvoiceId());
        ReportUtil.viewReportAsync("hire_invoice", params, "Hire Invoice - " + selected.getInvoiceId());
    }

    @FXML
    void clickSearchPayments(ActionEvent event) {
        loadPayments();
    }

    @FXML
    void clickSearchInvoices(ActionEvent event) {
        loadInvoices();
    }

    @FXML
    void clickClearPayment(ActionEvent event) {
        cmbBooking.setValue(null);
        txtBookingTotal.clear();
        txtAlreadyPaid.clear();
        txtBalanceDue.clear();
        txtAmount.clear();
        txtNote.clear();
        cmbPaymentType.getSelectionModel().select("FINAL");
        cmbMethod.getSelectionModel().selectFirst();
    }
}
