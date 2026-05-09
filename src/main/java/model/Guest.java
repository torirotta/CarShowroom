package model;

public class Guest extends User {
    public Guest() {
        // ID = 0 (нет в базе)
        super(0, "guest", "", 3);
    }
    @Override
    public String getRoleName() {
        return "GUEST";
    }
}