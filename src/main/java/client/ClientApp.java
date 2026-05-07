package client;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class ClientApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        Button btn = new Button("Войти в автосалон");

        // Маленький пример "красоты" через код (позже вынесем в CSS)
        btn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; " +
                "-fx-font-size: 16px; -fx-background-radius: 10px; " +
                "-fx-padding: 10 20; -fx-cursor: hand;");

        StackPane root = new StackPane();
        root.getChildren().add(btn);
        root.setStyle("-fx-background-color: #f4f4f4;");

        Scene scene = new Scene(root, 400, 300);

        primaryStage.setTitle("Автосалон 2026");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
