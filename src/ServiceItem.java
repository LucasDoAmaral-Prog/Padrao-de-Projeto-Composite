import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Leaf do Composite: serviço mensurável sem componentes internos.
 */
public final class ServiceItem implements BudgetComponent {
    private final String code;
    private final String description;
    private final String unit;
    private final String priceReference;
    private final BigDecimal plannedQuantity;
    private final BigDecimal completedQuantity;
    private final BigDecimal unitCost;
    private final BigDecimal actualCost;

    public ServiceItem(
            String code,
            String description,
            String unit,
            String priceReference,
            BigDecimal plannedQuantity,
            BigDecimal completedQuantity,
            BigDecimal unitCost,
            BigDecimal actualCost) {
        this.code = requireText(code, "código");
        this.description = requireText(description, "descrição");
        this.unit = requireText(unit, "unidade");
        this.priceReference = requireText(priceReference, "referência de preço");
        this.plannedQuantity = Money.requireNonNegative(plannedQuantity, "quantidade planejada");
        this.completedQuantity = Money.requireNonNegative(completedQuantity, "quantidade executada");
        this.unitCost = Money.requireNonNegative(unitCost, "custo unitário");
        this.actualCost = Money.requireNonNegative(actualCost, "custo realizado");
        if (completedQuantity.compareTo(plannedQuantity) > 0) {
            throw new IllegalArgumentException("A quantidade executada não pode superar a planejada");
        }
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public String description() {
        return description;
    }

    public String unit() {
        return unit;
    }

    public String priceReference() {
        return priceReference;
    }

    public BigDecimal plannedQuantity() {
        return plannedQuantity;
    }

    public BigDecimal completedQuantity() {
        return completedQuantity;
    }

    public BigDecimal unitCost() {
        return unitCost;
    }

    public BigDecimal actualCost() {
        return actualCost;
    }

    @Override
    public BudgetSnapshot snapshot() {
        BigDecimal planned = plannedQuantity.multiply(unitCost);
        BigDecimal earned = completedQuantity.multiply(unitCost);
        return new BudgetSnapshot(planned, actualCost, earned);
    }

    @Override
    public void printTo(PrintStream out, String indentation) {
        Objects.requireNonNull(out, "out");
        BudgetSnapshot snapshot = snapshot();
        out.printf(
                "%s- %s | %s | %s de %s %s | planejado %s | realizado %s | avanço %.1f%%%n",
                indentation,
                code,
                description,
                completedQuantity.toPlainString(),
                plannedQuantity.toPlainString(),
                unit,
                Money.format(snapshot.plannedCost()),
                Money.format(snapshot.actualCost()),
                snapshot.progressPercent());
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " não pode ficar vazio");
        }
        return value.strip();
    }
}
