package lk.ijse.vidanage_transport.controller;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import lk.ijse.vidanage_transport.VidanageTransportApp;
import lk.ijse.vidanage_transport.service.DashboardService;
import lk.ijse.vidanage_transport.util.SessionContext;

public class DashboardController implements Initializable {

    @FXML private BorderPane mainBorder;
    @FXML private AnchorPane mainPane;
    @FXML private HBox chartContainer;
    @FXML private Label lblCurrentUser;
    @FXML private Label lblUserRole;
    @FXML private Label lblDate;

    @FXML private Label lblTotalRevenue;
    @FXML private Label lblFleetStatus;
    @FXML private Label lblActiveBookings;
    @FXML private Label lblAlertCount;

    @FXML private Label lblRecentBooking;
    @FXML private Label lblRecentPayment;
    @FXML private Label lblRecentHire;
    @FXML private Label lblRecentCustomer;

    @FXML private Button btnDashboard;
    @FXML private Button btnVehicles;
    @FXML private Button btnDrivers;
    @FXML private Button btnCustomers;
    @FXML private Button btnBookings;
    @FXML private Button btnHires;
    @FXML private Button btnPayments;
    @FXML private Button btnMaintenance;
    @FXML private Button btnReports;
    @FXML private Button btnUserManagement;
    @FXML private Button btnSettings;
    @FXML private Button btnBackupRestore;
    @FXML private Button btnLogout;

    private static final String ACTIVE_COLOR_STYLE =
            "-fx-background-color: #32B84A; -fx-background-radius: 8; -fx-font-weight: bold;";
    private static final String INACTIVE_COLOR_STYLE =
            "-fx-background-color: transparent; -fx-background-radius: 0; -fx-font-weight: normal;";

    private final DashboardService dashboardService = new DashboardService();
    private List<Node> dashboardNodes;
    private List<Button> navButtons;
    private final Map<Button, String> defaultStyles = new HashMap<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy")));
        dashboardNodes = new ArrayList<>(mainPane.getChildren());

        navButtons = List.of(
                btnDashboard, btnVehicles, btnDrivers, btnCustomers,
                btnBookings, btnHires, btnPayments, btnMaintenance,
                btnReports, btnUserManagement, btnSettings, btnBackupRestore
        );

        for (Button btn : navButtons) {
            if (btn != null) {
                defaultStyles.put(btn, stripColorStyle(btn.getStyle()));
            }
        }

