package controllers;

import database.DatabaseHandler;
import model.Order;
import network.Response;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class OrderController {
    // Создание заказа авто для покупателя
    public Response createOrder(network.Request request) {
        // объект Order со всеми ID
        Order order = (Order) request.getData();
        Connection db = null;

        try {
            db = DatabaseHandler.getInstance().getConnection();
            // Выкл автосохранение, начало транзакции
            db.setAutoCommit(false);
            // Создание записи о продаже
            String sqlOrder = "INSERT INTO orders (vehicle_id, customer_id, manager_id, final_price) VALUES (?, ?, ?, ?)";
            try (PreparedStatement stOrder = db.prepareStatement(sqlOrder)) {
                stOrder.setInt(1, order.GetVehicleID());
                stOrder.setInt(2, order.GetCustomerID());
                stOrder.setInt(3, order.GetManagerID());
                stOrder.setDouble(4, order.GetFinalPrice());
                stOrder.executeUpdate();
            }

            // Меняется статус автомобиля на "продан"
            String sqlVehicle = "UPDATE vehicles SET status = 'sold' WHERE id = ?";
            try (PreparedStatement stVehicle = db.prepareStatement(sqlVehicle)) {
                stVehicle.setInt(1, order.GetVehicleID());
                stVehicle.executeUpdate();
            }

            // Если всё прошло успешно, фиксируются изменения
            db.commit();
            System.out.println("Сделка по машине #" + order.GetVehicleID() + " успешно завершена.");
            return new Response(true, "Автомобиль успешно продан!", null);

        } catch (Exception e) {
            // Если была ошибка — откат назад через rollback
            if (db != null) {
                try { db.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            return new Response(false, "Ошибка транзакции: " + e.getMessage(), null);
        } finally {
            // Вкл режим автосохранения для других запросов
            if (db != null) {
                try { db.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }
    // Расчет прибыли для админа
    public Response getTotalProfit() {
        // SQL функция SUM считает сумму
        String sql = "SELECT SUM(final_price) as total FROM orders";
        try (Connection db = DatabaseHandler.getInstance().getConnection();
             PreparedStatement statement = db.prepareStatement(sql)) {

            ResultSet res = statement.executeQuery();

            if (res.next()) {
                double total = res.getDouble("total");
                return new Response(true, "Отчет сформирован", total);
            }
            return new Response(false, "Продаж пока нет", 0.0);
        } catch (Exception e) {
            return new Response(false, "Ошибка отчета: " + e.getMessage(), null);
        }
    }
    // Просмотр своих заказов
    public Response getMyOrders(network.Request request) {
        // в request.getData() должен лежать ID клиента
        int customerId = (int) request.getData();
        java.util.List<model.Order> myOrders = new java.util.ArrayList<>();

        // SQL запрос: все заказы конкретного пользователя
        String sql = "SELECT * FROM orders WHERE customer_id = ?";

        try (java.sql.Connection db = database.DatabaseHandler.getInstance().getConnection();
             java.sql.PreparedStatement st = db.prepareStatement(sql)) {

            st.setInt(1, customerId);
            java.sql.ResultSet res = st.executeQuery();

            while (res.next()) {
                myOrders.add(new model.Order(
                        res.getInt("id"),
                        res.getInt("vehicle_id"),
                        res.getInt("customer_id"),
                        res.getInt("manager_id"),
                        res.getDouble("final_price")
                ));
            }
            return new Response(true, "Ваша история заказов получена", (java.io.Serializable) myOrders);
        } catch (Exception e) {
            return new Response(false, "Ошибка получения истории: " + e.getMessage(), null);
        }
    }
}
