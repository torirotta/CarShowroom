package client.controllers;

import client.network.ClientSocket;
import client.utils.Loader;
import client.enums.StagePath;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.fxml.FXMLLoader;
import java.io.IOException;

public class MenuController {

    @FXML
    private AnchorPane contentArea; // Это центр нашего BorderPane (fx:id в Scene Builder)

    @FXML
    private Button adminBtn;

    @FXML
    public void initialize() {
        // Получаем текущего пользователя из синглтона
        model.User currentUser = client.network.ClientSocket.getInstance().getUser();

        System.out.println("Меню загружено для: " + currentUser.getLogin() + " (Роль: " + currentUser.getRoleName() + ")");

        // Скрываем админку от обычных смертных
        if (!"ADMIN".equals(currentUser.getRoleName())) {
            adminBtn.setVisible(false); // Кнопка просто исчезнет
            adminBtn.setManaged(false); // И не будет занимать место в списке
        }
    }

    @FXML
    void onExitClick() {
        // Возвращаемся на окно логина
        Stage stage = (Stage) contentArea.getScene().getWindow();
        Loader.loadScene(stage, StagePath.LOGIN);
    }
    @FXML
    void onCatalogClick() {
        System.out.println("Метод onCatalogClick сработал!"); // Проверь это в консоли Run

        try {
            // 1. Загружаем файл таблицы
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/catalog-view.fxml"));
            Node catalogNode = loader.load();

            // 2. Очищаем центральную область и вставляем туда таблицу
            contentArea.getChildren().clear();
            contentArea.getChildren().add(catalogNode);

            // 3. Растягиваем таблицу на всю область
            AnchorPane.setTopAnchor(catalogNode, 0.0);
            AnchorPane.setBottomAnchor(catalogNode, 0.0);
            AnchorPane.setLeftAnchor(catalogNode, 0.0);
            AnchorPane.setRightAnchor(catalogNode, 0.0);

            System.out.println("Каталог успешно отображен!");
        } catch (IOException e) {
            e.printStackTrace();
            client.utils.AlertUtil.showError("Ошибка", "Не удалось загрузить каталог");
        }
    }
}