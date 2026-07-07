import java.math.BigDecimal;

public final class Main {
    public static void main(String[] args) {
        // Antes: Object, instanceof e cálculos repetidos.
        BudgetSnapshot before = BeforeComposite.calculateScenario();

        // Depois: cliente depende apenas de BudgetComponent.
        BudgetComponent project = HospitalRenovationScenario.create();
        BudgetSnapshot total = project.snapshot();

        // Confirma que a refatoração preservou o comportamento.
        verifySameResult(before, total);

        printTitle();
        printSourceMap();
        printInputs(project);
        printInitialProblem();
        printCompositeSolution();
        printComparison(before, total);
        printTree(project);
        printIndicators(total);
        printCareNotes();

        // Resultado: menor acoplamento e maior coesão, extensibilidade e manutenção.
    }

    private static void printTitle() {
        section("EXEMPLO GUIADO - PADRÃO COMPOSITE");
        System.out.println("Sistema: acompanhamento de orçamento de uma reforma hospitalar.");
        System.out.println("Objetivo: calcular custo planejado, custo realizado e avanço em uma estrutura com pacotes e serviços.");
    }

    private static void printSourceMap() {
        section("MAPA RÁPIDO DOS ARQUIVOS");
        System.out.println("- HospitalRenovationScenario.java: cadastra as entradas e monta a árvore da obra.");
        System.out.println("- BeforeComposite.java: mostra a versão inicial, com Object, List<Object> e instanceof.");
        System.out.println("- BudgetComponent.java: contrato comum do Composite.");
        System.out.println("- ServiceItem.java: serviço final, também chamado de Leaf.");
        System.out.println("- WorkPackage.java: pacote composto, também chamado de Composite.");
        System.out.println("- BudgetSnapshot.java: guarda PV, AC, EV e calcula indicadores.");
        System.out.println("- Money.java: trata valores monetários com BigDecimal.");
        System.out.println("- Main.java: executa, compara antes/depois e imprime esta explicação.");
    }

    private static void printInputs(BudgetComponent project) {
        section("1) ENTRADAS DO SISTEMA");
        System.out.println("Legenda dos códigos fixos usados no exemplo:");
        System.out.println("- ELE = elétrica");
        System.out.println("- CLIM = climatização");
        System.out.println("- ACESS = acessibilidade");
        System.out.println("O número identifica a ordem do serviço dentro daquela área.");
        System.out.println();
        System.out.println("Cada serviço recebe quatro dados principais:");
        System.out.println("- quantidade planejada");
        System.out.println("- quantidade executada");
        System.out.println("- custo unitário");
        System.out.println("- custo real já gasto");
        System.out.println();
        System.out.println("No código, essas entradas preenchem variáveis de ServiceItem:");
        System.out.println("- code, description e unit identificam o serviço");
        System.out.println("- plannedQuantity guarda a quantidade planejada");
        System.out.println("- completedQuantity guarda a quantidade executada");
        System.out.println("- unitCost guarda o custo unitário");
        System.out.println("- actualCost guarda o custo real");
        System.out.println("Essas variáveis são preenchidas em HospitalRenovationScenario.java nas chamadas service(...).");
        System.out.println();
        System.out.println("Com esses dados o sistema calcula:");
        System.out.println("- PV: custo planejado = quantidade planejada x custo unitário");
        System.out.println("- EV: valor agregado = quantidade executada x custo unitário");
        System.out.println("- AC: custo realizado = gasto informado no serviço");
        System.out.println();
        System.out.println("Entradas cadastradas no exemplo:");
        printServiceInputs(project);
    }

    private static void printServiceInputs(BudgetComponent component) {
        if (component instanceof WorkPackage workPackage) {
            for (BudgetComponent child : workPackage.children()) {
                printServiceInputs(child);
            }
            return;
        }

        if (component instanceof ServiceItem service) {
            System.out.printf("- %s | %s%n", service.code(), service.description());
            System.out.printf("  planejado: %s %s | executado: %s %s | custo unit.: %s | custo real: %s%n",
                    quantity(service.plannedQuantity()),
                    service.unit(),
                    quantity(service.completedQuantity()),
                    service.unit(),
                    Money.format(service.unitCost()),
                    Money.format(service.actualCost()));
        }
    }

