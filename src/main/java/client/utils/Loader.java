package client.utils;

import client.enums.StagePath;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Loader {
    public static void loadScene(Stage stage, StagePath stagePath) {
        try {
            FXMLLoader loader = new FXMLLoader(Loader.class.getResource(stagePath.getPathToFxml()));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setResizable(true);
            stage.sizeToScene();
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Ошибка навигации: не удалось загрузить " + stagePath.getPathToFxml());
        }
    }
}