        setActiveButton(btnDashboard);
        loadDashboardSummary();
    }

    public void setUserDetails(String fullName, String role) {
        lblCurrentUser.setText(fullName);
        lblUserRole.setText(role.toUpperCase());

        boolean isOwner = "OWNER".equalsIgnoreCase(role);
        setButtonVisibility(btnReports, isOwner);
        setButtonVisibility(btnUserManagement, isOwner);
        setButtonVisibility(btnSettings, isOwner);
        setButtonVisibility(btnBackupRestore, isOwner);
    }

    public void loadDashboardSummary() {
        try {
            DashboardService.DashboardSummary s = dashboardService.loadSummary();
            lblTotalRevenue.setText(String.format("Rs. %,.2f", s.totalRevenue()));
            lblFleetStatus.setText(s.availableVehicles() + " / " + s.activeVehicles());
            lblActiveBookings.setText(String.valueOf(s.activeBookings()));
            lblAlertCount.setText(String.valueOf(s.alertCount()));

            lblRecentBooking.setText(s.latestBooking());
            lblRecentPayment.setText(s.latestPayment());
            lblRecentHire.setText(s.latestHire());
            lblRecentCustomer.setText(s.latestCustomer());

            renderMonthlyChart(s.monthlyRevenue());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void renderMonthlyChart(Map<YearMonth, Double> monthTotals) {
        double maxVal = 0;
        for (double val : monthTotals.values()) {
            if (val > maxVal) maxVal = val;
        }

        chartContainer.getChildren().clear();
        DateTimeFormatter monthFmt = DateTimeFormatter.ofPattern("MMM");

        for (Map.Entry<YearMonth, Double> entry : monthTotals.entrySet()) {
            double val = entry.getValue();
            double barHeight = (maxVal > 0) ? Math.max(14.0, (val / maxVal) * 145.0) : 14.0;

            String barColor;
            if (maxVal > 0 && val == maxVal) {
                barColor = "#159447";
            } else if (val > 0) {
                barColor = "#55BF7A";
            } else {
                barColor = "#B9E6C9";
            }

            Region bar = new Region();
            bar.setPrefWidth(48);
            bar.setPrefHeight(barHeight);
            bar.setMaxHeight(barHeight);
            bar.setStyle("-fx-background-color: " + barColor + "; -fx-background-radius: 6;");

            Tooltip.install(bar, new Tooltip(entry.getKey().format(monthFmt) + ": Rs. " + String.format("%,.2f", val)));

            Region spacer = new Region();
            VBox.setVgrow(spacer, Priority.ALWAYS);

            Label monthLbl = new Label(entry.getKey().format(monthFmt));
            monthLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #4a5568;");

            VBox col = new VBox(5, spacer, bar, monthLbl);
            col.setAlignment(Pos.BOTTOM_CENTER);
            chartContainer.getChildren().add(col);
        }
    }

    private void setButtonVisibility(Button button, boolean visible) {
        if (button != null) {
            button.setVisible(visible);
            button.setManaged(visible);
        }
    }

    private void setActiveButton(Button active) {
        for (Button btn : navButtons) {
            if (btn != null) {
                String base = defaultStyles.get(btn);
                btn.setStyle(base + (btn == active ? ACTIVE_COLOR_STYLE : INACTIVE_COLOR_STYLE));
            }
        }
    }

    private String stripColorStyle(String style) {
        if (style == null) return "";
        StringBuilder kept = new StringBuilder();
        for (String part : style.split(";")) {
            String p = part.trim();
            if (p.isEmpty()) continue;
            if (p.startsWith("-fx-background-color")
                    || p.startsWith("-fx-background-radius")
                    || p.startsWith("-fx-font-weight")) {
                continue;
            }
            kept.append(p).append("; ");
        }
        return kept.toString();
    }

    private void loadView(String fxmlName, Button activeBtn) throws IOException {
        Parent view = VidanageTransportApp.loadFxml(fxmlName);
        AnchorPane.setTopAnchor(view, 0.0);
        AnchorPane.setBottomAnchor(view, 0.0);
        AnchorPane.setRightAnchor(view, 0.0);
        AnchorPane.setLeftAnchor(view, 0.0);
        mainPane.getChildren().setAll(view);
        setActiveButton(activeBtn);
    }

    @FXML
    void openDashboard(ActionEvent event) {
        mainPane.getChildren().setAll(dashboardNodes);
        setActiveButton(btnDashboard);
        loadDashboardSummary();
    }

    @FXML void openVehicles(ActionEvent event) throws IOException { loadView("Vehicle", btnVehicles); }
    @FXML void openDrivers(ActionEvent event) throws IOException { loadView("Driver", btnDrivers); }
    @FXML void openCustomers(ActionEvent event) throws IOException { loadView("Customer", btnCustomers); }
    @FXML void openBookings(ActionEvent event) throws IOException { loadView("Booking", btnBookings); }
    @FXML void openHires(ActionEvent event) throws IOException { loadView("Hire", btnHires); }
    @FXML void openPayments(ActionEvent event) throws IOException { loadView("Payment", btnPayments); }
    @FXML void openMaintenance(ActionEvent event) throws IOException { loadView("Maintenance", btnMaintenance); }
    @FXML void openReports(ActionEvent event) throws IOException { loadView("Report", btnReports); }
    @FXML void openUserManagement(ActionEvent event) throws IOException { loadView("UserManagement", btnUserManagement); }
    @FXML void openSettings(ActionEvent event) throws IOException { loadView("Settings", btnSettings); }
    @FXML void openBackupRestore(ActionEvent event) throws IOException { loadView("BackupRestore", btnBackupRestore); }

    @FXML
    void logout(ActionEvent event) throws IOException {
        SessionContext.clear();
        Parent login = VidanageTransportApp.loadFxml("Login");
        Stage stage = (Stage) btnLogout.getScene().getWindow();
        Scene scene = new Scene(login, 1080, 680);
        VidanageTransportApp.applyGlobalStyle(scene);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }
}
