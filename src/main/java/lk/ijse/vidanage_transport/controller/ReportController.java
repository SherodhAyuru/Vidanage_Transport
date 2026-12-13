package lk.ijse.vidanage_transport.controller;

import java.io.File;
import java.net.URL;
import java.sql.Date;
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
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import lk.ijse.vidanage_transport.model.tables.ReportTbl;
import lk.ijse.vidanage_transport.service.ReportService;
import lk.ijse.vidanage_transport.util.AlertUtil;
import lk.ijse.vidanage_transport.util.ReportUtil;

public class ReportController implements Initializable {

    @FXML private Label lblDate;
    @FXML private ComboBox<String> cmbReportType;
    @FXML private DatePicker dpFrom;
    @FXML private DatePicker dpTo;
    @FXML private Button btnGenerate;
    @FXML private Button btnPrint;
    @FXML private Button btnExport;

    @FXML private Label lblPeriodRevenue;
    @FXML private Label lblPeriodMaint;
    @FXML private Label lblNetOperating;

    @FXML private TableView<ReportTbl> tblReport;
    @FXML private TableColumn<ReportTbl, String> colRefNo;
    @FXML private TableColumn<ReportTbl, String> colDate;
    @FXML private TableColumn<ReportTbl, String> colDescription;
    @FXML private TableColumn<ReportTbl, Integer> colMetric;
    @FXML private TableColumn<ReportTbl, Double> colAmount;

    private static final Map<String, String> TEMPLATE_MAP = new LinkedHashMap<>();

    static {
        TEMPLATE_MAP.put(ReportService.REPORT_BOOKINGS, "booking_report");
        TEMPLATE_MAP.put(ReportService.REPORT_INCOME, "income_report");
        TEMPLATE_MAP.put(ReportService.REPORT_UTILIZATION, "vehicle_utilization_report");
        TEMPLATE_MAP.put(ReportService.REPORT_PAYMENTS, "payment_report");
        TEMPLATE_MAP.put(ReportService.REPORT_MAINTENANCE, "maintenance_report");
    }

    private final ReportService reportService = new ReportService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));

        colRefNo.setCellValueFactory(new PropertyValueFactory<>("refNo"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colMetric.setCellValueFactory(new PropertyValueFactory<>("metricCount"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));

        cmbReportType.setItems(FXCollections.observableArrayList(TEMPLATE_MAP.keySet()));
        cmbReportType.getSelectionModel().selectFirst();

        dpFrom.setValue(LocalDate.now().minusMonths(4).withDayOfMonth(1));
        dpTo.setValue(LocalDate.now());

        loadReportPreview();
    }

    @FXML
    void clickGenerateReport(ActionEvent event) {
        loadReportPreview();
    }

    @FXML
    void clickPrintReport(ActionEvent event) {
        String reportType = cmbReportType.getValue();
        if (!validateDates(reportType)) return;

        String template = TEMPLATE_MAP.get(reportType);
        ReportUtil.viewReportAsync(template, buildReportParams(), "Vidanage Transport — " + reportType);
    }

    @FXML
    void clickExportReport(ActionEvent event) {
        String reportType = cmbReportType.getValue();
        if (!validateDates(reportType)) return;

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export " + reportType + " as PDF");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        String safeName = reportType.replaceAll("[^A-Za-z0-9]+", "_");
        chooser.setInitialFileName(safeName + "_" + LocalDate.now() + ".pdf");

        File file = chooser.showSaveDialog(btnExport.getScene().getWindow());
        if (file == null) return;

        String template = TEMPLATE_MAP.get(reportType);
        btnExport.setDisable(true);
        ReportUtil.exportPdfAsync(
                template,
                buildReportParams(),
                file,
                () -> {
                    btnExport.setDisable(false);
                    AlertUtil.info("Exported", "PDF saved to:\n" + file.getAbsolutePath());
                },
                errMsg -> {
                    btnExport.setDisable(false);
                    AlertUtil.warn("Export Notice", errMsg);
                }
        );
    }

    @FXML
    void clickClearBtn(ActionEvent event) {
        cmbReportType.getSelectionModel().selectFirst();
        dpFrom.setValue(LocalDate.now().minusMonths(4).withDayOfMonth(1));
        dpTo.setValue(LocalDate.now());
        loadReportPreview();
    }

    private boolean validateDates(String reportType) {
        if (reportType == null || !TEMPLATE_MAP.containsKey(reportType)) {
            AlertUtil.warn("Warning", "Please select a Report Type.");
            return false;
        }
        LocalDate from = dpFrom.getValue();
        LocalDate to = dpTo.getValue();
        if (from == null || to == null) {
            AlertUtil.warn("Warning", "Please select both From and To dates.");
            return false;
        }
        if (from.isAfter(to)) {
            AlertUtil.warn("Warning", "'From' date cannot be after 'To' date.");
            return false;
        }
        return true;
    }

    private Map<String, Object> buildReportParams() {
        LocalDate from = dpFrom.getValue();
        LocalDate to = dpTo.getValue();
        Map<String, Object> params = new HashMap<>();
        params.put("FROM_DATE", Date.valueOf(from));
        params.put("TO_DATE", Date.valueOf(to));
        params.put("DATE_RANGE", from + " to " + to);
        return params;
    }

    private void loadReportPreview() {
        String reportType = cmbReportType.getValue();
        if (!validateDates(reportType)) return;

        LocalDate from = dpFrom.getValue();
        LocalDate to = dpTo.getValue();
        try {
            ReportService.ReportSummary sum = reportService.getSummary(from, to);
            lblPeriodRevenue.setText(String.format("Rs. %,.2f", sum.totalRevenue()));
            lblPeriodMaint.setText(String.format("Rs. %,.2f", sum.totalMaintenanceCost()));
            lblNetOperating.setText(String.format("Rs. %,.2f", sum.totalRevenue() - sum.totalMaintenanceCost()));

            tblReport.setItems(FXCollections.observableArrayList(
                    reportService.loadPreviewRows(reportType, from, to)
            ));
        } catch (SQLException e) {
            AlertUtil.error("Database Error", "Unable to load report preview: " + e.getMessage());
        }
    }
}
