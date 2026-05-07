package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseHandler {
    // создаем один объект на всё приложение (Паттерн Singleton)
    private static DatabaseHandler instance;
    private Connection dbConnection;

    // Скрытый конструктор, чтобы никто не мог написать new DatabaseHandler()
    private DatabaseHandler() {}

    public static synchronized DatabaseHandler getInstance() {
        if (instance == null) {
            instance = new DatabaseHandler();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        // Данные для подключения
        String connectionString = "jdbc:mysql://localhost:3306/car_showroom";
        String dbUser = "root";
        String dbPass = "mysql15To_";

        if (dbConnection == null || dbConnection.isClosed()) {
            try {
                // Загрузка драйвера
                Class.forName("com.mysql.cj.jdbc.Driver");
                dbConnection = DriverManager.getConnection(connectionString, dbUser, dbPass);
            } catch (ClassNotFoundException e) {
                System.out.println("Не найден драйвер MySQL!");
                e.printStackTrace();
            }
        }
        return dbConnection;
    }
}