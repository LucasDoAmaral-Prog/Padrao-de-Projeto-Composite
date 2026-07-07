import java.io.PrintStream;

/**
 * Component do padrão: permite tratar serviços e pacotes pelo mesmo contrato.
 */
public interface BudgetComponent {
    String code();

    String description();

    BudgetSnapshot snapshot();

    void printTo(PrintStream out, String indentation);
}
