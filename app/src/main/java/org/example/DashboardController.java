package org.example;

import java.time.LocalDate;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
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

    @FXML private Label balanceLabel;
    @FXML private Label incomeLabel;
    @FXML private Label expenseLabel;
    @FXML private Label statusLabel;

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

    @FXML
    public void initialize() {
        typeBox.setItems(FXCollections.observableArrayList("Income", "Expense"));
        datePicker.setValue(LocalDate.now());

        categoryBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Category category) {
                return category == null ? "" : category.name;
            }

            @Override
            public Category fromString(String string) {
                return null;
            }
        });

        dateCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().date.toString()));
        descCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().description));
        typeCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().type));
        amountCol.setCellValueFactory(cell -> new SimpleStringProperty(String.format("₦%,.2f", cell.getValue().amount)));
        categoryCol.setCellValueFactory(cell -> {
            String name = budgetTracker.categories.findById(cell.getValue().categoryId)
                .map(c -> c.name)
                .orElse("Unknown");
            return new SimpleStringProperty(name);
        });

        transactionTable.setItems(transactionRows);
    }

    public void setBudgetTracker(BudgetTracker budgetTracker) {
        this.budgetTracker = budgetTracker;
        seedDefaultCategoriesIfEmpty();
        categoryBox.setItems(FXCollections.observableArrayList(budgetTracker.categories.getAll()));
        refreshData();
        statusLabel.setText("Loaded " + transactionRows.size() + " transaction(s).");
    }

    @FXML
    private void handleAddTransaction() {
        String description = descriptionField.getText().trim();
        Category category = categoryBox.getValue();
        String type = typeBox.getValue();
        LocalDate date = datePicker.getValue();

        if (description.isEmpty() || category == null || type == null || date == null) {
            statusLabel.setText("Fill in all fields.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountField.getText().trim());
            if (amount <= 0) {
                statusLabel.setText("Amount must be greater than zero.");
                return;
            }
        } catch (NumberFormatException e) {
            statusLabel.setText("Enter a valid numeric amount.");
            return;
        }

        budgetTracker.transactions.add(new Transaction(0, type, amount, category.id, date, description));
        descriptionField.clear();
        amountField.clear();
        refreshData();
        statusLabel.setText("Transaction saved to CSV.");
    }

    @FXML
    private void handleDeleteTransaction() {
        Transaction selected = transactionTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select a row to delete.");
            return;
        }

        budgetTracker.transactions.delete(selected.id);
        refreshData();
        statusLabel.setText("Transaction deleted.");
    }

    private void seedDefaultCategoriesIfEmpty() {
        if (budgetTracker.categories.getAll().isEmpty()) {
            budgetTracker.categories.add(new Category(0, "Food", "Expense"));
            budgetTracker.categories.add(new Category(0, "Transport", "Expense"));
            budgetTracker.categories.add(new Category(0, "Bills", "Expense"));
            budgetTracker.categories.add(new Category(0, "Salary", "Income"));
        }
    }

    private void refreshData() {
        transactionRows.setAll(budgetTracker.transactions.getAll());

        double income = transactionRows.stream()
            .filter(t -> "Income".equalsIgnoreCase(t.type))
            .mapToDouble(t -> t.amount)
            .sum();

        double expense = transactionRows.stream()
            .filter(t -> "Expense".equalsIgnoreCase(t.type))
            .mapToDouble(t -> t.amount)
            .sum();

        incomeLabel.setText(String.format("₦%,.2f", income));
        expenseLabel.setText(String.format("₦%,.2f", expense));
        balanceLabel.setText(String.format("₦%,.2f", income - expense));
    }
}