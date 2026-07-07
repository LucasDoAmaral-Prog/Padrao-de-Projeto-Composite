import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

final class Money {
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    static BigDecimal amount(String value) {
        return new BigDecimal(value).setScale(2, RoundingMode.HALF_EVEN);
    }

    static BigDecimal quantity(String value) {
        return new BigDecimal(value);
    }

    static BigDecimal requireNonNegative(BigDecimal value, String field) {
        if (value == null || value.signum() < 0) {
            throw new IllegalArgumentException(field + " deve ser maior ou igual a zero");
        }
        return value;
    }

    static String format(BigDecimal value) {
        NumberFormat format = NumberFormat.getCurrencyInstance(PT_BR);
        return format.format(value.setScale(2, RoundingMode.HALF_EVEN))
                .replace('\u00A0', ' ');
    }

    private Money() {
    }
}
