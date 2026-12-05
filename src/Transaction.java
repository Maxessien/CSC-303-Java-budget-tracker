import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * One income or expense entry. Immutable: once created and validated it can never be in a bad state,
 * so no other class needs to re-check it.
 *
 * Money is a BigDecimal (never double) so totals are exact, with at most 2 decimal places.
 */
public final class Transaction {
    private final LocalDate date;
    private final TransactionType type;
    private final Category category;
    private final BigDecimal amount;
    private final String description;

    public Transaction(LocalDate date, TransactionType type, Category category,
                       BigDecimal amount, String description) {
        this.date = Objects.requireNonNull(date, "Date cannot be null.");
        this.type = Objects.requireNonNull(type, "Type cannot be null.");
        this.category = Objects.requireNonNull(category, "Category cannot be null.");
        this.amount = normalizeAmount(amount);
        // Line breaks would break the one-transaction-per-line CSV format, so flatten them.
        this.description = description == null
                ? ""
                : description.replaceAll("[\\r\\n]+", " ").trim();
    }

    /**
     * Checks an amount and returns it with exactly 2 decimal places.
     * Rejects null, zero, negatives and more than 2 decimal places (money is never silently rounded).
     */
    public static BigDecimal normalizeAmount(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount cannot be empty.");
        }
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Amount can have at most 2 decimal places.");
        }
        return amount.setScale(2);
    }

    public LocalDate getDate() { return date; }
    public TransactionType getType() { return type; }
    public Category getCategory() { return category; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Transaction)) return false;
        Transaction t = (Transaction) o;
        return date.equals(t.date) && type == t.type && category == t.category
                && amount.equals(t.amount) && description.equals(t.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date, type, category, amount, description);
    }

    @Override
    public String toString() {
        return date + " | " + type + " | " + category + " | " + amount.toPlainString() + " | " + description;
    }
}
