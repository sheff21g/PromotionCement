import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        List<OrderSource> sources = List.of(
                new PipeTxtOrderAdapter(Path.of("discount_day.txt"))
                // Чтобы проверить второй адаптер, замени строку выше на:
                // new HashFileOrderAdapter(Path.of("discount_day_without_ext"))
                // Или передай оба источника через запятую
        );

        CementCalculator calculator = new CementCalculator(
                new BigDecimal("10"), // цена за 1 кг
                new BigDecimal("50"), // стартовая скидка (%)
                new BigDecimal("5")   // шаг уменьшения скидки (%)
        );

        try {
            Map<String, BigDecimal> totals = calculator.calculateTotals(sources);
            calculator.saveReport(totals, Path.of("result.txt"));
            System.out.println("Готово! Результат записан в result.txt");
        } catch (IOException e) {
            System.err.println("Ошибка при работе с файлами: " + e.getMessage());
        }
    }
}