package client.controllers;

import client.network.ClientSocket;
import client.utils.AlertUtil;
import enums.Operation;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Car;
import model.Truck;
import model.Vehicle;
import network.Request;
import network.Response;

public class AddVehicleController {

    @FXML private ComboBox<String> typeCombo;
    @FXML private TextField brandField;
    @FXML private TextField modelField;
    @FXML private TextField vinField;
    @FXML private TextField priceField;
    @FXML private TextField bodyTypeField;     // для легкового
    @FXML private TextField loadCapacityField; // для грузового
    @FXML private Label bodyTypeLabel;
    @FXML private Label loadCapacityLabel;

    @FXML
    public void initialize() {
        typeCombo.getItems().addAll("Легковой", "Грузовой");
        typeCombo.setValue("Легковой");
        updateFieldVisibility("Легковой");

        // При смене типа — обновляем поля
        typeCombo.setOnAction(e -> updateFieldVisibility(typeCombo.getValue()));
    }

    private void updateFieldVisibility(String type) {
        boolean isCar = "Легковой".equals(type);
        if (bodyTypeField != null) {
            bodyTypeField.setVisible(isCar);
            bodyTypeField.setManaged(isCar);
        }
        if (bodyTypeLabel != null) {
            bodyTypeLabel.setVisible(isCar);
            bodyTypeLabel.setManaged(isCar);
        }
        if (loadCapacityField != null) {
            loadCapacityField.setVisible(!isCar);
            loadCapacityField.setManaged(!isCar);
        }
        if (loadCapacityLabel != null) {
            loadCapacityLabel.setVisible(!isCar);
            loadCapacityLabel.setManaged(!isCar);
        }
    }

    @FXML
    void onAddClick() {
        String type = typeCombo.getValue();
        String brand = brandField.getText().trim();
        String model = modelField.getText().trim();
        String vin = vinField.getText().trim();
        String priceText = priceField.getText().trim();

        if (brand.isEmpty() || model.isEmpty() || vin.isEmpty() || priceText.isEmpty()) {
            AlertUtil.showError("Ввод", "Заполните все обязательные поля.");
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceText.replace(",", "."));
        } catch (NumberFormatException e) {
            AlertUtil.showError("Ошибка", "Цена должна быть числом (например, 1500000.00).");
            return;
        }

        Vehicle vehicle;
        if ("Легковой".equals(type)) {
            String bodyType = bodyTypeField.getText().trim();
            if (bodyType.isEmpty()) {
                AlertUtil.showError("Ввод", "Укажите тип кузова (седан, хэтчбек и т.д.).");
                return;
            }
            vehicle = new Car(0, brand, model, vin, "available", price, bodyType);
        } else {
            String lcText = loadCapacityField.getText().trim();
            double loadCapacity;
            try {
                loadCapacity = Double.parseDouble(lcText.replace(",", "."));
            } catch (NumberFormatException e) {
                AlertUtil.showError("Ошибка", "Грузоподъёмность должна быть числом.");
                return;
            }
            vehicle = new Truck(0, brand, model, vin, "available", price, loadCapacity);
        }

        Request request = new Request(Operation.ADD_VEHICLE, vehicle);
        Response response = ClientSocket.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            AlertUtil.showInfo("Успех", "Автомобиль " + brand + " " + model + " успешно добавлен в каталог!");
            onCancelClick();
        } else {
            AlertUtil.showError("Ошибка", response.getMessage());
        }
    }

    @FXML
    void onCancelClick() {
        Stage stage = (Stage) typeCombo.getScene().getWindow();
        stage.close();
    }
}
