package org.example;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

public class DashboardController {

    private BudgetTracker budgetTracker;
    private final ObservableList<Transaction> transactionRows = FXCollections.observableArrayList();
    private final ObservableList<Transaction> expenseRows = FXCollections.observableArrayList();
    private final ObservableList<Budget> budgetRows = FXCollections.observableArrayList();

    @FXML private Label balanceLabel;
    @FXML private Label incomeLabel;
    @FXML private Label expenseLabel;
    @FXML private Label statusLabel;

    @FXML private ComboBox<User> userBox;
    @FXML private TextField newUserField;

    @FXML private TextField descriptionField;
    @FXML private TextField amountField;
    @FXML private ComboBox<Category> categoryBox;
    @FXML private ComboBox<String> typeBox;
    @FXML private DatePicker datePicker;

    @FXML private TableView<Transaction> transactionTable;
    @FXML private TableColumn<Transaction, String> dateCol;
    @FXML private TableColumn<Transaction, String> descCol;
    @FXML private TableColumn<Transaction, String> categoryCol;
    @FXML private TableColumn<Transaction, String> typeCol;
    @FXML private TableColumn<Transaction, String> amountCol;

    @FXML private TableView<Transaction> expenseTable;
    @FXML private TableColumn<Transaction, String> expDateCol;
    @FXML private TableColumn<Transaction, String> expDescCol;
    @FXML private TableColumn<Transaction, String> expCategoryCol;
    @FXML private TableColumn<Transaction, String> expAmountCol;
    @FXML private PieChart expenseChart;

    @FXML private ComboBox<Category> budgetCategoryBox;
    @FXML private TextField budgetAmountField;
    @FXML private ComboBox<String> budgetPeriodBox;
    @FXML private Label budgetStatusLabel;

    @FXML private TableView<Budget> budgetTable;
    @FXML private TableColumn<Budget, String> budgetCategoryCol;
    @FXML private TableColumn<Budget, String> budgetPeriodCol;
    @FXML private TableColumn<Budget, String> budgetLimitCol;
    @FXML private TableColumn<Budget, String> budgetSpentCol;
    @FXML private TableColumn<Budget, String> budgetRemainingCol;
    @FXML private TableColumn<Budget, String> budgetStateCol;

