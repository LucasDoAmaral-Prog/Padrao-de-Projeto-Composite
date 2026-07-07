import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * Versão inicial do problema, antes da aplicação do Composite.
 * Usa Object, instanceof e três percursos repetidos. Isso gera acoplamento,
 * pouca segurança de tipos e maior custo de manutenção.
 */
public final class BeforeComposite {
    private record Service(
            BigDecimal plannedQuantity,
            BigDecimal completedQuantity,
            BigDecimal unitCost,
            BigDecimal actualCost) {
    }

    private record Package(List<Object> children) {
    }

    /** Monta o mesmo cenário usado pela solução refatorada. */
    public static BudgetSnapshot calculateScenario() {
        Object electrical = pack(
                service("4", "3", "35000.00", "112000.00"),
                service("120", "80", "800.00", "70000.00"));

        Object climate = pack(
                service("3", "1.5", "95000.00", "170000.00"),
                service("400", "160", "450.00", "90000.00"));

        Object surgicalWing = pack(electrical, climate);

        Object accessibility = pack(
                service("180", "180", "220.00", "40000.00"),
                service("6", "2", "18000.00", "42000.00"));

        Object project = pack(surgicalWing, accessibility);

        // Cada métrica percorre a árvore separadamente.
        return new BudgetSnapshot(
                plannedCost(project),
                actualCost(project),
                earnedValue(project));
    }

    private static BigDecimal plannedCost(Object node) {
        if (node instanceof Service service) {
            return service.plannedQuantity().multiply(service.unitCost());
        }
        if (node instanceof Package workPackage) {
            BigDecimal total = BigDecimal.ZERO;
            for (Object child : workPackage.children()) {
                total = total.add(plannedCost(child));
            }
            return total;
        }
        throw unsupported(node);
    }

    private static BigDecimal actualCost(Object node) {
        if (node instanceof Service service) {
            return service.actualCost();
        }
        if (node instanceof Package workPackage) {
            BigDecimal total = BigDecimal.ZERO;
            for (Object child : workPackage.children()) {
                total = total.add(actualCost(child));
            }
            return total;
        }
        throw unsupported(node);
    }

    private static BigDecimal earnedValue(Object node) {
        if (node instanceof Service service) {
            return service.completedQuantity().multiply(service.unitCost());
        }
        if (node instanceof Package workPackage) {
            BigDecimal total = BigDecimal.ZERO;
            for (Object child : workPackage.children()) {
                total = total.add(earnedValue(child));
            }
            return total;
        }
        throw unsupported(node);
    }

    private static Service service(
            String plannedQuantity,
            String completedQuantity,
            String unitCost,
            String actualCost) {
        return new Service(
                Money.quantity(plannedQuantity),
                Money.quantity(completedQuantity),
                Money.amount(unitCost),
                Money.amount(actualCost));
    }

    private static Package pack(Object... children) {
        return new Package(Arrays.asList(children));
    }

    private static IllegalArgumentException unsupported(Object node) {
        String type = node == null ? "null" : node.getClass().getName();
        return new IllegalArgumentException("Tipo não suportado na versão inicial: " + type);
    }

    private BeforeComposite() {
    }
}
