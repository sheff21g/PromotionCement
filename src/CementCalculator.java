import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CementCalculator {
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final BigDecimal pricePerKg;
    private final BigDecimal initialDiscount;
    private final BigDecimal discountStep;

    public CementCalculator(
            BigDecimal pricePerKg,
            BigDecimal initialDiscountPercent,
            BigDecimal discountStepPercent
    ) {
        if (pricePerKg == null || initialDiscountPercent == null || discountStepPercent == null) {
            throw new IllegalArgumentException("Параметры акции не могут быть null");
        }
        if (pricePerKg.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Цена за кг должна быть положительной. Передано: " + pricePerKg);
        }
        if (initialDiscountPercent.compareTo(BigDecimal.ZERO) < 0
                || initialDiscountPercent.compareTo(HUNDRED) > 0) {
            throw new IllegalArgumentException(
                    "Стартовая скидка должна быть от 0 до 100%. Передано: " + initialDiscountPercent
            );
        }
        if (discountStepPercent.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Шаг уменьшения скидки не может быть отрицательным. Передано: " + discountStepPercent
            );
        }

        this.pricePerKg = pricePerKg;
        this.initialDiscount = initialDiscountPercent.divide(HUNDRED, 6, RoundingMode.HALF_UP);
        this.discountStep = discountStepPercent.divide(HUNDRED, 6, RoundingMode.HALF_UP);
    }

    public Map<String, BigDecimal> calculateTotals(List<OrderSource> sources) throws IOException {
        List<Order> allOrders = new ArrayList<>();
        for (OrderSource source : sources) {
            allOrders.addAll(source.getOrders());
        }

        allOrders.sort(Comparator.comparing(Order::timestamp));

        Map<String, BigDecimal> companyTotals = new LinkedHashMap<>();
        BigDecimal currentDiscount = initialDiscount;

        for (Order order : allOrders) {
            BigDecimal multiplier = BigDecimal.ONE.subtract(currentDiscount);
            BigDecimal orderCost = order.weightKg()
                    .multiply(pricePerKg)
                    .multiply(multiplier);

            companyTotals.merge(order.company(), orderCost, BigDecimal::add);

            currentDiscount = currentDiscount.subtract(discountStep).max(BigDecimal.ZERO);
        }

        return companyTotals;
    }

    public void saveReport(Map<String, BigDecimal> totals, Path outputPath) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : totals.entrySet()) {
            BigDecimal formatted = entry.getValue()
                    .setScale(2, RoundingMode.HALF_UP)
                    .stripTrailingZeros();
            lines.add(entry.getKey() + " - " + formatted.toPlainString());
        }
        Files.write(outputPath, lines, StandardCharsets.UTF_8);
    }
}