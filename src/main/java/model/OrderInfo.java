package model;

import java.io.Serializable;

public class OrderInfo implements Serializable {
    private static final long serialVersionUID = 1L;
    private int orderId;
    private int vehicleId;
    private String brand;
    private String vehicleModel;
    private int customerId;
    private int managerId;
    private double finalPrice;
    private String orderDate;

    public OrderInfo(int orderId, int vehicleId, String brand, String vehicleModel,
                     int customerId, int managerId, double finalPrice, String orderDate) {
        this.orderId = orderId;
        this.vehicleId = vehicleId;
        this.brand = brand;
        this.vehicleModel = vehicleModel;
        this.customerId = customerId;
        this.managerId = managerId;
        this.finalPrice = finalPrice;
        this.orderDate = orderDate;
    }

    public int getOrderId() { return orderId; }
    public int getVehicleId() { return vehicleId; }
    public String getBrand() { return brand; }
    public String getVehicleModel() { return vehicleModel; }
    public int getCustomerId() { return customerId; }
    public int getManagerId() { return managerId; }
    public double getFinalPrice() { return finalPrice; }
    public String getOrderDate() { return orderDate; }
}
