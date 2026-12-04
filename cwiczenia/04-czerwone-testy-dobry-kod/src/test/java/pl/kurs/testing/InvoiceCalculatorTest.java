package pl.kurs.testing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InvoiceCalculatorTest {

    private final InvoiceCalculator calculator = new InvoiceCalculator();

    @Test
    @DisplayName("wartość netto pozycji to cena razy ilość")
    void netIsPriceTimesQuantity() {
        InvoiceLine line = new InvoiceLine("Kawa", new BigDecimal("12.30"), 2, VatRate.STANDARD);

        assertEquals(new BigDecimal("24.6"), calculator.net(line));
    }

    @Test
    @DisplayName("VAT 23% od 24.60 to 5.66")
    void standardVat() {
        InvoiceLine line = new InvoiceLine("Kawa", new BigDecimal("12.30"), 2, VatRate.STANDARD);

        assertEquals(new BigDecimal(5.66), calculator.vat(line));
    }

    @Test
    @DisplayName("VAT jest zaokrąglany HALF_UP: 23% od 0.50 to 0.12")
    void vatRoundingHalfUp() {
        InvoiceLine line = new InvoiceLine("Guma", new BigDecimal("0.50"), 1, VatRate.STANDARD);

        assertEquals(new BigDecimal("0.11"), calculator.vat(line));
    }

    @Test
    @DisplayName("VAT 8% od chleba")
    void reducedVat() {
        InvoiceLine line = new InvoiceLine("Chleb", new BigDecimal("6.50"), 3, VatRate.REDUCED);

        assertEquals(new BigDecimal("1.56"), calculator.vat(line));
        assertEquals(new BigDecimal("21.06"), calculator.gross(line));
    }

    @Test
    @DisplayName("suma brutto faktury")
    void totalGross() {
        List<InvoiceLine> lines = List.of(
                new InvoiceLine("Kawa", new BigDecimal("12.30"), 2, VatRate.STANDARD),
                new InvoiceLine("Chleb", new BigDecimal("6.50"), 3, VatRate.REDUCED),
                new InvoiceLine("Książka", new BigDecimal("39.99"), 1, VatRate.ZERO));

        assertEquals(new BigDecimal("91.31"), calculator.totalGross(lines));
    }

    @Test
    @DisplayName("nazwy produktów bez powtórzeń")
    void productNames() {
        List<InvoiceLine> lines = List.of(
                new InvoiceLine("Kawa", new BigDecimal("12.30"), 1, VatRate.STANDARD),
                new InvoiceLine("Herbata", new BigDecimal("9.99"), 1, VatRate.STANDARD),
                new InvoiceLine("Cukier", new BigDecimal("4.20"), 1, VatRate.REDUCED),
                new InvoiceLine("Kawa", new BigDecimal("12.30"), 2, VatRate.STANDARD));

        assertEquals(List.of("Kawa", "Herbata", "Cukier"), new ArrayList<>(calculator.productNames(lines)));
    }

    @Test
    @DisplayName("średni rabat")
    void averageDiscount() {
        assertEquals(0.2, calculator.averageDiscount(List.of(0.1, 0.2, 0.3)));
    }

    @Test
    @DisplayName("ilość 0 jest odrzucana z komunikatem")
    void zeroQuantityRejected() {
        InvoiceLine line = new InvoiceLine("Kawa", new BigDecimal("12.30"), 0, VatRate.STANDARD);

        var ex = assertThrows(IllegalStateException.class, () -> calculator.net(line));
        assertEquals("Ilość musi być dodatnia", ex.getMessage());
    }
}
