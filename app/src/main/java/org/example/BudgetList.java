package org.example;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class BudgetList {

    private static final String FILE_NAME = "budget.csv";
    private final CsvParser parser;
    private final CategoryList categories;
    private List<Budget> budgets;

    BudgetList(Path dataDirectory, CategoryList categories) {
        this.categories = categories;
        parser = new CsvParser(
            dataDirectory.resolve(FILE_NAME).toAbsolutePath().toString(),
            List.of(
                new CsvFields("Category", false),
                new CsvFields("Amount", false),
                new CsvFields("Period", false),
                new CsvFields("ID", false)
            )
        );
        initializeFile();
        budgets = new ArrayList<>();
        for (Map<String, String> row : parser.load()) {
            Category category = categories.findByName(row.get("Category"))
                .orElseThrow(() -> new IllegalArgumentException(
                    "Unknown budget category: " + row.get("Category")
                ));
            budgets.add(
                new Budget(
                    Integer.parseInt(row.get("ID")),
                    category,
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

    boolean update(Budget updatedBudget) {
        int index = indexOf(updatedBudget.id);
        if (index < 0) return false;
        Category category = categories.findById(updatedBudget.category.id)
            .orElseThrow(() -> new IllegalArgumentException("Unknown budget category"));

        List<Budget> updatedBudgets = new ArrayList<>(budgets);
        updatedBudgets.set(
            index,
            new Budget(
                updatedBudget.id,
                category,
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

    boolean usesCategory(int id) {
        return budgets.stream().anyMatch(budget -> budget.category.id == id);
    }

    void replaceCategory(Category replacement, boolean persist) {
        List<Budget> updatedBudgets = new ArrayList<>(budgets.size());
        for (Budget budget : budgets) {
            updatedBudgets.add(
                budget.category.id == replacement.id
                    ? new Budget(budget.id, replacement, budget.amount, budget.period)
                    : budget
            );
        }
        if (persist) save(updatedBudgets);
        budgets = updatedBudgets;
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
                    "Category", budget.category.name,
                    "Amount", Double.toString(budget.amount),
                    "Period", budget.period,
                    "ID", Integer.toString(budget.id)
                ))
                .toList()
        );
        if (!saved) throw new IllegalStateException("Could not save " + FILE_NAME);
    }
}
