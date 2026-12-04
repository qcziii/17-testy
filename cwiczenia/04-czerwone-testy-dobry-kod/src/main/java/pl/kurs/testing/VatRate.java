package pl.kurs.testing;

public enum VatRate {
    STANDARD(23), REDUCED(8), ZERO(0);

    private final int percent;

    VatRate(int percent) {
        this.percent = percent;
    }

    public int percent() {
        return percent;
    }
}