    private static void printInitialProblem() {
        section("2) PROBLEMA DA VERSÃO INICIAL");
        System.out.println("A obra naturalmente forma uma árvore: projeto > pacotes > serviços.");
        System.out.println("Na versão antes do padrão, essa árvore era tratada com Object e List<Object>.");
        System.out.println("Isso obrigava o código a usar instanceof e a repetir percursos para cada cálculo.");
        System.out.println("Consequência: alto acoplamento, baixa segurança de tipos e manutenção mais difícil.");
    }

    private static void printCompositeSolution() {
        section("3) PADRÃO APLICADO");
        System.out.println("Padrão escolhido: Composite, categoria estrutural.");
        System.out.println("Ideia: tratar serviço simples e pacote composto pelo mesmo contrato.");
        System.out.println("- Component: BudgetComponent");
        System.out.println("- Leaf: ServiceItem, serviço sem filhos");
        System.out.println("- Composite: WorkPackage, pacote que contém serviços ou outros pacotes");
        System.out.println("- Client: Main, usa BudgetComponent sem conhecer a estrutura interna");
    }

    private static void printComparison(BudgetSnapshot before, BudgetSnapshot total) {
        section("4) COMPARAÇÃO DA REFATORAÇÃO");
        System.out.println("Antes: Object, instanceof e três percursos separados para PV, AC e EV.");
        System.out.println("Depois: BudgetComponent, polimorfismo e um snapshot recursivo.");
        System.out.printf("Resultado preservado: planejado %s | realizado %s | avanço %.1f%%%n",
                Money.format(total.plannedCost()),
                Money.format(total.actualCost()),
                total.progressPercent());
        System.out.printf("Validação: antes e depois retornam o mesmo PV, AC e EV? %s%n",
                sameResultText(before, total));
    }

    private static void printTree(BudgetComponent project) {
        section("5) RESULTADO GERADO PELO SISTEMA");
        System.out.println("Abaixo, o mesmo cálculo funciona para a obra inteira, para pacotes intermediários e para serviços finais.");
        System.out.println();
        project.printTo(System.out, "");
    }

    private static void printIndicators(BudgetSnapshot total) {
        section("6) LEITURA DOS INDICADORES");
        System.out.printf("PV - custo planejado total: %s%n", Money.format(total.plannedCost()));
        System.out.printf("AC - custo realizado total: %s%n", Money.format(total.actualCost()));
        System.out.printf("EV - valor agregado: %s%n", Money.format(total.earnedValue()));
        System.out.printf("CV - variação de custo (EV - AC): %s%n", Money.format(total.costVariance()));
        System.out.printf("CPI - índice de desempenho de custo (EV / AC): %.3f%n", total.costPerformanceIndex());
        if (total.costPerformanceIndex().compareTo(Money.quantity("1")) < 0) {
            System.out.println("Alerta: CPI menor que 1 indica que o custo realizado está acima do valor entregue.");
        }
    }

    private static void printCareNotes() {
        section("7) BENEFÍCIOS E CUIDADOS");
        System.out.println("Melhorou: baixo acoplamento, alta coesão, flexibilidade e facilidade para criar novos pacotes.");
        System.out.println("Use com cuidado quando a estrutura não for hierárquica ou quando o Composite esconder regras diferentes demais entre os objetos.");
    }

    private static void verifySameResult(BudgetSnapshot before, BudgetSnapshot after) {
        boolean samePlanned = before.plannedCost().compareTo(after.plannedCost()) == 0;
        boolean sameActual = before.actualCost().compareTo(after.actualCost()) == 0;
        boolean sameEarned = before.earnedValue().compareTo(after.earnedValue()) == 0;

        if (!samePlanned || !sameActual || !sameEarned) {
            throw new IllegalStateException("A refatoração alterou o resultado do orçamento");
        }
    }

    private static String sameResultText(BudgetSnapshot before, BudgetSnapshot after) {
        boolean samePlanned = before.plannedCost().compareTo(after.plannedCost()) == 0;
        boolean sameActual = before.actualCost().compareTo(after.actualCost()) == 0;
        boolean sameEarned = before.earnedValue().compareTo(after.earnedValue()) == 0;
        return samePlanned && sameActual && sameEarned ? "sim" : "não";
    }

    private static String quantity(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("=".repeat(title.length()));
        System.out.println(title);
        System.out.println("=".repeat(title.length()));
    }

    private Main() {
    }
}
