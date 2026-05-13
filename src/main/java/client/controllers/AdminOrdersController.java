package client.controllers;

import client.network.ClientSocket;
import client.utils.AlertUtil;
import enums.Operation;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import model.User;
import model.Vehicle;
import network.Request;
import network.Response;

import java.util.List;

public class AdminOrdersController {
    @FXML private TableView<Vehicle> orderTable;
    @FXML private TableColumn<Vehicle, Integer> idCol;
    @FXML private TableColumn<Vehicle, String>  brandCol;
    @FXML private TableColumn<Vehicle, String>  modelCol;
    @FXML private TableColumn<Vehicle, Double>  priceCol;

    @FXML
    public void initialize() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        brandCol.setCellValueFactory(new PropertyValueFactory<>("brand"));
        modelCol.setCellValueFactory(new PropertyValueFactory<>("model"));
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        loadReservedData();
    }

    private void loadReservedData() {
        Request request = new Request(Operation.GET_RESERVED_VEHICLES, null);
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            List<Vehicle> list = (List<Vehicle>) response.getData();
            orderTable.setItems(FXCollections.observableArrayList(list));
        }
    }

    @FXML
    void onApproveClick() {
        Vehicle selected = orderTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Выбор", "Выберите автомобиль для подтверждения.");
            return;
        }
        User manager = ClientSocket.getInstance().getUser();
        Request request = new Request(Operation.APPROVE_ORDER, selected.getId(), manager);
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            AlertUtil.showInfo("Успех", "Продажа подтверждена!");
            loadReservedData();
        } else {
            AlertUtil.showError("Ошибка", response.getMessage());
        }
    }

    @FXML
    void onRejectClick() {
        Vehicle selected = orderTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Выбор", "Выберите автомобиль для отклонения.");
            return;
        }
        Request request = new Request(Operation.REJECT_ORDER, selected.getId());
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            AlertUtil.showInfo("Отклонено", "Заявка отклонена, автомобиль возвращен в каталог.");
            loadReservedData();
        } else {
            AlertUtil.showError("Ошибка", response.getMessage());
        }
    }
}
