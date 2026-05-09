package client;

import client.enums.StagePath;
import client.utils.Loader;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class ClientApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/login-view.fxml"));

        Parent root = loader.load();

        Scene scene = new Scene(root, 400, 500);

        primaryStage.setTitle("StreetDrift - Автосалон");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false); // Чтобы дизайн не ломался при растягивании
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
