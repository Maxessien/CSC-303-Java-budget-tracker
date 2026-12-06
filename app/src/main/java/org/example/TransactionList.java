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
    private List<Transaction> transactions;
    private int lastId = 0;

    TransactionList(Path dataDirectory, CategoryList categories) {
        parser = new CsvParser(
            dataDirectory.resolve(FILE_NAME).toAbsolutePath().toString(),
            List.of(
                new CsvFields("Category ID", false),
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
            int id = Integer.parseInt(row.get("ID"));
            if (id > lastId) lastId = id;
            transactions.add(
                new Transaction(
                    id,
                    row.get("Type"),
                    Double.parseDouble(row.get("Amount")),
                    Integer.parseInt(row.get("Category ID")),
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

    void add(Transaction transaction) {
        lastId++;
        Transaction addedTransaction = new Transaction(
            lastId,
            transaction.type,
            transaction.amount,
            transaction.categoryId,
            transaction.date,
            transaction.description
        );
        List<Transaction> updatedTransactions = new ArrayList<>(transactions);
        updatedTransactions.add(addedTransaction);
        save(updatedTransactions);
        transactions = updatedTransactions;
    }

    boolean update(Transaction updatedTransaction) {
        int index = indexOf(updatedTransaction.id);
        if (index < 0) return false;
        List<Transaction> updatedTransactions = new ArrayList<>(transactions);
        updatedTransactions.set(
            index,
            new Transaction(
                updatedTransaction.id,
                updatedTransaction.type,
                updatedTransaction.amount,
                updatedTransaction.categoryId,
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
                    "Category ID", Integer.toString(transaction.categoryId),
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
    
    public void save(){
        this.save(this.transactions);;
    }
}
