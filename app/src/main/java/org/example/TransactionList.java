package org.example;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class TransactionList {

    private static final String FILE_NAME = "transactions.csv";
    private final CsvParser parser;
    private final CategoryList categories;
    private List<Transaction> transactions;

    TransactionList(Path dataDirectory, CategoryList categories) {
        this.categories = categories;
        parser = new CsvParser(
            dataDirectory.resolve(FILE_NAME).toAbsolutePath().toString(),
            List.of(
                new CsvFields("Category", false),
                new CsvFields("Amount", false),
                new CsvFields("Type", false),
                new CsvFields("Date", false),
                new CsvFields("Description", false),
                new CsvFields("ID", false)
            )
        );
        initializeFile();
        transactions = new ArrayList<>();
        for (Map<String, String> row : parser.load()) {
            Category category = categories.findByName(row.get("Category"))
                .orElseThrow(() -> new IllegalArgumentException(
                    "Unknown transaction category: " + row.get("Category")
                ));
            transactions.add(
                new Transaction(
                    Integer.parseInt(row.get("ID")),
                    row.get("Type"),
                    Double.parseDouble(row.get("Amount")),
                    category,
                    LocalDate.parse(row.get("Date")),
                    row.get("Description")
                )
            );
        }
    }

    List<Transaction> getAll() {
        return List.copyOf(transactions);
    }

    Optional<Transaction> findById(int id) {
        return transactions.stream()
            .filter(transaction -> transaction.id == id)
            .findFirst();
    }

    boolean update(Transaction updatedTransaction) {
        int index = indexOf(updatedTransaction.id);
        if (index < 0) return false;
        Category category = categories.findById(updatedTransaction.category.id)
            .orElseThrow(() -> new IllegalArgumentException("Unknown transaction category"));

        List<Transaction> updatedTransactions = new ArrayList<>(transactions);
        updatedTransactions.set(
            index,
            new Transaction(
                updatedTransaction.id,
                updatedTransaction.type,
                updatedTransaction.amount,
                category,
                updatedTransaction.date,
                updatedTransaction.description
            )
        );
        save(updatedTransactions);
        transactions = updatedTransactions;
        return true;
    }

    boolean delete(int id) {
        int index = indexOf(id);
        if (index < 0) return false;

        List<Transaction> updatedTransactions = new ArrayList<>(transactions);
        updatedTransactions.remove(index);
        save(updatedTransactions);
        transactions = updatedTransactions;
        return true;
    }

    boolean usesCategory(int id) {
        return transactions.stream()
            .anyMatch(transaction -> transaction.category.id == id);
    }

    void replaceCategory(Category replacement, boolean persist) {
        List<Transaction> updatedTransactions = new ArrayList<>(transactions.size());
        for (Transaction transaction : transactions) {
            updatedTransactions.add(
                transaction.category.id == replacement.id
                    ? new Transaction(
                        transaction.id,
                        transaction.type,
                        transaction.amount,
                        replacement,
                        transaction.date,
                        transaction.description
                    )
                    : transaction
            );
        }
        if (persist) save(updatedTransactions);
        transactions = updatedTransactions;
    }

    private int indexOf(int id) {
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).id == id) return i;
        }
        return -1;
    }

    private void initializeFile() {
        if (!parser.initCsvFile()) {
            throw new IllegalStateException("Could not initialize " + FILE_NAME);
        }
    }

    private void save(List<Transaction> records) {
        boolean saved = parser.saveToCsv(
            records.stream()
                .map(transaction -> Map.of(
                    "Category", transaction.category.name,
                    "Amount", Double.toString(transaction.amount),
                    "Type", transaction.type,
                    "Date", transaction.date.toString(),
                    "Description", transaction.description,
                    "ID", Integer.toString(transaction.id)
                ))
                .toList()
        );
        if (!saved) throw new IllegalStateException("Could not save " + FILE_NAME);
    }
}
