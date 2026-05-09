package client.controllers;

import client.enums.StagePath;
import client.network.ClientSocket;
import client.utils.Loader;
import javafx.fxml.FXML;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML
    private TextField loginField;

    @FXML
    private PasswordField passwordField;
    @FXML
    private Hyperlink registerLink;
    @FXML
    private Hyperlink guestLink;
    @FXML
    void onLoginClick() {
        String login = loginField.getText();
        String password = passwordField.getText();

        // Упаковка данных в AuthData
        network.AuthData authData = new network.AuthData(login, password);
        // Создание запроса к серверу с операцией LOGIN
        network.Request request = new network.Request(enums.Operation.LOGIN, authData);
        // Отправка через сокет
        network.Response response = client.network.ClientSocket.getInstance().sendRequest(request);
        // Проверка ответа
        if (response.isSuccess()) {
            // 1. Запоминаем, кто вошел (пришел от сервера в поле data)
            ClientSocket.getInstance().setUser((model.User) response.getData());

            // 2. Получаем текущее окно и меняем сцену
            Stage currentStage = (Stage) loginField.getScene().getWindow();
            Loader.loadScene(currentStage, StagePath.MENU);
        }
        else {
            // AlertUtil, чтобы показать ошибку пользователю
            client.utils.AlertUtil.showError("Ошибка входа", response.getMessage());
        }
    }
    @FXML
    void onRegisterLinkClick() {
        Stage stage = (Stage) registerLink.getScene().getWindow();
        client.utils.Loader.loadScene(stage, client.enums.StagePath.REGISTER);
    }
    @FXML
    void onGuestClick() {
        // Создаем виртуального гостя
        model.Guest guest = new model.Guest();
        client.network.ClientSocket.getInstance().setUser(guest);

        // Переходим в меню
        Stage stage = (Stage) loginField.getScene().getWindow();
        client.utils.Loader.loadScene(stage, client.enums.StagePath.MENU);
    }
}