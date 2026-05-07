package model;

import java.io.Serializable;
// Абстрактный класс "Транспорт"
public abstract class Vehicle implements Serializable {
    private int id;
    private String brand;
    private String model;
    private String vin;
    private String status; // available, sold, reserved (как в БД)
    private double price;
    private String vehicleType; // car или truck
    // Конструктор
    public Vehicle(int id, String brand, String model, String vin, String status, double price, String vehicleType) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.vin = vin;
        this.status = status;
        this.price = price;
        this.vehicleType = vehicleType;
    }
    // Геттеры
    public int GetID() { return id; }
    public String GetBrand() { return brand; }
    public String GetModel() { return model; }
    public String GetVin() { return vin; }
    public String GetStatus() { return status; }
    public double GetPrice() { return price; }
    public String GetVehicleType() { return vehicleType; }
    // Сеттеры
    public void SetBrand(String brand) { this.brand = brand; }
    public void SetModel(String model) { this.model = model; }
    public void SetVin(String vin) { this.vin = vin; }
    public void SetStatus(String status) { this.status = status; }
    public void SetPrice(double price) { this.price = price; }
    public void SetVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
    // Абстрактный метод, т.е. каждый наследник обязан его реализовать по-своему
    public abstract void DisplayTechnicalSpecs();
}
