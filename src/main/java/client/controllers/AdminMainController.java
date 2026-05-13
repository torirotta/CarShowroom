package client.controllers;

import client.network.ClientSocket;
import client.utils.AlertUtil;
import enums.Operation;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.*;
import network.Request;
import network.Response;

import java.io.IOException;
import java.util.List;

public class AdminMainController {

    // ─── Вкладка 1: Заявки на покупку ───────────────────────────────────────
    @FXML private TableView<Vehicle> orderTable;
    @FXML private TableColumn<Vehicle, Integer> orderIdCol;
    @FXML private TableColumn<Vehicle, String>  orderBrandCol;
    @FXML private TableColumn<Vehicle, String>  orderModelCol;
    @FXML private TableColumn<Vehicle, Double>  orderPriceCol;
    @FXML private TableColumn<Vehicle, String>  orderVinCol;

    // ─── Вкладка 2: Все автомобили ───────────────────────────────────────────
    @FXML private TableView<Vehicle> allVehicleTable;
    @FXML private TableColumn<Vehicle, Integer> avIdCol;
    @FXML private TableColumn<Vehicle, String>  avBrandCol;
    @FXML private TableColumn<Vehicle, String>  avModelCol;
    @FXML private TableColumn<Vehicle, Double>  avPriceCol;
    @FXML private TableColumn<Vehicle, String>  avStatusCol;
    @FXML private TableColumn<Vehicle, String>  avTypeCol;

    // ─── Вкладка 3: Менеджеры ────────────────────────────────────────────────
    @FXML private TableView<User> managerTable;
    @FXML private TableColumn<User, Integer> mgrIdCol;
    @FXML private TableColumn<User, String>  mgrLoginCol;
    @FXML private TextField mgrLoginInput;
    @FXML private PasswordField mgrPasswordInput;

    // ─── Вкладка 4: Все заказы ───────────────────────────────────────────────
    @FXML private TableView<OrderInfo> allOrdersTable;
    @FXML private TableColumn<OrderInfo, Integer> aoIdCol;
    @FXML private TableColumn<OrderInfo, String>  aoBrandCol;
    @FXML private TableColumn<OrderInfo, String>  aoModelCol;
    @FXML private TableColumn<OrderInfo, Integer> aoCustomerCol;
    @FXML private TableColumn<OrderInfo, Double>  aoPriceCol;
    @FXML private TableColumn<OrderInfo, String>  aoDateCol;

    // ─── Вкладка 5: Статистика ───────────────────────────────────────────────
    @FXML private Label profitLabel;
    @FXML private Label onlineLabel;

    @FXML
    public void initialize() {
        // Вкладка 1: Заявки
        orderIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        orderBrandCol.setCellValueFactory(new PropertyValueFactory<>("brand"));
        orderModelCol.setCellValueFactory(new PropertyValueFactory<>("model"));
        orderPriceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        if (orderVinCol != null) orderVinCol.setCellValueFactory(new PropertyValueFactory<>("vin"));

        // Вкладка 2: Автомобили
        avIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        avBrandCol.setCellValueFactory(new PropertyValueFactory<>("brand"));
        avModelCol.setCellValueFactory(new PropertyValueFactory<>("model"));
        avPriceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        avStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        avTypeCol.setCellValueFactory(new PropertyValueFactory<>("vehicleType"));

        // Вкладка 3: Менеджеры
        mgrIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        mgrLoginCol.setCellValueFactory(new PropertyValueFactory<>("login"));

        // Вкладка 4: Все заказы
        aoIdCol.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        aoBrandCol.setCellValueFactory(new PropertyValueFactory<>("brand"));
        aoModelCol.setCellValueFactory(new PropertyValueFactory<>("vehicleModel"));
        aoCustomerCol.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        aoPriceCol.setCellValueFactory(new PropertyValueFactory<>("finalPrice"));
        aoDateCol.setCellValueFactory(new PropertyValueFactory<>("orderDate"));

        loadReservedData();
        loadAllVehicles();
        loadManagers();
        loadAllOrders();
    }

