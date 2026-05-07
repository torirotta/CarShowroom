package network;
import enums.Operation;
import lombok.*;
import java.io.Serializable;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
@NoArgsConstructor(force = true) // для корректной десериализации
public class Request implements Serializable {
    private static final long serialVersionUID = 1L; // Для стабильной сериализации
    @NonNull
    private Operation operation;
    private Object data; // Object, чтобы передавать любые классы
}
