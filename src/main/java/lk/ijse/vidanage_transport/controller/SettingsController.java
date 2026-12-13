package lk.ijse.vidanage_transport.controller;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import lk.ijse.vidanage_transport.model.CompanySettings;
import lk.ijse.vidanage_transport.service.AuthService;
import lk.ijse.vidanage_transport.service.SettingsService;
import lk.ijse.vidanage_transport.util.AlertUtil;
import lk.ijse.vidanage_transport.util.SessionContext;

public class SettingsController implements Initializable {

    @FXML private Label lblUserName;
    @FXML private Label lblUserRole;
    @FXML private Label lblDate;

    @FXML private TextField txtCompanyName;
    @FXML private TextField txtContact;
    @FXML private TextField txtAddress;
    @FXML private TextField txtBrTaxNo;
    @FXML private TextField txtFooter;

    @FXML private HBox toggleAutoPrint;
    @FXML private HBox toggleExpiryAlerts;
    @FXML private Spinner<Integer> spnAlertDays;
    @FXML private ComboBox<String> cmbCurrency;

    @FXML private TextField txtCurrentUsername;
    @FXML private PasswordField txtOldPassword;
    @FXML private PasswordField txtNewPassword;
    @FXML private PasswordField txtConfirmPassword;

    private final SettingsService settingsService = new SettingsService();
    private final AuthService authService = new AuthService();

    private boolean isAutoPrintOn = true;
    private boolean isExpiryAlertsOn = true;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblUserName.setText(SessionContext.getFullName());
        lblUserRole.setText(SessionContext.getRole());
        lblDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy")));
        txtCurrentUsername.setText(SessionContext.getUsername());

        spnAlertDays.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 365, 30));
        cmbCurrency.setItems(FXCollections.observableArrayList("Rs.", "LKR", "USD ($)"));
        cmbCurrency.getSelectionModel().selectFirst();

        loadSettings();
    }

    private void loadSettings() {
        try {
            CompanySettings s = settingsService.getSettings();
            if (s != null) {
                txtCompanyName.setText(s.getCompanyName());
                txtContact.setText(s.getContact());
                txtAddress.setText(s.getAddress());
                txtBrTaxNo.setText(s.getBrTaxNo() == null ? "" : s.getBrTaxNo());
                txtFooter.setText(s.getInvoiceFooter());
                spnAlertDays.getValueFactory().setValue(s.getAlertDaysBefore());
                cmbCurrency.setValue(s.getCurrency());
                isAutoPrintOn = s.isAutoPrintInvoice();
                isExpiryAlertsOn = s.isEnableExpiryAlerts();
                updateToggleVisual(toggleAutoPrint, isAutoPrintOn);
                updateToggleVisual(toggleExpiryAlerts, isExpiryAlertsOn);
            }
        } catch (SQLException e) {
            AlertUtil.error("Error", "Unable to load settings: " + e.getMessage());
        }
    }

    private void updateToggleVisual(HBox toggleBox, boolean active) {
        if (active) {
            toggleBox.setAlignment(Pos.CENTER_RIGHT);
            toggleBox.setStyle("-fx-background-color: #064E2B; -fx-background-radius: 12; -fx-cursor: hand;");
        } else {
            toggleBox.setAlignment(Pos.CENTER_LEFT);
            toggleBox.setStyle("-fx-background-color: #CBD5E1; -fx-background-radius: 12; -fx-cursor: hand;");
        }
    }

    @FXML
    void clickToggleAutoPrint(MouseEvent event) {
        isAutoPrintOn = !isAutoPrintOn;
        updateToggleVisual(toggleAutoPrint, isAutoPrintOn);
    }

    @FXML
    void clickToggleExpiryAlerts(MouseEvent event) {
        isExpiryAlertsOn = !isExpiryAlertsOn;
        updateToggleVisual(toggleExpiryAlerts, isExpiryAlertsOn);
    }

    @FXML
    void clickSaveCompanySettings(ActionEvent event) {
        try {
            CompanySettings s = new CompanySettings();
            s.setCompanyName(txtCompanyName.getText().trim());
            s.setContact(txtContact.getText().trim());
            s.setAddress(txtAddress.getText().trim());
            s.setBrTaxNo(txtBrTaxNo.getText().trim());
            s.setInvoiceFooter(txtFooter.getText().trim());
            s.setCurrency(cmbCurrency.getValue());
            s.setAlertDaysBefore(spnAlertDays.getValue());
            s.setAutoPrintInvoice(isAutoPrintOn);
            s.setEnableExpiryAlerts(isExpiryAlertsOn);

            if (settingsService.saveSettings(s)) {
                AlertUtil.info("Saved", "Company & alert settings updated successfully!");
            }
        } catch (Exception e) {
            AlertUtil.warn("Settings Error", e.getMessage());
        }
    }

    @FXML
    void clickUpdatePassword(ActionEvent event) {
        String oldPass = txtOldPassword.getText().trim();
        String newPass = txtNewPassword.getText().trim();
        String confirmPass = txtConfirmPassword.getText().trim();

        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            AlertUtil.warn("Validation", "Please fill all password fields.");
            return;
        }
        if (!newPass.equals(confirmPass)) {
            AlertUtil.warn("Validation", "New password and Confirm password do not match.");
            return;
        }
        try {
            authService.changeOwnPassword(SessionContext.getUserId(), SessionContext.getUsername(), oldPass, newPass);
            AlertUtil.info("Success", "Password updated successfully!");
            txtOldPassword.clear();
            txtNewPassword.clear();
            txtConfirmPassword.clear();
        } catch (Exception e) {
            AlertUtil.warn("Password Update Failed", e.getMessage());
        }
    }
}
