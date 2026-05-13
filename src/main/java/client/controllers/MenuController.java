package client.controllers;

import client.enums.StagePath;
import client.network.ClientSocket;
import client.utils.AlertUtil;
import client.utils.Loader;
import enums.Operation;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import model.User;
import network.Request;
import network.Response;

import java.io.IOException;

public class MenuController {

    @FXML private AnchorPane contentArea;
    @FXML private Button adminBtn;
    @FXML private Button ordersBtn;
    @FXML private Button profileBtn;
    @FXML private Button managerBtn;
    @FXML private Label userInfoLabel;

    @FXML
    public void initialize() {
        User currentUser = ClientSocket.getInstance().getUser();
        String role = currentUser.getRoleName();

        // Показываем имя пользователя в шапке
        if (userInfoLabel != null) {
            userInfoLabel.setText(currentUser.getLogin() + "  [" + role + "]");
        }

        // Скрываем все ролевые кнопки
        setVisible(adminBtn, false);
        setVisible(ordersBtn, false);
        setVisible(profileBtn, false);
        setVisible(managerBtn, false);

        // Показываем нужные кнопки по роли
        switch (role) {
            case "ADMIN" -> {
                setVisible(adminBtn, true);
                setVisible(profileBtn, true);
            }
            case "MANAGER" -> {
                setVisible(managerBtn, true);
                setVisible(profileBtn, true);
            }
            case "CUSTOMER_USER" -> {
                setVisible(ordersBtn, true);
                setVisible(profileBtn, true);
                fetchCustomerData(currentUser.getId());
            }
            // GUEST — только каталог, все кнопки скрыты
        }

        // По умолчанию открываем каталог
        loadContent("/view/catalog-view.fxml");
    }

    private void setVisible(Button btn, boolean visible) {
        if (btn != null) {
            btn.setVisible(visible);
            btn.setManaged(visible);
        }
    }

    // Загружаем данные покупателя из БД после логина
    private void fetchCustomerData(int userId) {
        Request request = new Request(Operation.GET_CUSTOMER_BY_USER_ID, userId);
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            model.Customer customer = (model.Customer) response.getData();
            ClientSocket.getInstance().setCustomer(customer);
        }
    }

    @FXML
    void onCatalogClick() {
        loadContent("/view/catalog-view.fxml");
    }

    @FXML
    void onOrdersClick() {
        loadContent("/view/my-orders-view.fxml");
    }

    @FXML
    void onProfileClick() {
        loadContent("/view/profile-view.fxml");
    }

    @FXML
    void onManagerClick() {
        loadContent("/view/manager-view.fxml");
    }

    @FXML
    void onAdminClick() {
        loadContent("/view/admin-main-view.fxml");
    }

    @FXML
    void onExitClick() {
        // Сбрасываем данные сессии
        ClientSocket.getInstance().setUser(null);
        ClientSocket.getInstance().setCustomer(null);
        Stage stage = (Stage) contentArea.getScene().getWindow();
        Loader.loadScene(stage, StagePath.LOGIN);
    }

    // Универсальная загрузка контента в центральную область
    private void loadContent(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node node = loader.load();
            contentArea.getChildren().clear();
            contentArea.getChildren().add(node);
            AnchorPane.setTopAnchor(node, 0.0);
            AnchorPane.setBottomAnchor(node, 0.0);
            AnchorPane.setLeftAnchor(node, 0.0);
            AnchorPane.setRightAnchor(node, 0.0);
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Ошибка навигации", "Не удалось загрузить страницу.");
        }
    }
}
