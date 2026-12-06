package org.example;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class BudgetTracker {

    final UserList users;
    final TransactionList transactions;
    final CategoryList categories;
    final BudgetList budgets;

    BudgetTracker() {
        this(Path.of("."));
    }

    BudgetTracker(Path dataDirectory) {
        categories = new CategoryList(dataDirectory);
        users = new UserList(dataDirectory);
        budgets = new BudgetList(dataDirectory, categories);
        transactions = new TransactionList(dataDirectory, categories);
    }
}
