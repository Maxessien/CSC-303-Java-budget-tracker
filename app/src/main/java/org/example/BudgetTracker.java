package org.example;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class BudgetTracker {

    private final UserList users;
    private final TransactionList transactions;
    private final CategoryList categories;
    private final BudgetList budgets;

    BudgetTracker() {
        this(Path.of("."));
    }

    BudgetTracker(Path dataDirectory) {
        categories = new CategoryList(dataDirectory);
        users = new UserList(dataDirectory);
        budgets = new BudgetList(dataDirectory, categories);
        transactions = new TransactionList(dataDirectory, categories);
    }

    public List<User> getUsers() {
        return users.getAll();
    }

    public Optional<User> findUserById(int id) {
        return users.findById(id);
    }

    public boolean updateUser(User updatedUser) {
        return users.update(updatedUser);
    }

    public boolean deleteUser(int id) {
        return users.delete(id);
    }

    public List<Category> getCategories() {
        return categories.getAll();
    }

    public Optional<Category> findCategoryById(int id) {
        return categories.findById(id);
    }

    public boolean updateCategory(Category updatedCategory) {
        Optional<Category> existingCategory = categories.findById(updatedCategory.id);
        if (existingCategory.isEmpty()) return false;

        boolean renamed = !updatedCategory.name.equals(existingCategory.get().name);
        if (!categories.update(updatedCategory)) return false;

        Category replacement = categories.findById(updatedCategory.id).orElseThrow();
        budgets.replaceCategory(replacement, renamed);
        transactions.replaceCategory(replacement, renamed);
        return true;
    }

    public boolean deleteCategory(int id) {
        if (categories.findById(id).isEmpty()) return false;
        if (budgets.usesCategory(id) || transactions.usesCategory(id)) {
            throw new IllegalStateException(
                "Cannot delete a category used by a budget or transaction"
            );
        }
        return categories.delete(id);
    }

    public List<Budget> getBudgets() {
        return budgets.getAll();
    }

    public Optional<Budget> findBudgetById(int id) {
        return budgets.findById(id);
    }

    public boolean updateBudget(Budget updatedBudget) {
        return budgets.update(updatedBudget);
    }

    public boolean deleteBudget(int id) {
        return budgets.delete(id);
    }

    public List<Transaction> getTransactions() {
        return transactions.getAll();
    }

    public Optional<Transaction> findTransactionById(int id) {
        return transactions.findById(id);
    }

    public boolean updateTransaction(Transaction updatedTransaction) {
        return transactions.update(updatedTransaction);
    }

    public boolean deleteTransaction(int id) {
        return transactions.delete(id);
    }
}
