package client.network;

import network.Request;
import network.Response;
import model.User;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.Socket;

public class ClientSocket {
    private static final ClientSocket SINGLE_INSTANCE = new ClientSocket();

    private Socket socket;
    private ObjectInputStream in;
    private ObjectOutputStream out;

    // Поле для хранения текущего залогиненного пользователя
    private User user;

    private ClientSocket() {
        try {
            socket = new Socket("localhost", 8080);
            // Сначала Out, потом In, тк это важно для Object потоков
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
            System.out.println("Подключение к автосалону установлено!");
        } catch (Exception e) {
            System.err.println("Сервер не отвечает. Проверьте, запущен ли он.");
        }
    }

    public static ClientSocket getInstance() {
        return SINGLE_INSTANCE;
    }

    // Метод для обмена объектами (Request/Response)
    public Response sendRequest(Request request) {
        try {
            out.writeObject(request);
            out.flush();
            return (Response) in.readObject();
        } catch (Exception e) {
            return new Response(false, "Ошибка сети: " + e.getMessage(), null);
        }
    }

    // Геттеры и сеттеры для пользователя
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Socket getSocket() { return socket; }
}
