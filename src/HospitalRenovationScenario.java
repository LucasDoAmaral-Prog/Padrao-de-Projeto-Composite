/**
 * Cenário prático com projeto, etapas, pacotes e serviços de uma obra.
 * Os valores são fictícios.
 */
public final class HospitalRenovationScenario {
    public static WorkPackage create() {
        String reference = "SINAPI/SP - cenário didático, não usar em licitação";

        WorkPackage electrical = new WorkPackage("1.1", "Segurança elétrica e energia de emergência")
                .add(service("ELE-01", "Adequação de quadros elétricos", "un", reference,
                        "4", "3", "35000.00", "112000.00"))
                .add(service("ELE-02", "Circuitos críticos e tomadas hospitalares", "ponto", reference,
                        "120", "80", "800.00", "70000.00"));

        WorkPackage climate = new WorkPackage("1.2", "Climatização de áreas críticas")
                .add(service("CLIM-01", "Unidades de tratamento de ar", "un", reference,
                        "3", "1.5", "95000.00", "170000.00"))
                .add(service("CLIM-02", "Dutos para pressão controlada", "m", reference,
                        "400", "160", "450.00", "90000.00"));

        WorkPackage surgicalWing = new WorkPackage("1", "Modernização do centro cirúrgico")
                .add(electrical)
                .add(climate);

        WorkPackage accessibility = new WorkPackage("2", "Acessibilidade e circulação segura")
                .add(service("ACESS-01", "Corrimãos e barras de apoio", "m", reference,
                        "180", "180", "220.00", "40000.00"))
                .add(service("ACESS-02", "Sanitários acessíveis", "un", reference,
                        "6", "2", "18000.00", "42000.00"));

        return new WorkPackage("0", "Reforma do Hospital Municipal - Ala Cirúrgica")
                .add(surgicalWing)
                .add(accessibility);
    }

    private static ServiceItem service(
            String code,
            String description,
            String unit,
            String reference,
            String plannedQuantity,
            String completedQuantity,
            String unitCost,
            String actualCost) {
        return new ServiceItem(
                code,
                description,
                unit,
                reference,
                Money.quantity(plannedQuantity),
                Money.quantity(completedQuantity),
                Money.amount(unitCost),
                Money.amount(actualCost));
    }

    private HospitalRenovationScenario() {
    }
}
