package server;
import network.ClientThread;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ResourceBundle;

public class Server {
    private static int clientCount = 0;
    private static long lastClientConnectedTime = System.currentTimeMillis();
    public static void main(String[] args) {
        StartServer();
    }
    public static int getClientCount() { return clientCount; }
    private static void StartServer() {
        // Загрузка настроек из файла server.properties
        ResourceBundle bundle = ResourceBundle.getBundle("server");
        int serverPort = Integer.parseInt(bundle.getString("SERVER_PORT"));
        System.out.println("Сервер Автосалона запускается");
        try (ServerSocket serverSocket = new ServerSocket(serverPort)) {
            System.out.println("Сервер запущен на порте " + serverPort + "!");
            // фоновый поток для мониторинга активности
            StartMonitoring();
            while (true) {
                // Ожидание подключения клиента
                Socket clientAccepted = serverSocket.accept();
                synchronized (Server.class) { // Синхронизируем доступ к счетчику
                    clientCount++;
                    lastClientConnectedTime = System.currentTimeMillis();
                }
                System.out.println("Соединение установлено. Клиентов онлайн: " + clientCount);
                // новый поток для обслуживания клиента
                new Thread(new ClientThread(clientAccepted)).start();
            }
        } catch (Exception e) {
            System.err.println("Критическая ошибка сервера: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void StartMonitoring() {
        ResourceBundle bundle = ResourceBundle.getBundle("server");
        long monitoringInterval = Long.parseLong(bundle.getString("MONITORING_INTERVAL"));
        long shutdownTime = Long.parseLong(bundle.getString("SHUTDOWN_TIME"));
        // отдельный поток-монитор (лямбда-выражение)
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(monitoringInterval);
                    long currentTime = System.currentTimeMillis();
                    // Если клиентов нет долгое время — выкл
                    if (clientCount == 0 && (currentTime - lastClientConnectedTime) >= shutdownTime) {
                        System.out.println("Простой превышен. Сервер завершает работу.");
                        System.exit(0);
                    }
                    System.out.println("[Мониторинг] Текущее количество клиентов: " + clientCount);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }).start();
    }
    // Метод, который вызовет клиент, когда отключится
    public static synchronized void DecrementClientCount() {
        clientCount--;
        lastClientConnectedTime = System.currentTimeMillis(); // Обновление времени
    }
}
