package enums;

public enum Operation {
    // Пользователи и доступ
    LOGIN,
    REGISTER,
    GET_ALL_USERS,
    UPDATE_USER_PROFILE,
    DELETE_USER,

    // Транспорт
    GET_ALL_VEHICLES,
    GET_VEHICLE_BY_FILTER,
    ADD_VEHICLE,
    UPDATE_VEHICLE,
    DELETE_VEHICLE,

    // Заказы и бизнес-логика
    CREATE_ORDER,
    GET_MY_ORDERS,
    GET_TOTAL_PROFIT,

    // Системные
    DISCONNECT
}
