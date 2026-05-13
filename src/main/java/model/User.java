package model;
import java.io.Serializable;

public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;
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

    public int getId() { return id; }
    public String getLogin() { return login; }
    public int getRoleId() { return roleId; }
    public String getPassword() { return password; }

    public void SetLogin(String login) { this.login = login; }
    public void SetPassword(String password) { this.password = password; }

    public abstract String getRoleName();
}
