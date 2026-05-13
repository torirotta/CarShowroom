package client.network;

import model.Customer;
import model.User;
import network.Request;
import network.Response;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientSocket {
    private static final ClientSocket SINGLE_INSTANCE = new ClientSocket();

    private Socket socket;
    private ObjectInputStream in;
    private ObjectOutputStream out;

    // Текущий авторизованный пользователь
    private User user;
    // Данные клиента (заполняется только для роли CUSTOMER_USER)
    private Customer customer;

    private ClientSocket() {
        try {
            socket = new Socket("localhost", 8080);
            // Сначала Out, потом In — важный порядок для ObjectOutputStream
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
            System.out.println("Подключение к серверу автосалона установлено!");
        } catch (Exception e) {
            System.err.println("Сервер не отвечает. Убедитесь, что Server.java запущен.");
        }
    }

    public static ClientSocket getInstance() {
        return SINGLE_INSTANCE;
    }

    // Отправка запроса и получение ответа
    public Response sendRequest(Request request) {
        try {
            out.writeObject(request);
            out.flush();
            out.reset(); // Сброс кэша для корректной повторной отправки объектов
            return (Response) in.readObject();
        } catch (Exception e) {
            return new Response(false, "Ошибка сети: " + e.getMessage(), null);
        }
    }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public Socket getSocket() { return socket; }
}
