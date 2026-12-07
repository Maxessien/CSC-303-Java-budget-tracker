package org.example;

public class App {

    public static void main(String[] args) {
        BudgetTracker budgetTracker = new BudgetTracker();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            budgetTracker.budgets.save();
            budgetTracker.categories.save();
            budgetTracker.transactions.save();
            budgetTracker.users.save();
        }));

        new TuiMenu(budgetTracker).start();
    }
}