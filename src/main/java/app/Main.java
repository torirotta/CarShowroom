package app;
import database.DatabaseHandler;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        System.out.println("Запуск приложения Автосалон...");

        try {
            // Попытка получить соединение
            Connection connection = DatabaseHandler.getInstance().getConnection();
            if (connection != null) {
                System.out.println("База данных подключена успешно!");
            }
        } catch (Exception e) {
            System.out.println("Ошибка подключения!");
            // e.printStackTrace() выведет подробности ошибки, если она будет
            e.printStackTrace();
        }
    }
}
