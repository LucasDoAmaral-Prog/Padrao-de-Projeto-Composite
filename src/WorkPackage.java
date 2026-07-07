import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Composite: agrega serviços e outros pacotes recursivamente.
 * A validação de inclusão evita duplicatas e ciclos.
 */
public final class WorkPackage implements BudgetComponent {
    private final String code;
    private final String description;
    private final List<BudgetComponent> children = new ArrayList<>();

    public WorkPackage(String code, String description) {
        if (code == null || code.isBlank() || description == null || description.isBlank()) {
            throw new IllegalArgumentException("Código e descrição são obrigatórios");
        }
        this.code = code.strip();
        this.description = description.strip();
    }

    public WorkPackage add(BudgetComponent child) {
        Objects.requireNonNull(child, "child");

        if (children.contains(child)) {
            throw new IllegalArgumentException("O componente já pertence a este pacote");
        }

        if (child == this || containsIdentity(child, this, newIdentitySet())) {
            throw new IllegalArgumentException("A inclusão criaria um ciclo na árvore do orçamento");
        }
        children.add(child);
        return this;
    }

    public boolean remove(BudgetComponent child) {
        return children.remove(child);
    }

    public List<BudgetComponent> children() {
        return List.copyOf(children);
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public String description() {
        return description;
    }

    @Override
    public BudgetSnapshot snapshot() {
        BudgetSnapshot total = BudgetSnapshot.zero();
        for (BudgetComponent child : children) {
            // Polimorfismo: não é necessário verificar o tipo do filho.
            total = total.plus(child.snapshot());
        }
        return total;
    }

    @Override
    public void printTo(PrintStream out, String indentation) {
        Objects.requireNonNull(out, "out");
        BudgetSnapshot snapshot = snapshot();
        out.printf(
                "%s+ %s | %s | planejado %s | realizado %s | avanço %.1f%%%n",
                indentation,
                code,
                description,
                Money.format(snapshot.plannedCost()),
                Money.format(snapshot.actualCost()),
                snapshot.progressPercent());
        for (BudgetComponent child : children) {
            child.printTo(out, indentation + "  ");
        }
    }

    private static boolean containsIdentity(
            BudgetComponent current,
            BudgetComponent target,
            Set<BudgetComponent> visited) {
        if (current == target) {
            return true;
        }
        if (!visited.add(current) || !(current instanceof WorkPackage workPackage)) {
            return false;
        }
        for (BudgetComponent child : workPackage.children) {
            if (containsIdentity(child, target, visited)) {
                return true;
            }
        }
        return false;
    }

    private static Set<BudgetComponent> newIdentitySet() {
        return Collections.newSetFromMap(new IdentityHashMap<>());
    }
}
