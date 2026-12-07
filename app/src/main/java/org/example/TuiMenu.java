package org.example;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import com.github.freva.asciitable.AsciiTable;
import com.github.freva.asciitable.Column;
import com.github.freva.asciitable.HorizontalAlign;

class TuiMenu {

    private final BudgetTracker tracker;
    private final Scanner scanner;

    TuiMenu(BudgetTracker tracker) {
        this.tracker = tracker;
        this.scanner = new Scanner(System.in);
    }

    void start() {
        while (true) {
            System.out.println("\n=== Personal Budget Tracker ===");
            System.out.println("1. Manage Categories");
            System.out.println("2. Manage Transactions");
            System.out.println("3. Manage Budgets");
            System.out.println("4. Summary & Budget Status");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> categoryMenu();
                case "2" -> transactionMenu();
                case "3" -> budgetMenu();
                case "4" -> showSummary();
                case "0" -> {
                    System.out.println("Saving and exiting...");
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    // ==================== CATEGORIES ====================

    private void categoryMenu() {
        while (true) {
            System.out.println("\n--- Categories ---");
            System.out.println("1. Add Category");
            System.out.println("2. View Categories");
            System.out.println("3. Update Category");
            System.out.println("4. Delete Category");
            System.out.println("0. Back");
            System.out.print("Choose an option: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> addCategory();
                case "2" -> viewCategories();
                case "3" -> updateCategory();
                case "4" -> deleteCategory();
                case "0" -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void addCategory() {
        System.out.print("Category name (e.g., Food, Transport): ");
        String name = scanner.nextLine().trim();
        System.out.print("Type (Income/Expense): ");
        String type = scanner.nextLine().trim();

        tracker.categories.add(new Category(0, name, type));
        System.out.println("Category added.");
    }

    private void viewCategories() {
        List<Category> list = tracker.categories.getAll();
        if (list.isEmpty()) {
            System.out.println("No categories yet.");
            return;
        }
        System.out.println(AsciiTable.getTable(list, List.of(
            new Column().header("ID").dataAlign(HorizontalAlign.RIGHT).with(c -> Integer.toString(c.id)),
            new Column().header("Name").dataAlign(HorizontalAlign.LEFT).with(c -> c.name),
            new Column().header("Type").dataAlign(HorizontalAlign.CENTER).with(c -> c.type)
        )));
    }

    private void updateCategory() {
        viewCategories();
        if (tracker.categories.getAll().isEmpty()) return;

        try {
            System.out.print("Enter Category ID to update: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            Optional<Category> existingOpt = tracker.categories.findById(id);
            if (existingOpt.isEmpty()) {
                System.out.println("Category ID not found.");
                return;
            }
            Category existing = existingOpt.get();

            System.out.printf("New name [%s] (Enter to keep): ", existing.name);
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) name = existing.name;

            System.out.printf("New type [%s] (Enter to keep): ", existing.type);
            String type = scanner.nextLine().trim();
            if (type.isEmpty()) type = existing.type;

            if (tracker.categories.update(new Category(id, name, type))) {
                System.out.println("Category updated.");
            } else {
                System.out.println("Update failed.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
        }
    }

    private void deleteCategory() {
        viewCategories();
        if (tracker.categories.getAll().isEmpty()) return;

        try {
            System.out.print("Enter Category ID to delete: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            if (tracker.categories.delete(id)) {
                System.out.println("Category deleted.");
            } else {
                System.out.println("Category ID not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
        }
    }

    // ==================== TRANSACTIONS ====================

    private void transactionMenu() {
        while (true) {
            System.out.println("\n--- Transactions ---");
            System.out.println("1. Add Transaction");
            System.out.println("2. View Transactions");
            System.out.println("3. Update Transaction");
            System.out.println("4. Delete Transaction");
            System.out.println("0. Back");
            System.out.print("Choose an option: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> addTransaction();
                case "2" -> viewTransactions();
                case "3" -> updateTransaction();
                case "4" -> deleteTransaction();
                case "0" -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void addTransaction() {
        viewCategories();
        if (tracker.categories.getAll().isEmpty()) {
            System.out.println("Create a category first.");
            return;
        }
        try {
            System.out.print("Category ID: ");
            int catId = Integer.parseInt(scanner.nextLine().trim());
            Optional<Category> catOpt = tracker.categories.findById(catId);
            if (catOpt.isEmpty()) {
                System.out.println("Category ID not found.");
                return;
            }
            String type = catOpt.get().type;
            System.out.printf("Type auto-set to: %s%n", type);

            System.out.print("Amount: ");
            double amount = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Description: ");
            String desc = scanner.nextLine().trim();

            tracker.transactions.add(
                new Transaction(0, type, amount, catId, LocalDate.now(), desc)
            );
            System.out.println("Transaction recorded.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered. Transaction cancelled.");
        }
    }

    private void viewTransactions() {
        List<Transaction> list = tracker.transactions.getAll();
        if (list.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        System.out.println(AsciiTable.getTable(list, List.of(
            new Column().header("ID").dataAlign(HorizontalAlign.RIGHT).with(t -> Integer.toString(t.id)),
            new Column().header("Date").dataAlign(HorizontalAlign.CENTER).with(t -> t.date.toString()),
            new Column().header("Type").dataAlign(HorizontalAlign.CENTER).with(t -> t.type),
            new Column().header("Category").dataAlign(HorizontalAlign.LEFT).with(t ->
                tracker.categories.findById(t.categoryId).map(c -> c.name).orElse("Unknown")
            ),
            new Column().header("Amount").dataAlign(HorizontalAlign.RIGHT).with(t -> String.format("%.2f", t.amount)),
            new Column().header("Description").dataAlign(HorizontalAlign.LEFT).with(t ->
                t.description.length() > 40 ? t.description.substring(0, 37) + "..." : t.description
            )
        )));
    }

    private void updateTransaction() {
        viewTransactions();
        if (tracker.transactions.getAll().isEmpty()) return;

        try {
            System.out.print("Enter Transaction ID to update: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            Optional<Transaction> existingOpt = tracker.transactions.findById(id);
            if (existingOpt.isEmpty()) {
                System.out.println("Transaction ID not found.");
                return;
            }
            Transaction existing = existingOpt.get();

            System.out.printf("New Category ID [%d] (Enter to keep): ", existing.categoryId);
            String catInput = scanner.nextLine().trim();
            int catId = catInput.isEmpty() ? existing.categoryId : Integer.parseInt(catInput);
            Optional<Category> catOpt = tracker.categories.findById(catId);
            if (catOpt.isEmpty()) {
                System.out.println("Category ID not found. Update cancelled.");
                return;
            }
            String type = catOpt.get().type;

            System.out.printf("New Amount [%.2f] (Enter to keep): ", existing.amount);
            String amtInput = scanner.nextLine().trim();
            double amount = amtInput.isEmpty() ? existing.amount : Double.parseDouble(amtInput);

            System.out.printf("New Description [%s] (Enter to keep): ", existing.description);
            String desc = scanner.nextLine().trim();
            if (desc.isEmpty()) desc = existing.description;

            if (tracker.transactions.update(
                new Transaction(id, type, amount, catId, existing.date, desc)
            )) {
                System.out.println("Transaction updated.");
            } else {
                System.out.println("Update failed.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered. Update cancelled.");
        }
    }

    private void deleteTransaction() {
        viewTransactions();
        if (tracker.transactions.getAll().isEmpty()) return;

        try {
            System.out.print("Enter Transaction ID to delete: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            if (tracker.transactions.delete(id)) {
                System.out.println("Transaction deleted.");
            } else {
                System.out.println("Transaction ID not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
        }
    }

    // ==================== BUDGETS ====================

    private void budgetMenu() {
        while (true) {
            System.out.println("\n--- Budgets ---");
            System.out.println("1. Set Budget");
            System.out.println("2. View Budgets");
            System.out.println("3. Update Budget");
            System.out.println("4. Delete Budget");
            System.out.println("0. Back");
            System.out.print("Choose an option: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> setBudget();
                case "2" -> viewBudgets();
                case "3" -> updateBudget();
                case "4" -> deleteBudget();
                case "0" -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void setBudget() {
        viewCategories();
        if (tracker.categories.getAll().isEmpty()) {
            System.out.println("Create a category first.");
            return;
        }
        try {
            System.out.print("Category ID: ");
            int catId = Integer.parseInt(scanner.nextLine().trim());
            if (tracker.categories.findById(catId).isEmpty()) {
                System.out.println("Category ID not found.");
                return;
            }
            System.out.print("Budget Limit Amount: ");
            double amount = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Period (e.g., Monthly, Weekly): ");
            String period = scanner.nextLine().trim();

            tracker.budgets.add(new Budget(0, catId, amount, period));
            System.out.println("Budget set.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered. Budget cancelled.");
        }
    }

    private void viewBudgets() {
        List<Budget> list = tracker.budgets.getAll();
        if (list.isEmpty()) {
            System.out.println("No budgets set yet.");
            return;
        }
        System.out.println(AsciiTable.getTable(list, List.of(
            new Column().header("ID").dataAlign(HorizontalAlign.RIGHT).with(b -> Integer.toString(b.id)),
            new Column().header("Category").dataAlign(HorizontalAlign.LEFT).with(b ->
                tracker.categories.findById(b.categoryId).map(c -> c.name).orElse("Unknown")
            ),
            new Column().header("Period").dataAlign(HorizontalAlign.CENTER).with(b -> b.period),
            new Column().header("Limit").dataAlign(HorizontalAlign.RIGHT).with(b -> String.format("%.2f", b.amount))
        )));
    }
    
    private void updateBudget() {
        viewBudgets();
        if (tracker.budgets.getAll().isEmpty()) return;

        try {
            System.out.print("Enter Budget ID to update: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            Optional<Budget> existingOpt = tracker.budgets.findById(id);
            if (existingOpt.isEmpty()) {
                System.out.println("Budget ID not found.");
                return;
            }
            Budget existing = existingOpt.get();

            System.out.printf("New Limit [%.2f] (Enter to keep): ", existing.amount);
            String amtInput = scanner.nextLine().trim();
            double amount = amtInput.isEmpty() ? existing.amount : Double.parseDouble(amtInput);

            System.out.printf("New Period [%s] (Enter to keep): ", existing.period);
            String period = scanner.nextLine().trim();
            if (period.isEmpty()) period = existing.period;

            if (tracker.budgets.update(new Budget(id, existing.categoryId, amount, period))) {
                System.out.println("Budget updated.");
            } else {
                System.out.println("Update failed.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered. Update cancelled.");
        }
    }

    private void deleteBudget() {
        viewBudgets();
        if (tracker.budgets.getAll().isEmpty()) return;

        try {
            System.out.print("Enter Budget ID to delete: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            if (tracker.budgets.delete(id)) {
                System.out.println("Budget deleted.");
            } else {
                System.out.println("Budget ID not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
        }
    }

    // ==================== SUMMARY ====================

    private void showSummary() {
        double totalIncome = 0;
        double totalExpense = 0;
        Map<Integer, Double> expenseByCategoryId = new HashMap<>();

        for (Transaction t : tracker.transactions.getAll()) {
            if (t.type.equalsIgnoreCase("Income")) {
                totalIncome += t.amount;
            } else {
                totalExpense += t.amount;
                expenseByCategoryId.merge(t.categoryId, t.amount, Double::sum);
            }
        }

        System.out.println("\n=== Summary ===");
        System.out.printf("Total Income:  %.2f%n", totalIncome);
        System.out.printf("Total Expense: %.2f%n", totalExpense);
        System.out.printf("Net Balance:   %.2f%n", totalIncome - totalExpense);

        System.out.println("\nExpenses by Category:");
        if (expenseByCategoryId.isEmpty()) {
            System.out.println("  (none)");
        } else {
            expenseByCategoryId.forEach((catId, spent) -> {
                String catName = tracker.categories.findById(catId)
                    .map(c -> c.name)
                    .orElse("Unknown (" + catId + ")");
                System.out.printf("  %s: %.2f%n", catName, spent);
            });
        }

        System.out.println("\nBudget vs. Actual:");
        List<Budget> budgets = tracker.budgets.getAll();
        if (budgets.isEmpty()) {
            System.out.println("  (no budgets set)");
        } else {
            for (Budget b : budgets) {
                String catName = tracker.categories.findById(b.categoryId)
                    .map(c -> c.name)
                    .orElse("Unknown (" + b.categoryId + ")");
                double spent = expenseByCategoryId.getOrDefault(b.categoryId, 0.0);
                double diff = b.amount - spent;
                String status = diff >= 0
                    ? String.format("Remaining: %.2f", diff)
                    : String.format("OVER BUDGET by %.2f", Math.abs(diff));
                System.out.printf("  %s (%s): %.2f / %.2f [%s]%n",
                    catName, b.period, spent, b.amount, status);
            }
        }
    }
}