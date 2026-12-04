package pl.kurs.testing;

/**
 * A simple bank account. Amounts are in grosze (1 zł = 100), so there are no rounding problems.
 */
public class BankAccount {

    private final String owner;
    private long balance;

    public BankAccount(String owner) {
        if (owner == null || owner.isBlank()) {
            throw new IllegalArgumentException("Właściciel jest wymagany");
        }
        this.owner = owner;
    }

    public String getOwner() {
        return owner;
    }

    public long getBalance() {
        return balance;
    }

    public void deposit(long amount) {
        requirePositive(amount);
        balance += amount;
    }

    public void withdraw(long amount) {
        requirePositive(amount);
        if (amount >= balance) {
            throw new InsufficientFundsException(amount - balance);
        }
        balance -= amount;
    }

    public void transferTo(BankAccount target, long amount) {
        if (target == this) {
            throw new IllegalArgumentException("Nie można przelać pieniędzy na to samo konto");
        }
        withdraw(amount);
        target.deposit(amount);
    }

    private static void requirePositive(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Kwota musi być dodatnia");
        }
    }
}
