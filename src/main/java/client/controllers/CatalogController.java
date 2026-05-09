package client.controllers;

import client.network.ClientSocket;
import client.utils.AlertUtil;
import enums.Operation;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import model.User;
import model.Vehicle;
import network.Request;
import network.Response;

import java.util.List;

public class CatalogController {

    @FXML private TableView<Vehicle> vehicleTable;
    @FXML private TableColumn<Vehicle, Integer> idColumn;
    @FXML private TableColumn<Vehicle, String> brandColumn;
    @FXML private TableColumn<Vehicle, String> modelColumn;
    @FXML private TableColumn<Vehicle, Double> priceColumn;
    @FXML private TableColumn<Vehicle, String> typeColumn;

    @FXML private Button buyBtn;
    @FXML private Button deleteBtn;
    @FXML private TextField searchField; // Добавь это поле в начало класса

    @FXML
    void onSearchClick() {
        String filter = searchField.getText().trim();
        if (filter.isEmpty()) {
            loadData(); // Если поле пустое, просто загружаем всё
            return;
        }

        // Отправляем запрос с фильтром (наш пункт №4)
        Request request = new Request(Operation.GET_VEHICLE_BY_FILTER, filter);
        Response response = ClientSocket.getInstance().sendRequest(request);

        if (response.isSuccess()) {
            List<Vehicle> vehicles = (List<Vehicle>) response.getData();
            ObservableList<Vehicle> data = FXCollections.observableArrayList(vehicles);
            vehicleTable.setItems(data);
            System.out.println("Найдено машин по фильтру: " + vehicles.size());
        } else {
            AlertUtil.showError("Поиск", "Ничего не найдено или ошибка сервера.");
        }
    }

    @FXML
    public void initialize() {
        // Настройка колонок
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        brandColumn.setCellValueFactory(new PropertyValueFactory<>("brand"));
        modelColumn.setCellValueFactory(new PropertyValueFactory<>("model"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("vehicleType"));

        // ПРОВЕРКА ПРАВ: Скрываем кнопку удаления, если не Админ
        model.User user = ClientSocket.getInstance().getUser();
        if (!"ADMIN".equals(user.getRoleName())) {
            deleteBtn.setVisible(false);
            deleteBtn.setManaged(false);
        }

        loadData();
    }
    @FXML
    private void loadData() {
        User currentUser = ClientSocket.getInstance().getUser();
        Request request = new Request(Operation.GET_ALL_VEHICLES, null);
        request.setAdditionalData(currentUser); // "Подкладываем" юзера в запрос
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            List<Vehicle> vehicles = (List<Vehicle>) response.getData();
            ObservableList<Vehicle> data = FXCollections.observableArrayList(vehicles);
            vehicleTable.setItems(data);
        }
    }

    @FXML
    void onBuyClick() {
        model.User currentUser = ClientSocket.getInstance().getUser();

        // Проверка на гостя
        if (currentUser instanceof model.Guest || "GUEST".equals(currentUser.getRoleName())) {
            client.utils.AlertUtil.showInfo("Авторизация", "Только зарегистрированные пользователи могут совершать покупки. Пожалуйста, войдите в аккаунт.");

            // Опционально: можно сразу выкинуть его на окно входа
            // Stage stage = (Stage) vehicleTable.getScene().getWindow();
            // client.utils.Loader.loadScene(stage, client.enums.StagePath.LOGIN);
            return;
        }

        // Если не гость — проверяем, выбрана ли машина
        Vehicle selected = vehicleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            client.utils.AlertUtil.showError("Выбор не сделан", "Пожалуйста, выберите автомобиль.");
            return;
        }

        // Логика покупки для Клиента
        client.utils.AlertUtil.showInfo("Успех", "Вы оформили заявку на: " + selected.getBrand());
    }

    @FXML
    void onDeleteClick() {
        Vehicle selected = vehicleTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Request request = new Request(Operation.DELETE_VEHICLE, selected.getId());
            Response response = ClientSocket.getInstance().sendRequest(request);
            if (response.isSuccess()) {
                AlertUtil.showInfo("Успех", "Автомобиль удален.");
                loadData();
            }
        }
    }
}