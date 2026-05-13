package model;

import java.io.Serializable;
import java.util.Date;

public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private int vehicleId;
    private int customerId;
    private int managerId;
    private Date orderDate;
    private double finalPrice;

    public Order(int id, int vehicleId, int customerId, int managerId, double finalPrice) {
        this.id = id;
        this.vehicleId = vehicleId;
        this.customerId = customerId;
        this.managerId = managerId;
        this.finalPrice = finalPrice;
        this.orderDate = new Date();
    }

    public int GetID() { return id; }
    public int GetVehicleID() { return vehicleId; }
    public int GetCustomerID() { return customerId; }
    public int GetManagerID() { return managerId; }
    public Date GetOrderDate() { return orderDate; }
    public double GetFinalPrice() { return finalPrice; }

    public void SetOrderDate(Date orderDate) { this.orderDate = orderDate; }
    public void SetFinalPrice(double finalPrice) { this.finalPrice = finalPrice; }
}
