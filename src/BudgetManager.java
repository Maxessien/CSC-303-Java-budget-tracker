import java.io.IOException;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Business logic: add, remove, filter and group transactions. Keeps the list sorted by date.
 *
 * Every change is saved first and only applied in memory if the save succeeded,
 * so the in-memory list and the file on disk can never disagree.
 */
public class BudgetManager {
    private static final Comparator<Transaction> BY_DATE = Comparator.comparing(Transaction::getDate);

    private final TransactionRepository repository;
    private final List<Transaction> transactions;

    public BudgetManager(TransactionRepository repository) throws IOException {
        this.repository = Objects.requireNonNull(repository, "Repository cannot be null.");
        this.transactions = new ArrayList<>(repository.loadAll());
        this.transactions.sort(BY_DATE); // stable sort: same-day entries keep their order
    }

    public void add(Transaction transaction) throws IOException {
        Objects.requireNonNull(transaction, "Transaction cannot be null.");
        List<Transaction> updated = new ArrayList<>(transactions);
        updated.add(transaction);
        updated.sort(BY_DATE);
        commit(updated);
    }

    /** Removes the transaction at the given 0-based position of getAll() and returns it. */
    public Transaction remove(int index) throws IOException {
        if (index < 0 || index >= transactions.size()) {
            throw new IndexOutOfBoundsException("No transaction at position " + (index + 1) + ".");
        }
        List<Transaction> updated = new ArrayList<>(transactions);
        Transaction removed = updated.remove(index);
        commit(updated);
        return removed;
    }

    /** A read-only snapshot, sorted by date. */
    public List<Transaction> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(transactions));
    }

    public List<Transaction> getByMonth(YearMonth month) {
        Objects.requireNonNull(month, "Month cannot be null.");
        return transactions.stream()
                .filter(t -> YearMonth.from(t.getDate()).equals(month))
                .collect(Collectors.toList());
    }

    /** Groups transactions by category (categories appear in enum order). */
    public static Map<Category, List<Transaction>> groupByCategory(List<Transaction> source) {
        return source.stream().collect(Collectors.groupingBy(
                Transaction::getCategory,
                () -> new EnumMap<>(Category.class),
                Collectors.toList()));
    }

    /** Sum per category, counting only transactions of the given type. */
    public static Map<Category, BigDecimal> totalsByCategory(List<Transaction> source, TransactionType type) {
        return source.stream()
                .filter(t -> t.getType() == type)
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        () -> new EnumMap<>(Category.class),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)));
    }

    public static BigDecimal total(List<Transaction> source, TransactionType type) {
        return source.stream()
                .filter(t -> t.getType() == type)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Income minus expenses. */
    public static BigDecimal balance(List<Transaction> source) {
        return total(source, TransactionType.INCOME).subtract(total(source, TransactionType.EXPENSE));
    }

    private void commit(List<Transaction> updated) throws IOException {
        repository.saveAll(updated);
        transactions.clear();
        transactions.addAll(updated);
    }
}
