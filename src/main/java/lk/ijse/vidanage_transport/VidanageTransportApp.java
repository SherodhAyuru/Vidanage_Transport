package lk.ijse.vidanage_transport;

import java.io.IOException;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class VidanageTransportApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Parent root = loadFxml("Login");
        Scene scene = new Scene(root, 1080, 680);
        applyGlobalStyle(scene);

        URL logoUrl = VidanageTransportApp.class.getResource("/images/vidanage_logo.png");
        if (logoUrl != null) {
            stage.getIcons().add(new Image(logoUrl.toExternalForm()));
        }

        stage.setTitle("Vidanage Transport — Vehicle Hire & Rental Management System");
        stage.setMinWidth(980);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public static Parent loadFxml(String fxml) throws IOException {
        URL resource = VidanageTransportApp.class.getResource("/views/" + fxml + ".fxml");
        if (resource == null) {
            throw new IOException("FXML view not found: /views/" + fxml + ".fxml");
        }
        return new FXMLLoader(resource).load();
    }

    public static FXMLLoader getLoader(String fxml) {
        return new FXMLLoader(VidanageTransportApp.class.getResource("/views/" + fxml + ".fxml"));
    }

    public static void applyGlobalStyle(Scene scene) {
        URL cssUrl = VidanageTransportApp.class.getResource("/styles/app.css");
        if (cssUrl != null && !scene.getStylesheets().contains(cssUrl.toExternalForm())) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
