import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Order(
        LocalDateTime timestamp,
        String company,
        BigDecimal weightKg
) {
}
