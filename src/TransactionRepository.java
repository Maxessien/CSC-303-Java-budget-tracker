import java.io.IOException;
import java.util.List;

/**
 * Where transactions are stored. BudgetManager depends only on this interface,
 * so CSV could be swapped for a database or JSON without touching any other class.
 */
public interface TransactionRepository {

    /** Loads every stored transaction. Returns an empty list if nothing has been stored yet. */
    List<Transaction> loadAll() throws IOException;

    /** Replaces everything stored with the given list. */
    void saveAll(List<Transaction> transactions) throws IOException;
}
