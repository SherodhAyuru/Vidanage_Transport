package lk.ijse.vidanage_transport.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import lk.ijse.vidanage_transport.VidanageTransportApp;
import lk.ijse.vidanage_transport.model.User;
import lk.ijse.vidanage_transport.service.AuthService;
import lk.ijse.vidanage_transport.util.AlertUtil;
import lk.ijse.vidanage_transport.util.SessionContext;

public class LoginController implements Initializable {

    @FXML private AnchorPane mainPane;
    @FXML private ImageView bgImage;
    @FXML private ImageView eyeIcon;
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private TextField txtPasswordVisible;
    @FXML private Button btnLogin;
    @FXML private Hyperlink lnkForgotPassword;

    private boolean passwordVisible = false;
    private final AuthService authService = new AuthService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        bgImage.fitWidthProperty().bind(mainPane.widthProperty());
        bgImage.fitHeightProperty().bind(mainPane.heightProperty());
        txtPasswordVisible.textProperty().bindBidirectional(txtPassword.textProperty());
    }

    @FXML
    void togglePassword(MouseEvent event) {
        passwordVisible = !passwordVisible;
        txtPasswordVisible.setVisible(passwordVisible);
        txtPasswordVisible.setManaged(passwordVisible);
        txtPassword.setVisible(!passwordVisible);
        txtPassword.setManaged(!passwordVisible);
        eyeIcon.setOpacity(passwordVisible ? 1.0 : 0.6);

        if (passwordVisible) {
            txtPasswordVisible.requestFocus();
            txtPasswordVisible.positionCaret(txtPasswordVisible.getText().length());
        } else {
            txtPassword.requestFocus();
            txtPassword.positionCaret(txtPassword.getText().length());
        }
    }

    @FXML
    void clickLogin(ActionEvent event) {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        if (username.isEmpty()) {
            AlertUtil.warn("Validation", "Username is required.");
            return;
        }
        if (password.isEmpty()) {
            AlertUtil.warn("Validation", "Password is required.");
            return;
        }

        try {
            User user = authService.login(username, password);
            if (user == null) {
                AlertUtil.error("Login Failed", "Invalid username, password, or inactive account.");
                return;
            }

            SessionContext.setSession(user.getUserId(), user.getUsername(), user.getFullName(), user.getRole());

            FXMLLoader loader = VidanageTransportApp.getLoader("Dashboard");
            Parent dashboard = loader.load();
            DashboardController controller = loader.getController();
            controller.setUserDetails(user.getFullName(), user.getRole());

            Stage stage = (Stage) btnLogin.getScene().getWindow();
            Scene scene = new Scene(dashboard, 1180, 720);
            VidanageTransportApp.applyGlobalStyle(scene);
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.error("Login Error", "Could not connect or authenticate: " + e.getMessage());
        }
    }

    @FXML
    void clickForgotPassword(ActionEvent event) throws IOException {
        FXMLLoader loader = VidanageTransportApp.getLoader("ForgotPassword");
        Parent root = loader.load();
        ForgotPasswordController controller = loader.getController();
        controller.setInitialUsername(txtUsername.getText().trim());

        Stage stage = (Stage) lnkForgotPassword.getScene().getWindow();
        Scene scene = new Scene(root, 1080, 680);
        VidanageTransportApp.applyGlobalStyle(scene);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }
}
