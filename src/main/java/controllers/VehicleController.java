package controllers;

import database.DatabaseHandler;
import model.Car;
import model.Truck;
import model.User;
import model.Vehicle;
import network.Request;
import network.Response;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleController {

    public Response getAllVehicles(Request request) {
        List<Vehicle> vehicleList = new ArrayList<>();
        User user = (User) request.getAdditionalData();
        String sql = "SELECT v.*, c.body_type, t.load_capacity " +
                "FROM vehicles v " +
                "LEFT JOIN cars c ON v.id = c.vehicle_id " +
                "LEFT JOIN trucks t ON v.id = t.vehicle_id";
        // Клиенты и гости видят только доступные машины
        if (user == null || (!"ADMIN".equals(user.getRoleName()) && !"MANAGER".equals(user.getRoleName()))) {
            sql += " WHERE v.status = 'available'";
        }
        sql += " ORDER BY v.id";
        try (Connection db = DatabaseHandler.getInstance().getConnection();
             PreparedStatement st = db.prepareStatement(sql)) {
            ResultSet res = st.executeQuery();
            while (res.next()) {
                vehicleList.add(buildVehicle(res));
            }
            return new Response(true, "Список транспорта получен", (java.io.Serializable) vehicleList);
        } catch (Exception e) {
            e.printStackTrace();
            return new Response(false, "Ошибка при получении списка машин", null);
        }
    }

    // Зарезервированные машины (заявки на покупку)
    public Response getReservedVehicles() {
        List<Vehicle> reservedList = new ArrayList<>();
        String sql = "SELECT v.*, c.body_type, t.load_capacity " +
                "FROM vehicles v " +
                "LEFT JOIN cars c ON v.id = c.vehicle_id " +
                "LEFT JOIN trucks t ON v.id = t.vehicle_id " +
                "WHERE v.status = 'reserved' ORDER BY v.id";
        try (Connection db = DatabaseHandler.getInstance().getConnection();
             PreparedStatement st = db.prepareStatement(sql)) {
            ResultSet res = st.executeQuery();
            while (res.next()) {
                reservedList.add(buildVehicle(res));
            }
            return new Response(true, "Список зарезервированных авто получен", (java.io.Serializable) reservedList);
        } catch (Exception e) {
            e.printStackTrace();
            return new Response(false, "Ошибка при получении списка заявок: " + e.getMessage(), null);
        }
    }

    // Подтверждение продажи (менеджер/администратор)
    public Response approveOrder(Request request) {
        int vehicleId = (int) request.getData();
        User manager = (User) request.getAdditionalData();
        Connection db = null;
        try {
            db = DatabaseHandler.getInstance().getConnection();
            db.setAutoCommit(false);
            // Обновляем статус автомобиля
            String sqlVehicle = "UPDATE vehicles SET status = 'sold' WHERE id = ?";
            try (PreparedStatement st = db.prepareStatement(sqlVehicle)) {
                st.setInt(1, vehicleId);
                st.executeUpdate();
            }
            // Обновляем manager_id в заказе, если менеджер известен
            if (manager != null) {
                String sqlOrder = "UPDATE orders SET manager_id = ? WHERE vehicle_id = ? ORDER BY id DESC LIMIT 1";
                try (PreparedStatement st = db.prepareStatement(sqlOrder)) {
                    st.setInt(1, manager.getId());
                    st.setInt(2, vehicleId);
                    st.executeUpdate();
                }
            }
            db.commit();
            return new Response(true, "Продажа успешно подтверждена!", null);
        } catch (Exception e) {
            if (db != null) try { db.rollback(); } catch (SQLException ex) {}
            return new Response(false, "Ошибка при подтверждении: " + e.getMessage(), null);
        } finally {
            if (db != null) try { db.setAutoCommit(true); } catch (SQLException e) {}
        }
    }

    // Отклонение заявки (менеджер/администратор)
    public Response rejectOrder(Request request) {
        int vehicleId = (int) request.getData();
        Connection db = null;
        try {
            db = DatabaseHandler.getInstance().getConnection();
            db.setAutoCommit(false);
            // Удаляем запись заказа
            String sqlDeleteOrder = "DELETE FROM orders WHERE vehicle_id = ? ORDER BY id DESC LIMIT 1";
            try (PreparedStatement st = db.prepareStatement(sqlDeleteOrder)) {
                st.setInt(1, vehicleId);
                st.executeUpdate();
            }
            // Возвращаем машину в каталог
            String sqlVehicle = "UPDATE vehicles SET status = 'available' WHERE id = ?";
            try (PreparedStatement st = db.prepareStatement(sqlVehicle)) {
                st.setInt(1, vehicleId);
                st.executeUpdate();
            }
            db.commit();
            return new Response(true, "Заявка отклонена, автомобиль возвращен в каталог", null);
        } catch (Exception e) {
            if (db != null) try { db.rollback(); } catch (SQLException ex) {}
            return new Response(false, "Ошибка при отклонении заявки: " + e.getMessage(), null);
        } finally {
            if (db != null) try { db.setAutoCommit(true); } catch (SQLException e) {}
        }
    }

    // Добавление нового автомобиля (менеджер/администратор)
    public Response addVehicle(Request request) {
        Vehicle v = (Vehicle) request.getData();
        Connection db = null;
        try {
            db = DatabaseHandler.getInstance().getConnection();
            db.setAutoCommit(false);
            String sqlV = "INSERT INTO vehicles (brand, model, price, vin, status, vehicle_type) VALUES (?, ?, ?, ?, ?, ?)";
            int newId = 0;
            try (PreparedStatement st = db.prepareStatement(sqlV, PreparedStatement.RETURN_GENERATED_KEYS)) {
                st.setString(1, v.getBrand());
                st.setString(2, v.getModel());
                st.setDouble(3, v.getPrice());
                st.setString(4, v.getVin());
                st.setString(5, "available");
                st.setString(6, v.getVehicleType());
                st.executeUpdate();
                ResultSet keys = st.getGeneratedKeys();
                if (keys.next()) newId = keys.getInt(1);
            }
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
            return new Response(true, "Автомобиль успешно добавлен в каталог", null);
        } catch (Exception e) {
            if (db != null) try { db.rollback(); } catch (SQLException ex) {}
            return new Response(false, "Ошибка добавления: " + e.getMessage(), null);
        } finally {
            if (db != null) try { db.setAutoCommit(true); } catch (SQLException e) {}
        }
    }

    // Поиск по марке
    public Response getVehiclesByFilter(Request request) {
        String brandFilter = (String) request.getData();
        List<Vehicle> filteredList = new ArrayList<>();
        String sql = "SELECT v.*, c.body_type, t.load_capacity " +
                "FROM vehicles v " +
                "LEFT JOIN cars c ON v.id = c.vehicle_id " +
                "LEFT JOIN trucks t ON v.id = t.vehicle_id " +
                "WHERE v.brand LIKE ? AND v.status = 'available'";
        try (Connection db = DatabaseHandler.getInstance().getConnection();
             PreparedStatement st = db.prepareStatement(sql)) {
            st.setString(1, "%" + brandFilter + "%");
            ResultSet res = st.executeQuery();
            while (res.next()) {
                filteredList.add(buildVehicle(res));
            }
            return new Response(true, "Результаты поиска", (java.io.Serializable) filteredList);
        } catch (Exception e) {
            return new Response(false, "Ошибка поиска: " + e.getMessage(), null);
        }
    }

    // Удаление автомобиля (администратор)
    // Требует ON DELETE CASCADE на таблицах cars/trucks для vehicle_id
    public Response deleteVehicle(Request request) {
        int vehicleId = (int) request.getData();
        String sql = "DELETE FROM vehicles WHERE id = ?";
        try (Connection db = DatabaseHandler.getInstance().getConnection();
             PreparedStatement st = db.prepareStatement(sql)) {
            st.setInt(1, vehicleId);
            st.executeUpdate();
            return new Response(true, "Автомобиль успешно удален из системы", null);
        } catch (Exception e) {
            return new Response(false, "Ошибка удаления авто: " + e.getMessage(), null);
        }
    }

    // Вспомогательный метод: собирает объект Vehicle из ResultSet
    private Vehicle buildVehicle(ResultSet res) throws SQLException {
        String type = res.getString("vehicle_type");
        if ("car".equals(type)) {
            return new Car(res.getInt("id"), res.getString("brand"), res.getString("model"),
                    res.getString("vin"), res.getString("status"), res.getDouble("price"),
                    res.getString("body_type"));
        } else {
            return new Truck(res.getInt("id"), res.getString("brand"), res.getString("model"),
                    res.getString("vin"), res.getString("status"), res.getDouble("price"),
                    res.getDouble("load_capacity"));
        }
    }
}
