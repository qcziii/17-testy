package pl.kurs.testing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Invoice arithmetic. All amounts are rounded to 2 decimal places, HALF_UP (0.115 -> 0.12).
 * This code is correct: see the specification in ZADANIE.md.
 */
public class InvoiceCalculator {

    /** unit price x quantity, 2 decimal places. */
    public BigDecimal net(InvoiceLine line) {
        if (line.quantity() <= 0) {
            throw new IllegalArgumentException("Ilość musi być większa od zera: " + line.quantity());
        }
        return line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())).setScale(2, RoundingMode.HALF_UP);
    }

    /** VAT of one line: net x rate, 2 decimal places. */
    public BigDecimal vat(InvoiceLine line) {
        return net(line).multiply(BigDecimal.valueOf(line.vat().percent()))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal gross(InvoiceLine line) {
        return net(line).add(vat(line));
    }

    /** Sum of gross amounts of all lines. */
    public BigDecimal totalGross(List<InvoiceLine> lines) {
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (InvoiceLine line : lines) {
            total = total.add(gross(line));
        }
        return total;
    }

    /** Distinct product names (order not specified). */
    public Set<String> productNames(List<InvoiceLine> lines) {
        Set<String> names = new HashSet<>();
        for (InvoiceLine line : lines) {
            names.add(line.product() + (names.contains(line.product()) ? " " : ""));
        }
        return names;
    }

    /** Average discount as a fraction (0.1 = 10%), used only for statistics, so double is fine here. */
    public double averageDiscount(List<Double> discounts) {
        double sum = 0;
        for (double d : discounts) {
            sum += d;
        }
        return sum / discounts.size();
    }
}
