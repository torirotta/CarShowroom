package network;

import controllers.OrderController;
import controllers.UserController;
import controllers.VehicleController;
import enums.Operation;
import model.*;
import server.Server;

import java.io.*;
import java.net.Socket;

public class ClientThread implements Runnable {
    private final Socket clientSocket;
    private final VehicleController vehicleController;
    private final UserController userController;
    private final OrderController orderController;

    public ClientThread(Socket socket) {
        this.clientSocket = socket;
        vehicleController = new VehicleController();
        userController = new UserController();
        orderController = new OrderController();
    }

    @Override
    public void run() {
        try (ObjectOutputStream output = new ObjectOutputStream(clientSocket.getOutputStream());
             ObjectInputStream input = new ObjectInputStream(clientSocket.getInputStream())) {
            boolean keepRunning = true;
            while (keepRunning) {
                try {
                    Request request = (Request) input.readObject();
                    if (request != null) {
                        Response response = processRequest(request);
                        if (request.getOperation() == Operation.DISCONNECT) {
                            keepRunning = false;
                        }
                        output.writeObject(response);
                        output.flush();
                        output.reset(); // Сброс кэша объектов (важно для повторной отправки одних объектов)
                    }
                } catch (Exception e) {
                    System.err.println("Ошибка обработки запроса клиента: " + e.getMessage());
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("Разрыв соединения с клиентом.");
        } finally {
            closeConnection();
        }
    }

    private Response processRequest(Request request) {
        try {
            return switch (request.getOperation()) {
                // Авторизация и регистрация
                case LOGIN                   -> userController.login(request);
                case REGISTER               -> userController.register(request);

                // Профиль и пользователи
                case GET_CUSTOMER_BY_USER_ID -> userController.getCustomerByUserId(request);
                case UPDATE_USER_PROFILE     -> userController.updateProfile(request);
                case GET_ALL_USERS          -> userController.getAllUsers(request);
                case GET_ALL_MANAGERS       -> userController.getAllManagers(request);
                case ADD_MANAGER            -> userController.addManager(request);
                case DELETE_USER            -> userController.deleteUser(request);

                // Транспорт
                case GET_ALL_VEHICLES       -> vehicleController.getAllVehicles(request);
                case GET_VEHICLE_BY_FILTER  -> vehicleController.getVehiclesByFilter(request);
                case ADD_VEHICLE            -> vehicleController.addVehicle(request);
                case DELETE_VEHICLE         -> vehicleController.deleteVehicle(request);
                case GET_RESERVED_VEHICLES  -> vehicleController.getReservedVehicles();

                // Заказы
                case CREATE_ORDER           -> orderController.createOrder(request);
                case GET_MY_ORDERS          -> orderController.getMyOrders(request);
                case GET_ALL_ORDERS         -> orderController.getAllOrders(request);
                case GET_TOTAL_PROFIT       -> orderController.getTotalProfit();
                case APPROVE_ORDER          -> vehicleController.approveOrder(request);
                case REJECT_ORDER           -> vehicleController.rejectOrder(request);

                case DISCONNECT             -> new Response(true, "Сеанс завершен", null);
                default                     -> new Response(false, "Неизвестная операция", null);
            };
        } catch (Exception e) {
            return new Response(false, "Ошибка сервера: " + e.getMessage(), null);
        }
    }

    private void closeConnection() {
        try {
            clientSocket.close();
            Server.DecrementClientCount();
            System.out.println("Соединение с клиентом закрыто.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
