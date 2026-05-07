package model;

public class ClientUser extends User {
    public ClientUser(int id, String login, String password) {
        super(id, login, password, 3); // 3 — это ID роли CUSTOMER в базе
    }
    @Override
    public String GetRoleName() { return "CUSTOMER_USER"; }
}
