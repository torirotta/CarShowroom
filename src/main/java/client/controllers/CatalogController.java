package client.controllers;

import client.network.ClientSocket;
import client.utils.AlertUtil;
import enums.Operation;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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

public class CatalogController {

    @FXML private TableView<Vehicle> vehicleTable;
    @FXML private TableColumn<Vehicle, Integer> idColumn;
    @FXML private TableColumn<Vehicle, String> brandColumn;
    @FXML private TableColumn<Vehicle, String> modelColumn;
    @FXML private TableColumn<Vehicle, Double> priceColumn;
    @FXML private TableColumn<Vehicle, String> typeColumn;
    @FXML private TableColumn<Vehicle, String> statusColumn;
    @FXML private TableColumn<Vehicle, String> vinColumn;

    @FXML private Button buyBtn;
    @FXML private Button deleteBtn;
    @FXML private Button addVehicleBtn;
    @FXML private TextField searchField;

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        brandColumn.setCellValueFactory(new PropertyValueFactory<>("brand"));
        modelColumn.setCellValueFactory(new PropertyValueFactory<>("model"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("vehicleType"));
        if (statusColumn != null) statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        if (vinColumn != null) vinColumn.setCellValueFactory(new PropertyValueFactory<>("vin"));

        User user = ClientSocket.getInstance().getUser();
        String role = user.getRoleName();
        boolean isAdminOrManager = "ADMIN".equals(role) || "MANAGER".equals(role);
        boolean isCustomer = "CUSTOMER_USER".equals(role);
        boolean isAdmin = "ADMIN".equals(role);

        setVisible(buyBtn, isCustomer);
        setVisible(deleteBtn, isAdmin);
        setVisible(addVehicleBtn, isAdminOrManager);

        loadData();
    }

    private void setVisible(Button btn, boolean visible) {
        if (btn != null) {
            btn.setVisible(visible);
            btn.setManaged(visible);
        }
    }

    @FXML
    public void loadData() {
        User currentUser = ClientSocket.getInstance().getUser();
        Request request = new Request(Operation.GET_ALL_VEHICLES, null, currentUser);
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            List<Vehicle> vehicles = (List<Vehicle>) response.getData();
            ObservableList<Vehicle> data = FXCollections.observableArrayList(vehicles);
            vehicleTable.setItems(data);
        } else {
            AlertUtil.showError("Ошибка", "Не удалось загрузить каталог: " + response.getMessage());
        }
    }

    @FXML
    void onSearchClick() {
        String filter = searchField.getText().trim();
        if (filter.isEmpty()) {
            loadData();
            return;
        }
        Request request = new Request(Operation.GET_VEHICLE_BY_FILTER, filter);
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            List<Vehicle> vehicles = (List<Vehicle>) response.getData();
            vehicleTable.setItems(FXCollections.observableArrayList(vehicles));
        } else {
            AlertUtil.showError("Поиск", "Ничего не найдено.");
        }
    }

    // Покупка / резервирование авто покупателем
    @FXML
    void onBuyClick() {
        User currentUser = ClientSocket.getInstance().getUser();
        if (currentUser instanceof Guest || "GUEST".equals(currentUser.getRoleName())) {
            AlertUtil.showInfo("Авторизация", "Только зарегистрированные клиенты могут совершать покупки.");
            return;
        }
        Vehicle selected = vehicleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Выбор не сделан", "Пожалуйста, выберите автомобиль из списка.");
            return;
        }
        if (!"available".equals(selected.getStatus())) {
            AlertUtil.showError("Недоступно", "Этот автомобиль уже зарезервирован или продан.");
            return;
        }
        Customer customer = ClientSocket.getInstance().getCustomer();
        if (customer == null) {
            AlertUtil.showError("Ошибка", "Данные клиента не найдены. Попробуйте выйти и войти заново.");
            return;
        }
        // Создаем заявку (order) — manager_id будет назначен при подтверждении
        Order order = new Order(0, selected.getId(), customer.getId(), 0, selected.getPrice());
        Request request = new Request(Operation.CREATE_ORDER, order);
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            AlertUtil.showInfo("Заявка оформлена!",
                    "Ваша заявка на " + selected.getBrand() + " " + selected.getModel() +
                            " принята. Ожидайте подтверждения менеджера.");
            loadData();
        } else {
            AlertUtil.showError("Ошибка", response.getMessage());
        }
    }

    // Удаление авто (только администратор)
    @FXML
    void onDeleteClick() {
        Vehicle selected = vehicleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Выбор не сделан", "Пожалуйста, выберите автомобиль для удаления.");
            return;
        }
        Request request = new Request(Operation.DELETE_VEHICLE, selected.getId());
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            AlertUtil.showInfo("Успех", "Автомобиль успешно удален из каталога.");
            loadData();
        } else {
            AlertUtil.showError("Ошибка", response.getMessage());
        }
    }

    // Добавление авто (менеджер / администратор)
    @FXML
    void onAddVehicleClick() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/add-vehicle-view.fxml"));
            Parent root = loader.load();
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("Добавить автомобиль");
            dialog.setResizable(false);
            dialog.setScene(new Scene(root));
            dialog.showAndWait();
            loadData(); // Обновляем каталог после закрытия диалога
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Ошибка", "Не удалось открыть форму добавления.");
        }
    }
}
