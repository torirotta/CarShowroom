package client.controllers;

import client.network.ClientSocket;
import client.utils.AlertUtil;
import client.utils.Loader;
import client.enums.StagePath;
import enums.Operation;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.ClientUser;
import model.Customer;
import network.Request;
import network.Response;

public class RegisterController {
    @FXML private TextField firstNameField, lastNameField, phoneField, loginField;
    @FXML private PasswordField passwordField;

    @FXML
    void onRegisterClick() {
        // 1. Создаем анкету клиента
        Customer customer = new Customer(0, firstNameField.getText(),
                lastNameField.getText(), phoneField.getText());

        // 2. Создаем аккаунт пользователя
        ClientUser user = new ClientUser(0, loginField.getText(), passwordField.getText());

        // 3. Кладем всё в один "конверт"
        network.RegistrationData regData = new network.RegistrationData(customer, user);

        // 4. Отправляем ОДИН запрос
        Request request = new Request(Operation.REGISTER, regData);
        Response response = ClientSocket.getInstance().sendRequest(request);

        if (response.isSuccess()) {
            AlertUtil.showInfo("Успех", "Аккаунт создан!");
            onBackClick();
        } else {
            AlertUtil.showError("Ошибка", response.getMessage());
        }
    }

    @FXML
    void onBackClick() {
        Stage stage = (Stage) loginField.getScene().getWindow(); // loginField или любое другое поле из этого окна
        client.utils.Loader.loadScene(stage, client.enums.StagePath.LOGIN);
    }
}