package controllers;

import database.DatabaseHandler;
import factory.UserFactory;
import model.Customer;
import model.Manager;
import model.User;
import network.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserController {

    public Response login(Request request) {
        AuthData auth = (AuthData) request.getData();
        String sql = "SELECT * FROM users WHERE login = ? AND password = ?";
        try (Connection db = DatabaseHandler.getInstance().getConnection();
             PreparedStatement st = db.prepareStatement(sql)) {
            st.setString(1, auth.getLogin());
            st.setString(2, auth.getPassword());
            ResultSet res = st.executeQuery();
            if (res.next()) {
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

    public Response register(Request request) {
        RegistrationData data = (RegistrationData) request.getData();
        User user = data.getUser();
        Customer customer = data.getCustomer();
        Connection db = null;
        try {
            db = DatabaseHandler.getInstance().getConnection();
            db.setAutoCommit(false);
            String sqlUser = "INSERT INTO users (login, password, role_id) VALUES (?, ?, 3)";
            int newUserId = 0;
            try (PreparedStatement stUser = db.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS)) {
                stUser.setString(1, user.getLogin());
                stUser.setString(2, user.getPassword());
                stUser.executeUpdate();
                ResultSet rs = stUser.getGeneratedKeys();
                if (rs.next()) newUserId = rs.getInt(1);
            }
            String sqlCust = "INSERT INTO customers (first_name, last_name, phone, user_id) VALUES (?, ?, ?, ?)";
            try (PreparedStatement stCust = db.prepareStatement(sqlCust)) {
                stCust.setString(1, customer.getFirstName());
                stCust.setString(2, customer.getLastName());
                stCust.setString(3, customer.getPhone());
                stCust.setInt(4, newUserId);
                stCust.executeUpdate();
            }
            db.commit();
            System.out.println("Зарегистрирован новый клиент: " + user.getLogin());
            return new Response(true, "Регистрация прошла успешно!", null);
        } catch (Exception e) {
            if (db != null) try { db.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return new Response(false, "Ошибка при регистрации: " + e.getMessage(), null);
        } finally {
            if (db != null) try { db.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    // Редактирование профиля клиента (телефон + пароль)
    public Response updateProfile(Request request) {
        UpdateProfileData data = (UpdateProfileData) request.getData();
        Connection db = null;
        try {
            db = DatabaseHandler.getInstance().getConnection();
            db.setAutoCommit(false);
            if (data.getNewPhone() != null && !data.getNewPhone().isEmpty()) {
                String sql1 = "UPDATE customers SET phone = ? WHERE id = ?";
                try (PreparedStatement st1 = db.prepareStatement(sql1)) {
                    st1.setString(1, data.getNewPhone());
                    st1.setInt(2, data.getCustomerId());
                    st1.executeUpdate();
                }
            }
            if (data.getNewPassword() != null && !data.getNewPassword().isEmpty()) {
                String sql2 = "UPDATE users SET password = ? WHERE id = ?";
                try (PreparedStatement st2 = db.prepareStatement(sql2)) {
                    st2.setString(1, data.getNewPassword());
                    st2.setInt(2, data.getUserId());
                    st2.executeUpdate();
                }
            }
            db.commit();
            return new Response(true, "Профиль успешно обновлен!", null);
        } catch (Exception e) {
            if (db != null) try { db.rollback(); } catch (SQLException ex) {}
            return new Response(false, "Ошибка обновления профиля: " + e.getMessage(), null);
        } finally {
            if (db != null) try { db.setAutoCommit(true); } catch (SQLException e) {}
        }
    }

    // Получение данных клиента по user_id
    public Response getCustomerByUserId(Request request) {
        int userId = (int) request.getData();
        String sql = "SELECT * FROM customers WHERE user_id = ?";
        try (Connection db = DatabaseHandler.getInstance().getConnection();
             PreparedStatement st = db.prepareStatement(sql)) {
            st.setInt(1, userId);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                Customer customer = new Customer(
                        rs.getInt("id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("phone"),
                        userId
                );
                return new Response(true, "Данные клиента получены", customer);
            }
            return new Response(false, "Клиент не найден", null);
        } catch (Exception e) {
            return new Response(false, "Ошибка: " + e.getMessage(), null);
        }
    }

    // Получение всех пользователей (для администратора)
    public Response getAllUsers(Request request) {
        List<User> userList = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY role_id, id";
        try (Connection db = DatabaseHandler.getInstance().getConnection();
             PreparedStatement st = db.prepareStatement(sql)) {
            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                User user = UserFactory.createUser(
                        rs.getInt("id"),
                        rs.getString("login"),
                        rs.getString("password"),
                        rs.getInt("role_id")
                );
                userList.add(user);
            }
            return new Response(true, "Список пользователей получен", (java.io.Serializable) userList);
        } catch (Exception e) {
            return new Response(false, "Ошибка получения пользователей: " + e.getMessage(), null);
        }
    }

    // Получение только менеджеров (для администратора)
    public Response getAllManagers(Request request) {
        List<User> managerList = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role_id = 2 ORDER BY id";
        try (Connection db = DatabaseHandler.getInstance().getConnection();
             PreparedStatement st = db.prepareStatement(sql)) {
            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                managerList.add(new Manager(
                        rs.getInt("id"),
                        rs.getString("login"),
                        rs.getString("password")
                ));
            }
            return new Response(true, "Список менеджеров получен", (java.io.Serializable) managerList);
        } catch (Exception e) {
            return new Response(false, "Ошибка: " + e.getMessage(), null);
        }
    }

    // Добавление нового менеджера (для администратора)
    public Response addManager(Request request) {
        User newManager = (User) request.getData();
        String sql = "INSERT INTO users (login, password, role_id) VALUES (?, ?, 2)";
        try (Connection db = DatabaseHandler.getInstance().getConnection();
             PreparedStatement st = db.prepareStatement(sql)) {
            st.setString(1, newManager.getLogin());
            st.setString(2, newManager.getPassword());
            st.executeUpdate();
            return new Response(true, "Менеджер успешно добавлен в систему", null);
        } catch (Exception e) {
            return new Response(false, "Ошибка при добавлении менеджера: " + e.getMessage(), null);
        }
    }

    // Удаление пользователя (для администратора)
    public Response deleteUser(Request request) {
        int userId = (int) request.getData();
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection db = DatabaseHandler.getInstance().getConnection();
             PreparedStatement st = db.prepareStatement(sql)) {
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

    // Получение количества онлайн клиентов (для администратора)
    public Response getOnlineStats() {
        int count = server.Server.getClientCount();
        return new Response(true, "Данные о подключениях получены", count);
    }
}