    @FXML
    public void initialize() {
        typeBox.setItems(FXCollections.observableArrayList("Income", "Expense"));
        budgetPeriodBox.setItems(FXCollections.observableArrayList("Weekly", "Monthly", "Yearly"));
        datePicker.setValue(LocalDate.now());

        userBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(User user) {
                return user == null ? "" : user.name;
            }

            @Override
            public User fromString(String string) {
                return null;
            }
        });

        StringConverter<Category> categoryConverter = new StringConverter<>() {
            @Override
            public String toString(Category category) {
                return category == null ? "" : category.name;
            }

            @Override
            public Category fromString(String string) {
                return null;
            }
        };

        categoryBox.setConverter(categoryConverter);
        budgetCategoryBox.setConverter(categoryConverter);

        dateCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().date.toString()));
        descCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().description));
        typeCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().type));
        amountCol.setCellValueFactory(cell -> new SimpleStringProperty(String.format("₦%,.2f", cell.getValue().amount)));
        categoryCol.setCellValueFactory(cell -> new SimpleStringProperty(getCategoryName(cell.getValue().categoryId)));

        expDateCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().date.toString()));
        expDescCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().description));
        expCategoryCol.setCellValueFactory(cell -> new SimpleStringProperty(getCategoryName(cell.getValue().categoryId)));
        expAmountCol.setCellValueFactory(cell -> new SimpleStringProperty(String.format("₦%,.2f", cell.getValue().amount)));

        budgetCategoryCol.setCellValueFactory(cell -> new SimpleStringProperty(getCategoryName(cell.getValue().categoryId)));
        budgetPeriodCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().period));
        budgetLimitCol.setCellValueFactory(cell -> new SimpleStringProperty(String.format("₦%,.2f", cell.getValue().amount)));
        budgetSpentCol.setCellValueFactory(cell -> new SimpleStringProperty(String.format("₦%,.2f", getSpentForCategory(cell.getValue().categoryId))));
        budgetRemainingCol.setCellValueFactory(cell -> {
            double remaining = cell.getValue().amount - getSpentForCategory(cell.getValue().categoryId);
            return new SimpleStringProperty(String.format("₦%,.2f", remaining));
        });
        budgetStateCol.setCellValueFactory(cell -> {
            double spent = getSpentForCategory(cell.getValue().categoryId);
            return new SimpleStringProperty(spent > cell.getValue().amount ? "Over Budget" : "On Track");
        });

        transactionTable.setItems(transactionRows);
        expenseTable.setItems(expenseRows);
        budgetTable.setItems(budgetRows);

        transactionTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                descriptionField.setText(selected.description);
                amountField.setText(Double.toString(selected.amount));
                typeBox.setValue(selected.type);
                datePicker.setValue(selected.date);
                budgetTracker.categories.findById(selected.categoryId).ifPresent(categoryBox::setValue);
            }
        });

        budgetTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                budgetAmountField.setText(Double.toString(selected.amount));
                budgetPeriodBox.setValue(selected.period);
                budgetTracker.categories.findById(selected.categoryId).ifPresent(budgetCategoryBox::setValue);
            }
        });
    }

    public void setBudgetTracker(BudgetTracker budgetTracker) {
        this.budgetTracker = budgetTracker;
        seedDefaultCategoriesIfEmpty();
        seedDefaultUserIfEmpty();

        List<User> allUsers = budgetTracker.users.getAll();
        userBox.setItems(FXCollections.observableArrayList(allUsers));
        if (!allUsers.isEmpty()) {
            userBox.setValue(allUsers.get(0));
        }

        ObservableList<Category> categories = FXCollections.observableArrayList(budgetTracker.categories.getAll());
        categoryBox.setItems(categories);
        budgetCategoryBox.setItems(categories);
        refreshAll();
        statusLabel.setText("Loaded " + transactionRows.size() + " transaction(s).");
    }

    @FXML
    private void handleAddUser() {
        String name = newUserField.getText().trim();
        if (name.isEmpty()) {
            statusLabel.setText("Enter a user name.");
            return;
        }

        budgetTracker.users.add(new User(0, name));
        List<User> allUsers = budgetTracker.users.getAll();
        userBox.setItems(FXCollections.observableArrayList(allUsers));
        userBox.setValue(allUsers.get(allUsers.size() - 1));
        newUserField.clear();
        statusLabel.setText("User \"" + name + "\" added.");
    }

    @FXML
    private void handleAddTransaction() {
        Transaction input = readTransactionInput(0);
        if (input == null) return;

        budgetTracker.transactions.add(input);
        handleClearTransactionForm();
        refreshAll();
        statusLabel.setText("Transaction saved.");
    }

    @FXML
    private void handleUpdateTransaction() {
        Transaction selected = transactionTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select a row to update.");
            return;
        }

        Transaction updated = readTransactionInput(selected.id);
        if (updated == null) return;

        budgetTracker.transactions.update(updated);
        handleClearTransactionForm();
        refreshAll();
        statusLabel.setText("Transaction updated.");
    }

    @FXML
    private void handleDeleteTransaction() {
        Transaction selected = transactionTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select a row to delete.");
            return;
        }

        budgetTracker.transactions.delete(selected.id);
        handleClearTransactionForm();
        refreshAll();
        statusLabel.setText("Transaction deleted.");
    }

    @FXML
    private void handleClearTransactionForm() {
        descriptionField.clear();
        amountField.clear();
        categoryBox.setValue(null);
        typeBox.setValue(null);
        datePicker.setValue(LocalDate.now());
        transactionTable.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleAddBudget() {
        Budget input = readBudgetInput(0);
        if (input == null) return;

        budgetTracker.budgets.add(input);
        budgetAmountField.clear();
        budgetCategoryBox.setValue(null);
        budgetPeriodBox.setValue(null);
        refreshAll();
        budgetStatusLabel.setText("Budget saved.");
    }

    @FXML
    private void handleUpdateBudget() {
        Budget selected = budgetTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            budgetStatusLabel.setText("Select a budget to update.");
            return;
        }

        Budget updated = readBudgetInput(selected.id);
        if (updated == null) return;

        budgetTracker.budgets.update(updated);
        budgetTable.getSelectionModel().clearSelection();
        refreshAll();
        budgetStatusLabel.setText("Budget updated.");
    }

    @FXML
    private void handleDeleteBudget() {
        Budget selected = budgetTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            budgetStatusLabel.setText("Select a budget to delete.");
            return;
        }

        budgetTracker.budgets.delete(selected.id);
        budgetTable.getSelectionModel().clearSelection();
        refreshAll();
        budgetStatusLabel.setText("Budget deleted.");
    }

    private Transaction readTransactionInput(int id) {
        String description = descriptionField.getText().trim();
        Category category = categoryBox.getValue();
        String type = typeBox.getValue();
        LocalDate date = datePicker.getValue();

        if (description.isEmpty() || category == null || type == null || date == null) {
            statusLabel.setText("Fill in all fields.");
            return null;
        }

        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            if (amount <= 0) {
                statusLabel.setText("Amount must be greater than zero.");
                return null;
            }
            return new Transaction(id, type, amount, category.id, date, description);
        } catch (NumberFormatException e) {
            statusLabel.setText("Enter a valid numeric amount.");
            return null;
        }
    }

    private Budget readBudgetInput(int id) {
        Category category = budgetCategoryBox.getValue();
        String period = budgetPeriodBox.getValue();

        if (category == null || period == null) {
            budgetStatusLabel.setText("Select a category and period.");
            return null;
        }

        try {
            double amount = Double.parseDouble(budgetAmountField.getText().trim());
            if (amount <= 0) {
                budgetStatusLabel.setText("Limit must be greater than zero.");
                return null;
            }
            return new Budget(id, category.id, amount, period);
        } catch (NumberFormatException e) {
            budgetStatusLabel.setText("Enter a valid numeric limit.");
            return null;
        }
    }

    private void seedDefaultCategoriesIfEmpty() {
        if (budgetTracker.categories.getAll().isEmpty()) {
            budgetTracker.categories.add(new Category(0, "Food", "Expense"));
            budgetTracker.categories.add(new Category(0, "Transport", "Expense"));
            budgetTracker.categories.add(new Category(0, "Bills", "Expense"));
            budgetTracker.categories.add(new Category(0, "Salary", "Income"));
        }
    }

    private void seedDefaultUserIfEmpty() {
        if (budgetTracker.users.getAll().isEmpty()) {
            budgetTracker.users.add(new User(0, "Default User"));
        }
    }

    private String getCategoryName(int categoryId) {
        return budgetTracker.categories.findById(categoryId)
            .map(c -> c.name)
            .orElse("Unknown");
    }

    private double getSpentForCategory(int categoryId) {
        return transactionRows.stream()
            .filter(t -> "Expense".equalsIgnoreCase(t.type) && t.categoryId == categoryId)
            .mapToDouble(t -> t.amount)
            .sum();
    }

    private void refreshAll() {
        transactionRows.setAll(budgetTracker.transactions.getAll());
        expenseRows.setAll(
            transactionRows.stream()
                .filter(t -> "Expense".equalsIgnoreCase(t.type))
                .toList()
        );
        budgetRows.setAll(budgetTracker.budgets.getAll());

        double income = transactionRows.stream()
            .filter(t -> "Income".equalsIgnoreCase(t.type))
            .mapToDouble(t -> t.amount)
            .sum();

        double expense = expenseRows.stream()
            .mapToDouble(t -> t.amount)
            .sum();

        incomeLabel.setText(String.format("₦%,.2f", income));
        expenseLabel.setText(String.format("₦%,.2f", expense));
        balanceLabel.setText(String.format("₦%,.2f", income - expense));

        Map<String, Double> expensesByCategory = new HashMap<>();
        for (Transaction t : expenseRows) {
            String name = getCategoryName(t.categoryId);
            expensesByCategory.merge(name, t.amount, Double::sum);
        }

        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
        expensesByCategory.forEach((name, total) -> chartData.add(new PieChart.Data(name, total)));
        expenseChart.setData(chartData);
        budgetTable.refresh();
    }
}