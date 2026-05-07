package model;

public class Manager extends User {
    public Manager(int id, String login, String password) {
        super(id, login, password, 2); // 2 — ID роли MANAGER в базе
    }
    @Override
    public String GetRoleName() {
        return "MANAGER";
    }
}