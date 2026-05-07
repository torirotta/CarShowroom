package model;
import java.io.Serializable;

public class Customer implements Serializable {
    private int id;
    private String firstName;
    private String lastName;
    private String phone;
    private int userID;
    public Customer(int id, String firstName, String lastName, String phone) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
    }
    // Геттеры
    public String GetFullName() { return firstName + " " + lastName; }
    public String GetPhone() { return phone; }
    public int GetID() { return id; }
    public int GetUserID() { return userID; }
    // Сеттеры
    public void SetFirstName(String firstName) { this.firstName = firstName; }
    public void SetLastName(String lastName) { this.lastName = lastName; }
    public void SetPhone(String phone) { this.phone = phone; }
    public void SetUserID(int userID) { this.userID = userID; }
}
