package model;
// Класс "Автомобиль" наследуется от абстрактного "Транспорт"
public class Car extends Vehicle {
    private String bodyType; // Тип кузова (седан, хэтчбек)
    public Car(int id, String brand, String model, String vin, String status, double price, String bodyType) {
        super(id, brand, model, vin, status, price, "car"); // Вызов конструктора родителя
        this.bodyType = bodyType;
    }
    // Геттеры
    public String getBodyType() { return bodyType; }
    // Сеттеры
    public void SetBodyType(String bodyType) { this.bodyType = bodyType; }
    // Переопределение метода родителя
    @Override
    public void DisplayTechnicalSpecs() {
        System.out.println("Легковой автомобиль: " + getBrand() + "-" + getModel() + ", Кузов: " + bodyType + ", Vin: " +
                getVin() + ", Цена: " + getPrice() + ", Статус:" + getStatus());
    }
}