    // ═══════════════ ВКЛАДКА 1: ЗАЯВКИ ════════════════════════════════
    private void loadReservedData() {
        Request request = new Request(Operation.GET_RESERVED_VEHICLES, null);
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            List<Vehicle> list = (List<Vehicle>) response.getData();
            orderTable.setItems(FXCollections.observableArrayList(list));
        }
    }

    @FXML
    void onApproveOrder() {
        Vehicle selected = orderTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Выбор", "Выберите автомобиль из списка заявок.");
            return;
        }
        User manager = ClientSocket.getInstance().getUser();
        Request request = new Request(Operation.APPROVE_ORDER, selected.getId(), manager);
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            AlertUtil.showInfo("Успех", "Продажа подтверждена! Автомобиль помечен как проданный.");
            loadReservedData();
            loadAllVehicles();
        } else {
            AlertUtil.showError("Ошибка", response.getMessage());
        }
    }

    @FXML
    void onRejectOrder() {
        Vehicle selected = orderTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Выбор", "Выберите автомобиль из списка заявок.");
            return;
        }
        Request request = new Request(Operation.REJECT_ORDER, selected.getId());
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            AlertUtil.showInfo("Отклонено", "Заявка отклонена. Автомобиль возвращен в каталог.");
            loadReservedData();
            loadAllVehicles();
        } else {
            AlertUtil.showError("Ошибка", response.getMessage());
        }
    }

    // ═══════════════ ВКЛАДКА 2: ВСЕ АВТОМОБИЛИ ════════════════════════
    private void loadAllVehicles() {
        User admin = ClientSocket.getInstance().getUser();
        Request request = new Request(Operation.GET_ALL_VEHICLES, null, admin);
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            List<Vehicle> list = (List<Vehicle>) response.getData();
            allVehicleTable.setItems(FXCollections.observableArrayList(list));
        }
    }

    @FXML
    void onAddVehicleAdmin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/add-vehicle-view.fxml"));
            Parent root = loader.load();
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("Добавить автомобиль");
            dialog.setResizable(false);
            dialog.setScene(new Scene(root));
            dialog.showAndWait();
            loadAllVehicles();
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Ошибка", "Не удалось открыть форму добавления.");
        }
    }

    @FXML
    void onDeleteVehicleAdmin() {
        Vehicle selected = allVehicleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Выбор", "Выберите автомобиль для удаления.");
            return;
        }
        Request request = new Request(Operation.DELETE_VEHICLE, selected.getId());
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            AlertUtil.showInfo("Успех", "Автомобиль удален из системы.");
            loadAllVehicles();
        } else {
            AlertUtil.showError("Ошибка", response.getMessage());
        }
    }

    // ═══════════════ ВКЛАДКА 3: МЕНЕДЖЕРЫ ════════════════════════════
    private void loadManagers() {
        Request request = new Request(Operation.GET_ALL_MANAGERS, null);
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            List<User> list = (List<User>) response.getData();
            managerTable.setItems(FXCollections.observableArrayList(list));
        }
    }

    @FXML
    void onAddManager() {
        String login = mgrLoginInput.getText().trim();
        String password = mgrPasswordInput.getText().trim();
        if (login.isEmpty() || password.isEmpty()) {
            AlertUtil.showError("Ввод", "Заполните логин и пароль нового менеджера.");
            return;
        }
        Manager newManager = new Manager(0, login, password);
        Request request = new Request(Operation.ADD_MANAGER, newManager);
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            AlertUtil.showInfo("Успех", "Менеджер " + login + " добавлен в систему.");
            mgrLoginInput.clear();
            mgrPasswordInput.clear();
            loadManagers();
        } else {
            AlertUtil.showError("Ошибка", response.getMessage());
        }
    }

    @FXML
    void onDeleteManager() {
        User selected = managerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Выбор", "Выберите менеджера для удаления.");
            return;
        }
        Request request = new Request(Operation.DELETE_USER, selected.getId());
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            AlertUtil.showInfo("Успех", "Менеджер удален из системы.");
            loadManagers();
        } else {
            AlertUtil.showError("Ошибка", response.getMessage());
        }
    }

    // ═══════════════ ВКЛАДКА 4: ВСЕ ЗАКАЗЫ ═══════════════════════════
    private void loadAllOrders() {
        Request request = new Request(Operation.GET_ALL_ORDERS, null);
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            List<OrderInfo> list = (List<OrderInfo>) response.getData();
            allOrdersTable.setItems(FXCollections.observableArrayList(list));
        }
    }

    @FXML
    void onRefreshOrders() {
        loadAllOrders();
    }

    // ═══════════════ ВКЛАДКА 5: СТАТИСТИКА ════════════════════════════
    @FXML
    void onRefreshStats() {
        Request profitReq = new Request(Operation.GET_TOTAL_PROFIT, null);
        Response profitResp = ClientSocket.getInstance().sendRequest(profitReq);
        if (profitResp.isSuccess() && profitLabel != null) {
            double profit = (double) profitResp.getData();
            profitLabel.setText(String.format("Общая прибыль: %.2f руб.", profit));
        }
    }
}
