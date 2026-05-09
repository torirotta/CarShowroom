package model;
import java.io.Serializable;

public abstract class User implements Serializable {
    private int id;
    private String login;
    private String password;
    private int roleId;
    public User(int id, String login, String password, int roleId) {
        this.id = id;
        this.login = login;
        this.password = password;
        this.roleId = roleId;
    }
    // Геттеры
    public String getLogin() { return login; }
    public int getRoleId() { return roleId; }
    public String getPassword() { return password; }
    // Сеттеры
    public void SetLogin(String login) { this.login = login; }
    public void SetPassword(String password) { this.password = password; }
    // Абстрактный метод, который наследники реализуют по-разному
    public abstract String getRoleName();
}
