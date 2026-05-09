package model;

public class Truck extends Vehicle {
    private double loadCapacity;
    public Truck(int id, String brand, String model, String vin, String status, double price, double loadCapacity) {
        super(id, brand, model, vin, status, price, "truck");
        this.loadCapacity = loadCapacity;
    }
    // Геттеры
    public double getLoadCapacity() { return loadCapacity; }
    // Сеттеры
    public void SetLoadCapacity(double loadCapacity) { this.loadCapacity = loadCapacity; }
    @Override
    public void DisplayTechnicalSpecs() {
        System.out.println("Грузовой автомобиль: " + getBrand() + "-" + getModel() +
                ", Грузоподъёмность: " + loadCapacity + ", Vin: " +
                getVin() + ", Цена: " + getPrice() + ", Статус:" + getStatus());
    }
}
