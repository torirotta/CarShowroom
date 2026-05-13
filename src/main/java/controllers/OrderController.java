package controllers;

import database.DatabaseHandler;
import model.Order;
import model.OrderInfo;
import network.Request;
import network.Response;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ВАЖНО ДЛЯ БД: колонка manager_id в таблице orders должна допускать NULL.
 * Выполните в MySQL Workbench: ALTER TABLE orders MODIFY manager_id INT NULL DEFAULT NULL;
 */
public class OrderController {

    // Создание заказа (покупатель резервирует авто)
    public Response createOrder(Request request) {
        Order order = (Order) request.getData();
        Connection db = null;
        try {
            db = DatabaseHandler.getInstance().getConnection();
            db.setAutoCommit(false);
            // Создаем запись заказа (manager_id пока NULL — ожидает подтверждения менеджера)
            String sqlOrder = "INSERT INTO orders (vehicle_id, customer_id, final_price) VALUES (?, ?, ?)";
            try (PreparedStatement stOrder = db.prepareStatement(sqlOrder)) {
                stOrder.setInt(1, order.GetVehicleID());
                stOrder.setInt(2, order.GetCustomerID());
                stOrder.setDouble(3, order.GetFinalPrice());
                stOrder.executeUpdate();
            }
            // Меняем статус автомобиля на "зарезервирован"
            String sqlVehicle = "UPDATE vehicles SET status = 'reserved' WHERE id = ? AND status = 'available'";
            int rows = 0;
            try (PreparedStatement stVehicle = db.prepareStatement(sqlVehicle)) {
                stVehicle.setInt(1, order.GetVehicleID());
                rows = stVehicle.executeUpdate();
            }
            if (rows == 0) {
                db.rollback();
                return new Response(false, "Автомобиль недоступен — возможно, уже зарезервирован.", null);
            }
            db.commit();
            System.out.println("Заявка на авто #" + order.GetVehicleID() + " создана клиентом #" + order.GetCustomerID());
            return new Response(true, "Заявка на покупку успешно оформлена!", null);
        } catch (Exception e) {
            if (db != null) try { db.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            return new Response(false, "Ошибка оформления заявки: " + e.getMessage(), null);
        } finally {
            if (db != null) try { db.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    // Общая прибыль (для администратора)
    public Response getTotalProfit() {
        String sql = "SELECT COALESCE(SUM(final_price), 0) as total FROM orders " +
                "JOIN vehicles ON orders.vehicle_id = vehicles.id WHERE vehicles.status = 'sold'";
        try (Connection db = DatabaseHandler.getInstance().getConnection();
             PreparedStatement st = db.prepareStatement(sql)) {
            ResultSet res = st.executeQuery();
            if (res.next()) {
                double total = res.getDouble("total");
                return new Response(true, "Отчет сформирован", total);
            }
            return new Response(true, "Продаж пока нет", 0.0);
        } catch (Exception e) {
            return new Response(false, "Ошибка отчета: " + e.getMessage(), null);
        }
    }

    // Мои заказы (для покупателя) — возвращает OrderInfo с деталями авто
    public Response getMyOrders(Request request) {
        int customerId = (int) request.getData();
        List<OrderInfo> myOrders = new ArrayList<>();
        String sql = "SELECT o.id, o.vehicle_id, v.brand, v.model, o.customer_id, " +
                "COALESCE(o.manager_id, 0) as manager_id, o.final_price, " +
                "DATE_FORMAT(o.order_date, '%d.%m.%Y') as order_date " +
                "FROM orders o " +
                "JOIN vehicles v ON o.vehicle_id = v.id " +
                "WHERE o.customer_id = ? ORDER BY o.id DESC";
        try (Connection db = DatabaseHandler.getInstance().getConnection();
             PreparedStatement st = db.prepareStatement(sql)) {
            st.setInt(1, customerId);
            ResultSet res = st.executeQuery();
            while (res.next()) {
                myOrders.add(new OrderInfo(
                        res.getInt("id"),
                        res.getInt("vehicle_id"),
                        res.getString("brand"),
                        res.getString("model"),
                        res.getInt("customer_id"),
                        res.getInt("manager_id"),
                        res.getDouble("final_price"),
                        res.getString("order_date") != null ? res.getString("order_date") : "—"
                ));
            }
            return new Response(true, "История заказов получена", (java.io.Serializable) myOrders);
        } catch (Exception e) {
            return new Response(false, "Ошибка получения истории: " + e.getMessage(), null);
        }
    }

    // Все заказы (для администратора)
    public Response getAllOrders(Request request) {
        List<OrderInfo> allOrders = new ArrayList<>();
        String sql = "SELECT o.id, o.vehicle_id, v.brand, v.model, o.customer_id, " +
                "COALESCE(o.manager_id, 0) as manager_id, o.final_price, " +
                "DATE_FORMAT(o.order_date, '%d.%m.%Y') as order_date " +
                "FROM orders o " +
                "JOIN vehicles v ON o.vehicle_id = v.id " +
                "ORDER BY o.id DESC";
        try (Connection db = DatabaseHandler.getInstance().getConnection();
             PreparedStatement st = db.prepareStatement(sql)) {
            ResultSet res = st.executeQuery();
            while (res.next()) {
                allOrders.add(new OrderInfo(
                        res.getInt("id"),
                        res.getInt("vehicle_id"),
                        res.getString("brand"),
                        res.getString("model"),
                        res.getInt("customer_id"),
                        res.getInt("manager_id"),
                        res.getDouble("final_price"),
                        res.getString("order_date") != null ? res.getString("order_date") : "—"
                ));
            }
            return new Response(true, "Все заказы получены", (java.io.Serializable) allOrders);
        } catch (Exception e) {
            return new Response(false, "Ошибка получения заказов: " + e.getMessage(), null);
        }
    }
}
