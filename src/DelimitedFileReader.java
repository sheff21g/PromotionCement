import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
public class DelimitedFileReader {
    public List<Order> parse(Path filePath, String delimiter) throws IOException {
        List<Order> orders = new ArrayList<>();
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        String safeDelimiter = Pattern.quote(delimiter);

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split(safeDelimiter);
            if (parts.length != 3) {
                throw new IllegalArgumentException("Неверный формат строки: " + line);
            }

            LocalDateTime timestamp = LocalDateTime.parse(parts[0].trim());
            String company = parts[1].trim();
            BigDecimal weight = new BigDecimal(parts[2].trim());

            orders.add(new Order(timestamp, company, weight));
        }

        return orders;
    }
}