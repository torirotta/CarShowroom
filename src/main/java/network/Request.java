package network;

import enums.Operation;
import lombok.*;
import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Request implements Serializable {
    private static final long serialVersionUID = 1L;

    private Operation operation; // Что хотим сделать
    private Object data;        // Основные данные (например, ID машины или марка)
    private Object additionalData; // КТО это делает (сюда кладем User)

    // Удобный конструктор, если нам не нужны доп. данные
    public Request(Operation operation, Object data) {
        this.operation = operation;
        this.data = data;
    }
}
