package model;

import java.io.Serializable;

public class Customer implements Serializable {
    private static final long serialVersionUID = 1L;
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

    public Customer(int id, String firstName, String lastName, String phone, int userID) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.userID = userID;
    }

    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getFullName() { return firstName + " " + lastName; }
    public String getPhone() { return phone; }
    public int getId() { return id; }
    public int getUserId() { return userID; }

    public void SetFirstName(String firstName) { this.firstName = firstName; }
    public void SetLastName(String lastName) { this.lastName = lastName; }
    public void SetPhone(String phone) { this.phone = phone; }
    public void SetUserID(int userID) { this.userID = userID; }
}
