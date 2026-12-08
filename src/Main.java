import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        List<OrderSource> sources = List.of(
                new PipeTxtOrderAdapter(Path.of("discount_day.txt"))
        );

        try {
            CementCalculator calculator = new CementCalculator(
                    new BigDecimal("10"),
                    new BigDecimal("50"),
                    new BigDecimal("5")
            );

            Map<String, BigDecimal> totals = calculator.calculateTotals(sources);
            calculator.saveReport(totals, Path.of("result.txt"));
            System.out.println("Готово! Результат записан в result.txt");

        } catch (IllegalArgumentException e) {
            System.err.println("Ошибка данных или параметров: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Ошибка при работе с файлами: " + e.getMessage());
        }
    }
}