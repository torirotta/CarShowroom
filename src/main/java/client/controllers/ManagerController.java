package client.controllers;

import client.network.ClientSocket;
import client.utils.AlertUtil;
import enums.Operation;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.User;
import model.Vehicle;
import network.Request;
import network.Response;

import java.io.IOException;
import java.util.List;

public class ManagerController {

    // ─── Вкладка 1: Заявки на покупку ───────────────────────────────────────
    @FXML private TableView<Vehicle> reservedTable;
    @FXML private TableColumn<Vehicle, Integer> resIdCol;
    @FXML private TableColumn<Vehicle, String>  resBrandCol;
    @FXML private TableColumn<Vehicle, String>  resModelCol;
    @FXML private TableColumn<Vehicle, Double>  resPriceCol;
    @FXML private TableColumn<Vehicle, String>  resVinCol;

    @FXML
    public void initialize() {
        resIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        resBrandCol.setCellValueFactory(new PropertyValueFactory<>("brand"));
        resModelCol.setCellValueFactory(new PropertyValueFactory<>("model"));
        resPriceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        if (resVinCol != null) resVinCol.setCellValueFactory(new PropertyValueFactory<>("vin"));

        loadReservedVehicles();
    }

    private void loadReservedVehicles() {
        Request request = new Request(Operation.GET_RESERVED_VEHICLES, null);
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            List<Vehicle> list = (List<Vehicle>) response.getData();
            reservedTable.setItems(FXCollections.observableArrayList(list));
        } else {
            AlertUtil.showError("Ошибка", "Не удалось загрузить заявки: " + response.getMessage());
        }
    }

    @FXML
    void onApproveClick() {
        Vehicle selected = reservedTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Выбор", "Выберите автомобиль из списка заявок.");
            return;
        }
        User manager = ClientSocket.getInstance().getUser();
        Request request = new Request(Operation.APPROVE_ORDER, selected.getId(), manager);
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            AlertUtil.showInfo("Продажа подтверждена!",
                    "Автомобиль " + selected.getBrand() + " " + selected.getModel() + " помечен как проданный.");
            loadReservedVehicles();
        } else {
            AlertUtil.showError("Ошибка", response.getMessage());
        }
    }

    @FXML
    void onRejectClick() {
        Vehicle selected = reservedTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Выбор", "Выберите автомобиль из списка заявок.");
            return;
        }
        Request request = new Request(Operation.REJECT_ORDER, selected.getId());
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            AlertUtil.showInfo("Заявка отклонена",
                    "Автомобиль " + selected.getBrand() + " " + selected.getModel() + " возвращен в каталог.");
            loadReservedVehicles();
        } else {
            AlertUtil.showError("Ошибка", response.getMessage());
        }
    }

    @FXML
    void onRefreshClick() {
        loadReservedVehicles();
    }

    // ─── Вкладка 2: Добавление автомобиля ───────────────────────────────────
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
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Ошибка", "Не удалось открыть форму добавления.");
        }
    }
}
