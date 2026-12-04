package pl.kurs.testing;

import java.math.BigDecimal;

public record InvoiceLine(String product, BigDecimal unitPrice, int quantity, VatRate vat) {
}
