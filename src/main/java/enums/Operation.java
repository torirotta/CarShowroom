package enums;

public enum Operation {
    // Пользователи и доступ
    LOGIN,
    REGISTER,
    GET_ALL_USERS,
    GET_ALL_MANAGERS,
    GET_CUSTOMER_BY_USER_ID,
    UPDATE_USER_PROFILE,
    DELETE_USER,
    ADD_MANAGER,

    // Транспорт
    GET_ALL_VEHICLES,
    GET_VEHICLE_BY_FILTER,
    ADD_VEHICLE,
    UPDATE_VEHICLE,
    DELETE_VEHICLE,
    GET_RESERVED_VEHICLES,
    RESERVE_VEHICLE,

    // Заказы и бизнес-логика
    CREATE_ORDER,
    GET_MY_ORDERS,
    GET_ALL_ORDERS,
    GET_TOTAL_PROFIT,
    APPROVE_ORDER,
    REJECT_ORDER,

    // Системные
    DISCONNECT
}
