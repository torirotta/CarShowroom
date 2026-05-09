package controllers;

import database.DatabaseHandler;
import model.Car;
import model.Truck;
import model.User;
import model.Vehicle;
import network.Request;
import network.Response;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VehicleController {
    public Response getAllVehicles(Request request) { // Добавили Request в скобки
        List<Vehicle> vehicleList = new ArrayList<>();

        // 1. Узнаем роль пользователя (мы положим пользователя в request.getAdditionalData() позже)
        User user = (User) request.getAdditionalData();

        // 2. Базовый SQL запрос
        String sql = "SELECT v.*, c.body_type, t.load_capacity " +
                "FROM vehicles v " +
                "LEFT JOIN cars c ON v.id = c.vehicle_id " +
                "LEFT JOIN trucks t ON v.id = t.vehicle_id";

        // 3. БИЗНЕС-ЛОГИКА: Если это не админ и не менеджер, добавляем фильтр
        if (user == null || (!"ADMIN".equals(user.getRoleName()) && !"MANAGER".equals(user.getRoleName()))) {
            sql += " WHERE v.status = 'available'";
        }

        try (Connection db = DatabaseHandler.getInstance().getConnection();
             PreparedStatement statement = db.prepareStatement(sql)) {

            ResultSet res = statement.executeQuery();
            // ... тут твой старый цикл while(res.next()) без изменений ...
            while (res.next()) {
                String type = res.getString("vehicle_type");
                if ("car".equals(type)) {
                    vehicleList.add(new Car(
                            res.getInt("id"), res.getString("brand"), res.getString("model"),
                             res.getString("vin"), res.getString("status"),res.getDouble("price"),
                            res.getString("body_type")
                    ));
                } else if ("truck".equals(type)) {
                    vehicleList.add(new Truck(
                            res.getInt("id"), res.getString("brand"), res.getString("model"),
                             res.getString("vin"), res.getString("status"), res.getDouble("price"),
                            res.getDouble("load_capacity")
                    ));
                }
            }
            return new Response(true, "Список транспорта получен", (java.io.Serializable) vehicleList);
        } catch (Exception e) {
            e.printStackTrace();
            return new Response(false, "Ошибка при получении списка машин", null);
        }
    }
    // Добавление авто для менеджера и админа
    public Response addVehicle(network.Request request) {
        Vehicle v = (Vehicle) request.getData();
        Connection db = null;

        try {
            db = DatabaseHandler.getInstance().getConnection();
            db.setAutoCommit(false);

            // Запись общую таблицу vehicles
            String sqlV = "INSERT INTO vehicles (brand, model, price, vin, status, vehicle_type) VALUES (?, ?, ?, ?, ?, ?)";
            int newId = 0;

            try (PreparedStatement st = db.prepareStatement(sqlV, PreparedStatement.RETURN_GENERATED_KEYS)) {
                st.setString(1, v.getBrand());
                st.setString(2, v.getModel());
                st.setDouble(3, v.getPrice());
                st.setString(4, v.getVin());
                st.setString(5, v.getStatus());
                st.setString(6, v.getVehicleType());
                st.executeUpdate();
                // ID, который база только что создала
                ResultSet keys = st.getGeneratedKeys();
                if (keys.next()) newId = keys.getInt(1);
            }

            // Запись в спец таблицы
            if (v instanceof Car) {
                String sqlC = "INSERT INTO cars (vehicle_id, body_type) VALUES (?, ?)";
                try (PreparedStatement st = db.prepareStatement(sqlC)) {
                    st.setInt(1, newId);
                    st.setString(2, ((Car) v).getBodyType());
                    st.executeUpdate();
                }
            } else if (v instanceof Truck) {
                String sqlT = "INSERT INTO trucks (vehicle_id, load_capacity) VALUES (?, ?)";
                try (PreparedStatement st = db.prepareStatement(sqlT)) {
                    st.setInt(1, newId);
                    st.setDouble(2, ((Truck) v).getLoadCapacity());
                    st.executeUpdate();
                }
            }

            db.commit();
            return new Response(true, "Машина успешно добавлена в каталог", null);
        } catch (Exception e) {
            if (db != null) try { db.rollback(); } catch (SQLException ex) {}
            return new Response(false, "Ошибка добавления: " + e.getMessage(), null);
        }
    }
    // Поиск авто по фильтру
    public Response getVehiclesByFilter(network.Request request) {
        // клиент прислал строку (марку машины) в поле data
        String brandFilter = (String) request.getData();
        List<model.Vehicle> filteredList = new ArrayList<>();

        // LIKE, чтобы искать даже по части названия
        String sql = "SELECT v.*, c.body_type, t.load_capacity " +
                "FROM vehicles v " +
                "LEFT JOIN cars c ON v.id = c.vehicle_id " +
                "LEFT JOIN trucks t ON v.id = t.vehicle_id " +
                "WHERE v.brand LIKE ?";

        try (java.sql.Connection db = database.DatabaseHandler.getInstance().getConnection();
             java.sql.PreparedStatement st = db.prepareStatement(sql)) {

            st.setString(1, "%" + brandFilter + "%"); // Поиск совпадения в любом месте строки
            java.sql.ResultSet res = st.executeQuery();

            while (res.next()) {
                String type = res.getString("vehicle_type");
                if ("car".equals(type)) {
                    filteredList.add(new model.Car(
                            res.getInt("id"),
                            res.getString("brand"),
                            res.getString("model"),
                            res.getString("vin"),
                            res.getString("status"),
                            res.getDouble("price"),
                            res.getString("body_type")
                    ));
                } else if ("truck".equals(type)) {
                    filteredList.add(new model.Truck(
                            res.getInt("id"),
                            res.getString("brand"),
                            res.getString("model"),
                            res.getString("vin"),
                            res.getString("status"),
                            res.getDouble("price"),
                            res.getDouble("load_capacity")
                    ));
                }
            }
            return new network.Response(true, "Результаты поиска", (java.io.Serializable) filteredList);
        } catch (Exception e) {
            return new network.Response(false, "Ошибка поиска: " + e.getMessage(), null);
        }
    }
    // Удаление авто
    public Response deleteVehicle(network.Request request) {
        int vehicleId = (int) request.getData();
        // Так как есть Class Table Inheritance, удаляем только из главной таблицы vehicles,
        // а из cars и trucks удалится благодаря ON DELETE CASCADE
        String sql = "DELETE FROM vehicles WHERE id = ?";

        try (java.sql.Connection db = database.DatabaseHandler.getInstance().getConnection();
             java.sql.PreparedStatement st = db.prepareStatement(sql)) {

            st.setInt(1, vehicleId);
            st.executeUpdate();
            return new Response(true, "Автомобиль успешно списан", null);
        } catch (Exception e) {
            return new Response(false, "Ошибка удаления авто: " + e.getMessage(), null);
        }
    }
}