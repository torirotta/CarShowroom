package client.controllers;

import client.network.ClientSocket;
import client.utils.AlertUtil;
import enums.Operation;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Customer;
import model.OrderInfo;
import network.Request;
import network.Response;

import java.util.List;

public class MyOrdersController {

    @FXML private TableView<OrderInfo> ordersTable;
    @FXML private TableColumn<OrderInfo, Integer> orderIdCol;
    @FXML private TableColumn<OrderInfo, String>  brandCol;
    @FXML private TableColumn<OrderInfo, String>  modelCol;
    @FXML private TableColumn<OrderInfo, Double>  priceCol;
    @FXML private TableColumn<OrderInfo, String>  dateCol;
    @FXML private Label totalLabel;

    @FXML
    public void initialize() {
        orderIdCol.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        brandCol.setCellValueFactory(new PropertyValueFactory<>("brand"));
        modelCol.setCellValueFactory(new PropertyValueFactory<>("vehicleModel"));
        priceCol.setCellValueFactory(new PropertyValueFactory<>("finalPrice"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("orderDate"));

        loadOrders();
    }

    private void loadOrders() {
        Customer customer = ClientSocket.getInstance().getCustomer();
        if (customer == null) {
            AlertUtil.showError("Ошибка", "Данные клиента не найдены. Попробуйте войти заново.");
            return;
        }
        Request request = new Request(Operation.GET_MY_ORDERS, customer.getId());
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            List<OrderInfo> orders = (List<OrderInfo>) response.getData();
            ordersTable.setItems(FXCollections.observableArrayList(orders));
            // Подсчёт суммы
            double total = orders.stream().mapToDouble(OrderInfo::getFinalPrice).sum();
            if (totalLabel != null) {
                totalLabel.setText(String.format("Итого: %.2f руб. (%d заказов)", total, orders.size()));
            }
        } else {
            AlertUtil.showError("Ошибка", "Не удалось загрузить историю заказов: " + response.getMessage());
        }
    }

    @FXML
    void onRefreshClick() {
        loadOrders();
    }
}
