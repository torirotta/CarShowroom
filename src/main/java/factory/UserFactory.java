package factory;
import model.*;

public class UserFactory {
    // Метод возвращает абстрактного User, но внутри создает конкретного наследника
    public static User createUser(int id, String login, String password, int roleId) {
        if (roleId == 1) {
            return new Admin(id, login, password);
        } else if (roleId == 2) {
            return new Manager(id, login, password);
        } else if (roleId == 3) {
            return new ClientUser(id, login, password);
        } else {
            // анонимный гость, у которого нет данных в базе
            return new Guest();
        }
    }
}
