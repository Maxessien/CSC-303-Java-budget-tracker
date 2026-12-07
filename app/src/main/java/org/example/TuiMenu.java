package org.example;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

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
            System.out.println("1. Add Category");
            System.out.println("2. View Categories");
            System.out.println("3. Add Transaction");
            System.out.println("4. View Transactions");
            System.out.println("5. Set Budget");
            System.out.println("6. View Budgets");
            System.out.println("7. Summary & Budget Status");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> addCategory();
                case "2" -> viewCategories();
                case "3" -> addTransaction();
                case "4" -> viewTransactions();
                case "5" -> setBudget();
                case "6" -> viewBudgets();
                case "7" -> showSummary();
                case "0" -> {
                    System.out.println("Saving and exiting...");
                    return;
                }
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
        System.out.println("\nID | Name | Type");
        for (Category c : list) {
            System.out.printf("%d | %s | %s%n", c.id, c.name, c.type);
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
            if (tracker.categories.findById(catId).isEmpty()) {
                System.out.println("Category ID not found.");
                return;
            }
            System.out.print("Type (Income/Expense): ");
            String type = scanner.nextLine().trim();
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
        System.out.println("\nID | Date | Type | CatID | Amount | Description");
        for (Transaction t : list) {
            System.out.printf("%d | %s | %s | %d | %.2f | %s%n",
                t.id, t.date, t.type, t.categoryId, t.amount, t.description);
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
        System.out.println("\nID | Category | Period | Limit");
        for (Budget b : list) {
            String catName = tracker.categories.findById(b.categoryId)
                .map(c -> c.name)
                .orElse("Unknown (" + b.categoryId + ")");
            System.out.printf("%d | %s | %s | %.2f%n", b.id, catName, b.period, b.amount);
        }
    }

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