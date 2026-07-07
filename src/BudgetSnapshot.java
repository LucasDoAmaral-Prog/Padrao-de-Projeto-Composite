import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Métricas calculadas em um único percurso da árvore.
 */
public record BudgetSnapshot(
        BigDecimal plannedCost,
        BigDecimal actualCost,
        BigDecimal earnedValue) {

    private static final int CALCULATION_SCALE = 6;

    public BudgetSnapshot {
        plannedCost = Money.requireNonNegative(plannedCost, "custo planejado");
        actualCost = Money.requireNonNegative(actualCost, "custo realizado");
        earnedValue = Money.requireNonNegative(earnedValue, "valor agregado");
        if (earnedValue.compareTo(plannedCost) > 0) {
            throw new IllegalArgumentException("O valor agregado não pode superar o custo planejado");
        }
    }

    public BigDecimal progressPercent() {
        return ratio(earnedValue, plannedCost).multiply(new BigDecimal("100"));
    }

    public BigDecimal costPerformanceIndex() {
        return ratio(earnedValue, actualCost);
    }

    public BigDecimal costVariance() {
        return earnedValue.subtract(actualCost);
    }

    public static BudgetSnapshot zero() {
        return new BudgetSnapshot(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public BudgetSnapshot plus(BudgetSnapshot other) {
        return new BudgetSnapshot(
                plannedCost.add(other.plannedCost),
                actualCost.add(other.actualCost),
                earnedValue.add(other.earnedValue));
    }

    private static BigDecimal ratio(BigDecimal numerator, BigDecimal denominator) {
        if (denominator.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return numerator.divide(denominator, CALCULATION_SCALE, RoundingMode.HALF_UP);
    }
}
