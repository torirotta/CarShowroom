package model;
public class Admin extends User {
    public Admin(int id, String login, String password) {
        super(id, login, password, 1); // 1 — это ID роли ADMIN в базе
    }
    @Override
    public String GetRoleName() { return "ADMIN"; }
}