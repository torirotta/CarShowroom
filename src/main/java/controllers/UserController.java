package controllers;

import database.DatabaseHandler;
import network.Request;
import network.Response;
import network.AuthData;
import model.User;
import factory.UserFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserController {
    // Вход в аккаунт
    public Response login(Request request) {
        AuthData auth = (AuthData) request.getData();

        // SQL-запрос к таблице users
        String sql = "SELECT * FROM users WHERE login = ? AND password = ?";

        try (Connection db = DatabaseHandler.getInstance().getConnection();
             PreparedStatement statement = db.prepareStatement(sql)) {

            statement.setString(1, auth.getLogin());
            statement.setString(2, auth.getPassword());

            ResultSet res = statement.executeQuery();

            if (res.next()) {
                // Если пользователь найден, создается объект нужного типа через Фабрику
                User user = UserFactory.createUser(
                        res.getInt("id"),
                        res.getString("login"),
                        res.getString("password"),
                        res.getInt("role_id")
                );

                System.out.println("Пользователь " + user.getLogin() + " вошел в систему.");
                return new Response(true, "Авторизация прошла успешно!", user);
            } else {
                return new Response(false, "Ошибка: Неверный логин или пароль", null);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return new Response(false, "Ошибка сервера при обращении к БД", null);
        }
    }
    // Регистрация для гостя
    public Response register(network.Request request) {
        // Распаковываем наш "конверт"
        network.RegistrationData data = (network.RegistrationData) request.getData();
        model.User user = data.getUser();
        model.Customer customer = data.getCustomer();

        java.sql.Connection db = null;
        try {
            db = database.DatabaseHandler.getInstance().getConnection();
            db.setAutoCommit(false); // Начинаем транзакцию

            // 1. Создаем запись в таблице users
            String sqlUser = "INSERT INTO users (login, password, role_id) VALUES (?, ?, 3)"; // 3 - роль клиента
            int newUserId = 0;

            try (java.sql.PreparedStatement stUser = db.prepareStatement(sqlUser, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                stUser.setString(1, user.getLogin());
                stUser.setString(2, user.getPassword());
                stUser.executeUpdate();

                // Достаем сгенерированный базой ID пользователя
                java.sql.ResultSet rs = stUser.getGeneratedKeys();
                if (rs.next()) {
                    newUserId = rs.getInt(1);
                }
            }

            // 2. Создаем запись в таблице customers, привязывая её к user_id
            String sqlCust = "INSERT INTO customers (first_name, last_name, phone, user_id) VALUES (?, ?, ?, ?)";
            try (java.sql.PreparedStatement stCust = db.prepareStatement(sqlCust)) {
                stCust.setString(1, customer.getFirstName());
                stCust.setString(2, customer.getLastName());
                stCust.setString(3, customer.getPhone());
                stCust.setInt(4, newUserId); // Тот самый ID из первого шага
                stCust.executeUpdate();
            }

            db.commit(); // Если всё ок — сохраняем обе записи
            System.out.println("Зарегистрирован новый клиент: " + user.getLogin());
            return new network.Response(true, "Регистрация прошла успешно!", null);

        } catch (Exception e) {
            if (db != null) {
                try { db.rollback(); } catch (java.sql.SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return new network.Response(false, "Ошибка при регистрации: " + e.getMessage(), null);
        } finally {
            if (db != null) {
                try { db.setAutoCommit(true); } catch (java.sql.SQLException e) { e.printStackTrace(); }
            }
        }
    }
    // Редактирование профиля
    public Response updateProfile(network.Request request) {
        // клиент присылает объект Customer, в котором лежит обновленный телефон и новый пароль
        model.Customer cust = (model.Customer) request.getData();
        java.sql.Connection db = null;

        try {
            db = database.DatabaseHandler.getInstance().getConnection();
            db.setAutoCommit(false); // Начинаем транзакцию

            // Обновляем телефон (таблица customers)
            String sql1 = "UPDATE customers SET phone = ? WHERE id = ?";
            try (java.sql.PreparedStatement st1 = db.prepareStatement(sql1)) {
                st1.setString(1, cust.getPhone());
                st1.setInt(2, cust.getId());
                st1.executeUpdate();
            }

            // Обновляем пароль (таблица users)
            String sql2 = "UPDATE users SET password = ? WHERE id = ?";
            try (java.sql.PreparedStatement st2 = db.prepareStatement(sql2)) {
                st2.setString(1, "новый_пароль_из_интерфейса");
                st2.setInt(2, cust.getUserId());
                st2.executeUpdate();
            }

            db.commit();
            return new Response(true, "Профиль и пароль обновлены!", null);
        } catch (Exception e) {
            if (db != null) try { db.rollback(); } catch (java.sql.SQLException ex) {}
            return new Response(false, "Ошибка обновления: " + e.getMessage(), null);
        } finally {
            if (db != null) try { db.setAutoCommit(true); } catch (java.sql.SQLException e) {}
        }
    }

    // Добавление менеджеров для админа
    public Response addManager(network.Request request) {
        // В request.getData() передается объект User (новый менеджер)
        model.User newManager = (model.User) request.getData();
        String sql = "INSERT INTO users (login, password, role_id) VALUES (?, ?, 2)";

        try (java.sql.Connection db = database.DatabaseHandler.getInstance().getConnection();
             java.sql.PreparedStatement st = db.prepareStatement(sql)) {

            st.setString(1, newManager.getLogin());
            st.setString(2, newManager.getPassword());
            st.executeUpdate();

            return new Response(true, "Новый менеджер успешно добавлен в систему", null);
        } catch (Exception e) {
            return new Response(false, "Ошибка при добавлении менеджера: " + e.getMessage(), null);
        }
    }

    // Резерв авто для менеджера
    public Response reserveVehicle(network.Request request) {
        // В request.getData() ID машины
        int vehicleId = (int) request.getData();

        // Проверка текущего статуса авто
        String checkSql = "SELECT status FROM vehicles WHERE id = ?";
        String updateSql = "UPDATE vehicles SET status = 'reserved' WHERE id = ? AND status = 'available'";

        try (java.sql.Connection db = database.DatabaseHandler.getInstance().getConnection();
             java.sql.PreparedStatement checkSt = db.prepareStatement(checkSql)) {

            checkSt.setInt(1, vehicleId);
            java.sql.ResultSet rs = checkSt.executeQuery();

            if (rs.next()) {
                String currentStatus = rs.getString("status");
                if (!"available".equals(currentStatus)) {
                    return new Response(false, "Нельзя зарезервировать: машина уже " + currentStatus, null);
                }
            }

            try (java.sql.PreparedStatement updateSt = db.prepareStatement(updateSql)) {
                updateSt.setInt(1, vehicleId);
                int rowsAffected = updateSt.executeUpdate();

                if (rowsAffected > 0) {
                    return new Response(true, "Автомобиль успешно зарезервирован", null);
                } else {
                    return new Response(false, "Не удалось изменить статус", null);
                }
            }
        } catch (Exception e) {
            return new Response(false, "Ошибка при резервировании: " + e.getMessage(), null);
        }
    }
    // Чек онлайна для админа
    public Response getOnlineStats() {
        int count = server.Server.getClientCount();
        return new Response(true, "Данные о подключениях получены", count);
    }
    // Удаление пользователя для админа
    public Response deleteUser(network.Request request) {
        // В request.getData() ID пользователя
        int userId = (int) request.getData();
        String sql = "DELETE FROM users WHERE id = ?";

        try (java.sql.Connection db = database.DatabaseHandler.getInstance().getConnection();
             java.sql.PreparedStatement st = db.prepareStatement(sql)) {

            st.setInt(1, userId);
            int rows = st.executeUpdate();

            if (rows > 0) {
                return new Response(true, "Пользователь успешно удален из системы", null);
            } else {
                return new Response(false, "Пользователь не найден", null);
            }
        } catch (Exception e) {
            return new Response(false, "Ошибка при удалении: " + e.getMessage(), null);
        }
    }
}