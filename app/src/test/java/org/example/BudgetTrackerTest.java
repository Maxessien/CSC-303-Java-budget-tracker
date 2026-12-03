package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BudgetTrackerTest {

    @TempDir
    Path dataDirectory;

    @Test
    void updatesAndDeletesRecordsInMemoryAndCsvFiles() throws Exception {
        writeCsv("user.csv", "Name,ID\nAlice,1\n");
        writeCsv("categories.csv", "Name,Type,ID\nFood,Expense,1\n");
        writeCsv("budget.csv", "Category,Amount,Period,ID\nFood,100,Monthly,1\n");
        writeCsv(
            "transactions.csv",
            "Category,Amount,Type,Date,Description,ID\n" +
                "Food,12.5,Expense,2026-12-01,\"Lunch, team\",1\n"
        );

        BudgetTracker tracker = new BudgetTracker(dataDirectory);
        assertEquals(1, tracker.getUsers().size());
        assertEquals(1, tracker.findBudgetById(1).orElseThrow().id);

        assertTrue(tracker.updateUser(new User(1, "Alicia")));
        assertTrue(tracker.updateCategory(new Category(1, "Meals", "Expense")));
        assertTrue(
            tracker.updateBudget(
                new Budget(1, new Category(1, "Meals", "Expense"), 200, "Monthly")
            )
        );
        assertTrue(
            tracker.updateTransaction(
                new Transaction(
                    1,
                    "Expense",
                    15,
                    new Category(1, "Meals", "Expense"),
                    LocalDate.parse("2026-12-02"),
                    "Dinner"
                )
            )
        );

        BudgetTracker updated = new BudgetTracker(dataDirectory);
        assertEquals("Alicia", updated.findUserById(1).orElseThrow().name);
        assertEquals("Meals", updated.findCategoryById(1).orElseThrow().name);
        assertEquals(200, updated.findBudgetById(1).orElseThrow().amount);
        assertEquals(
            "Dinner",
            updated.findTransactionById(1).orElseThrow().description
        );

        assertTrue(tracker.deleteUser(1));
        assertTrue(tracker.deleteTransaction(1));
        assertThrows(IllegalStateException.class, () -> tracker.deleteCategory(1));
        assertTrue(tracker.deleteBudget(1));
        assertTrue(tracker.deleteCategory(1));

        BudgetTracker reloaded = new BudgetTracker(dataDirectory);
        assertTrue(reloaded.getUsers().isEmpty());
        assertTrue(reloaded.getCategories().isEmpty());
        assertTrue(reloaded.getBudgets().isEmpty());
        assertTrue(reloaded.getTransactions().isEmpty());
        assertFalse(Files.readString(dataDirectory.resolve("transactions.csv"))
            .contains("\"Lunch, team\""));
    }

    private void writeCsv(String fileName, String content) throws Exception {
        Files.writeString(dataDirectory.resolve(fileName), content);
    }
}
