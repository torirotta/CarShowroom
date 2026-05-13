package client.controllers;

import client.network.ClientSocket;
import client.utils.AlertUtil;
import enums.Operation;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import model.Customer;
import model.User;
import network.Request;
import network.Response;
import network.UpdateProfileData;

public class ProfileController {

    @FXML private Label fullNameLabel;
    @FXML private Label loginLabel;
    @FXML private TextField phoneField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;

    @FXML
    public void initialize() {
        User user = ClientSocket.getInstance().getUser();
        Customer customer = ClientSocket.getInstance().getCustomer();

        if (loginLabel != null) loginLabel.setText(user.getLogin());

        if (customer != null) {
            if (fullNameLabel != null) fullNameLabel.setText(customer.getFullName());
            if (phoneField != null) phoneField.setText(customer.getPhone());
        } else {
            // Для менеджера/администратора показываем только логин
            if (fullNameLabel != null) fullNameLabel.setText(user.getRoleName());
        }
    }

    @FXML
    void onSaveClick() {
        User user = ClientSocket.getInstance().getUser();
        Customer customer = ClientSocket.getInstance().getCustomer();

        String newPhone = phoneField != null ? phoneField.getText().trim() : "";
        String newPass = newPasswordField != null ? newPasswordField.getText().trim() : "";
        String confirmPass = confirmPasswordField != null ? confirmPasswordField.getText().trim() : "";

        // Проверка совпадения паролей (если новый пароль введён)
        if (!newPass.isEmpty() && !newPass.equals(confirmPass)) {
            AlertUtil.showError("Ошибка", "Новые пароли не совпадают!");
            return;
        }

        int customerId = (customer != null) ? customer.getId() : 0;
        UpdateProfileData data = new UpdateProfileData(customerId, user.getId(), newPhone, newPass);

        Request request = new Request(Operation.UPDATE_USER_PROFILE, data);
        Response response = ClientSocket.getInstance().sendRequest(request);

        if (response.isSuccess()) {
            // Обновляем локальные данные
            if (customer != null && !newPhone.isEmpty()) {
                customer.SetPhone(newPhone);
            }
            AlertUtil.showInfo("Успех", "Профиль успешно обновлен!");
            // Очищаем поля паролей
            if (newPasswordField != null) newPasswordField.clear();
            if (confirmPasswordField != null) confirmPasswordField.clear();
        } else {
            AlertUtil.showError("Ошибка", response.getMessage());
        }
    }
}
