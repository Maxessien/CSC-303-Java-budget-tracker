package org.example;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class BudgetList {

    private static final String FILE_NAME = "budget.csv";
    private final CsvParser parser;
    private List<Budget> budgets;
    private int lastId = 0;

    BudgetList(Path dataDirectory, CategoryList categories) {
        parser = new CsvParser(
            dataDirectory.resolve(FILE_NAME).toAbsolutePath().toString(),
            List.of(
                new CsvFields("Category ID", false),
                new CsvFields("Amount", false),
                new CsvFields("Period", false),
                new CsvFields("ID", false)
            )
        );
        initializeFile();
        budgets = new ArrayList<>();
        for (Map<String, String> row : parser.load()) {
            int id = Integer.parseInt(row.get("ID"));
            if (id > lastId) lastId = id;
            budgets.add(
                new Budget(
                    id,
                    Integer.parseInt(row.get("Category ID")),
                    Double.parseDouble(row.get("Amount")),
                    row.get("Period")
                )
            );
        }
    }

    List<Budget> getAll() {
        return List.copyOf(budgets);
    }

    Optional<Budget> findById(int id) {
        return budgets.stream().filter(budget -> budget.id == id).findFirst();
    }

    void add(Budget budget) {
        lastId++;
        Budget addedBudget = new Budget(
            lastId,
            budget.categoryId,
            budget.amount,
            budget.period
        );
        List<Budget> updatedBudgets = new ArrayList<>(budgets);
        updatedBudgets.add(addedBudget);
        save(updatedBudgets);
        budgets = updatedBudgets;
    }

    boolean update(Budget updatedBudget) {
        int index = indexOf(updatedBudget.id);
        if (index < 0) return false;
        
        List<Budget> updatedBudgets = new ArrayList<>(budgets);
        updatedBudgets.set(
            index,
            new Budget(
                updatedBudget.id,
                updatedBudget.categoryId,
                updatedBudget.amount,
                updatedBudget.period
            )
        );
        save(updatedBudgets);
        budgets = updatedBudgets;
        return true;
    }

    boolean delete(int id) {
        int index = indexOf(id);
        if (index < 0) return false;

        List<Budget> updatedBudgets = new ArrayList<>(budgets);
        updatedBudgets.remove(index);
        save(updatedBudgets);
        budgets = updatedBudgets;
        return true;
    }

    private int indexOf(int id) {
        for (int i = 0; i < budgets.size(); i++) {
            if (budgets.get(i).id == id) return i;
        }
        return -1;
    }

    private void initializeFile() {
        if (!parser.initCsvFile()) {
            throw new IllegalStateException("Could not initialize " + FILE_NAME);
        }
    }

    private void save(List<Budget> records) {
        boolean saved = parser.saveToCsv(
            records.stream()
                .map(budget -> Map.of(
                    "Category ID", Integer.toString(budget.categoryId),
                    "Amount", Double.toString(budget.amount),
                    "Period", budget.period,
                    "ID", Integer.toString(budget.id)
                ))
                .toList()
        );
        if (!saved) throw new IllegalStateException("Could not save " + FILE_NAME);
    }

    public void save(){
        this.save(this.budgets);;
    }
}
