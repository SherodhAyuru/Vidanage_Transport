package lk.ijse.vidanage_transport.controller;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Properties;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import lk.ijse.vidanage_transport.VidanageTransportApp;
import lk.ijse.vidanage_transport.service.AuthService;
import lk.ijse.vidanage_transport.util.AlertUtil;

public class ForgotPasswordController implements Initializable {

    @FXML private AnchorPane mainPane;
    @FXML private ImageView bgImage;
    @FXML private TextField txtUsername;
    @FXML private Button btnSendOtp;
    @FXML private Label lblOtpStatus;
    @FXML private TextField txtOtp;
    @FXML private Button btnVerifyOtp;
    @FXML private PasswordField txtNewPassword;
    @FXML private PasswordField txtConfirmPassword;
    @FXML private Button btnResetPassword;

    private final AuthService authService = new AuthService();
    private final SecureRandom random = new SecureRandom();
    private String generatedOtp;
    private LocalDateTime otpExpiry;
    private boolean otpVerified = false;
    private String verifiedUsername;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        bgImage.fitWidthProperty().bind(mainPane.widthProperty());
        bgImage.fitHeightProperty().bind(mainPane.heightProperty());
    }

    public void setInitialUsername(String username) {
        if (username != null && !username.isEmpty()) {
            txtUsername.setText(username);
        }
    }

    @FXML
    void clickSendOtp(ActionEvent event) {
        String username = txtUsername.getText().trim();
        if (username.isEmpty()) {
            AlertUtil.warn("Warning", "Please enter your username first.");
            return;
        }

        try {
            if (!authService.existsActiveUsername(username)) {
                AlertUtil.error("Not Found", "Active user not found for username: " + username);
                return;
            }
            String ownerEmail = authService.getOwnerEmail();
            if (ownerEmail == null) {
                AlertUtil.error("Configuration Missing", "Owner email is not configured in Users table.");
                return;
            }

            generatedOtp = String.valueOf(100000 + random.nextInt(900000));
            otpExpiry = LocalDateTime.now().plusMinutes(5);
            otpVerified = false;
            verifiedUsername = username;

            Properties mailProps = loadMailConfig();
            String senderEmail = mailProps.getProperty("mail.smtp.user", "").trim();
            String appPassword = mailProps.getProperty("mail.smtp.password", "").trim();

            if (senderEmail.isEmpty() || appPassword.isEmpty()) {
                AlertUtil.warn("SMTP Not Configured",
                        "Configure mail.smtp.user and mail.smtp.password in src/main/resources/mail.properties to send OTP emails.\n\n"
                        + "Owner email on record: " + maskEmail(ownerEmail));
                return;
            }

            btnSendOtp.setDisable(true);
            lblOtpStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: #168bd0;");
            lblOtpStatus.setText("Sending OTP to owner's email...");

            new Thread(() -> {
                try {
                    sendOtpEmail(senderEmail, appPassword, ownerEmail, username, generatedOtp);
                    Platform.runLater(() -> {
                        btnSendOtp.setDisable(false);
                        btnSendOtp.setText("Resend OTP");
                        txtOtp.setDisable(false);
                        btnVerifyOtp.setDisable(false);
                        lblOtpStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: #1b8a3d; -fx-font-weight: bold;");
                        lblOtpStatus.setText("OTP sent to " + maskEmail(ownerEmail) + " (valid for 5 mins)");
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    Platform.runLater(() -> {
                        btnSendOtp.setDisable(false);
                        lblOtpStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: #B83232;");
                        lblOtpStatus.setText("Failed to send OTP email.");
                        AlertUtil.error("Email Error", "Could not send OTP: " + e.getMessage());
                    });
                }
            }).start();

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    void clickVerifyOtp(ActionEvent event) {
        String enteredOtp = txtOtp.getText().trim();
        if (enteredOtp.isEmpty()) {
            AlertUtil.warn("Warning", "Please enter the OTP.");
            return;
        }
        if (generatedOtp == null || otpExpiry == null) {
            AlertUtil.warn("Warning", "Please request an OTP first.");
            return;
        }
        if (LocalDateTime.now().isAfter(otpExpiry)) {
            AlertUtil.error("Expired", "OTP has expired. Please click Resend OTP.");
            return;
        }
        if (!enteredOtp.equals(generatedOtp)) {
            AlertUtil.error("Invalid OTP", "Incorrect OTP. Please try again.");
            return;
        }

        otpVerified = true;
        txtUsername.setDisable(true);
        btnSendOtp.setDisable(true);
        txtOtp.setDisable(true);
        btnVerifyOtp.setDisable(true);

        txtNewPassword.setDisable(false);
        txtConfirmPassword.setDisable(false);
        btnResetPassword.setDisable(false);

        lblOtpStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: #1b8a3d; -fx-font-weight: bold;");
        lblOtpStatus.setText("OTP Verified! Enter your new password below.");
    }

    @FXML
    void clickResetPassword(ActionEvent event) {
        if (!otpVerified || verifiedUsername == null) {
            AlertUtil.error("Access Denied", "Verify OTP before changing password.");
            return;
        }

        String newPass = txtNewPassword.getText().trim();
        String confirmPass = txtConfirmPassword.getText().trim();
        if (newPass.length() < 4) {
            AlertUtil.warn("Warning", "Password must be at least 4 characters.");
            return;
        }
        if (!newPass.equals(confirmPass)) {
            AlertUtil.warn("Warning", "Passwords do not match.");
            return;
        }

        try {
            if (authService.resetPasswordByUsername(verifiedUsername, newPass)) {
                AlertUtil.info("Success", "Password changed successfully! Please login.");
                goToLogin();
            } else {
                AlertUtil.error("Failed", "Could not update password.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    void clickBackToLogin(ActionEvent event) {
        try {
            goToLogin();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void goToLogin() throws IOException {
        FXMLLoader loader = VidanageTransportApp.getLoader("Login");
        Parent root = loader.load();
        Stage stage = (Stage) mainPane.getScene().getWindow();
        Scene scene = new Scene(root, 1080, 680);
        VidanageTransportApp.applyGlobalStyle(scene);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    private Properties loadMailConfig() {
        Properties props = new Properties();
        try (InputStream in = VidanageTransportApp.class.getResourceAsStream("/mail.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException ignored) {
        }
        return props;
    }

    private void sendOtpEmail(String senderEmail, String appPassword, String toEmail, String username, String otp)
            throws Exception {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(senderEmail, appPassword);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(senderEmail));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
        message.setSubject("Vidanage Transport - Password Reset OTP");
        message.setText("Password reset requested for user: " + username
                + "\n\nYour OTP Code is: " + otp
                + "\n\nThis code expires in 5 minutes.");
        Transport.send(message);
    }

    private String maskEmail(String email) {
        int atIndex = email.indexOf('@');
        if (atIndex <= 2) return email;
        return email.substring(0, 2) + "***" + email.substring(atIndex);
    }
}
