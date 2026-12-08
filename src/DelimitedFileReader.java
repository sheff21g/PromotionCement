import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class DelimitedFileReader {

    public List<Order> parse(Path filePath, String delimiter) throws IOException {
        List<Order> orders = new ArrayList<>();
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        String safeDelimiter = Pattern.quote(delimiter);
        String fileName = filePath.getFileName().toString();

        for (int i = 0; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String line = lines.get(i).trim();

            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split(safeDelimiter);
            if (parts.length != 3) {
                throw new IllegalArgumentException(String.format(
                        "Ошибка в файле '%s', строка %d: ожидалось 3 поля, но найдено %d. Содержимое: '%s'",
                        fileName, lineNumber, parts.length, line
                ));
            }

            LocalDateTime timestamp;
            try {
                timestamp = LocalDateTime.parse(parts[0].trim());
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException(String.format(
                        "Ошибка в файле '%s', строка %d: некорректный формат даты и времени '%s'",
                        fileName, lineNumber, parts[0].trim()
                ), e);
            }

            String company = parts[1].trim();
            if (company.isEmpty()) {
                throw new IllegalArgumentException(String.format(
                        "Ошибка в файле '%s', строка %d: не указано название компании",
                        fileName, lineNumber
                ));
            }

            BigDecimal weight;
            try {
                weight = new BigDecimal(parts[2].trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(String.format(
                        "Ошибка в файле '%s', строка %d: некорректное количество цемента '%s' (ожидается число)",
                        fileName, lineNumber, parts[2].trim()
                ), e);
            }

            if (weight.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(String.format(
                        "Ошибка в файле '%s', строка %d: количество цемента должно быть больше 0 (указано: %s)",
                        fileName, lineNumber, weight
                ));
            }

            orders.add(new Order(timestamp, company, weight));
        }

        return orders;
    }
}
