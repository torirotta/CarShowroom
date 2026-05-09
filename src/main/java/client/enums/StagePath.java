package client.enums;

public enum StagePath {
    LOGIN("/view/login-view.fxml"),
    REGISTER("/view/register-view.fxml"),
    MENU("/view/menu-view.fxml");

    private final String pathToFxml;

    StagePath(String pathToFxml) {
        this.pathToFxml = pathToFxml;
    }

    public String getPathToFxml() {
        return pathToFxml;
    }
}
