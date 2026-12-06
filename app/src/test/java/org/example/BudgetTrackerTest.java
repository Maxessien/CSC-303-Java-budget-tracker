package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
        writeCsv("user.csv", "Name,ID\n");
        writeCsv("categories.csv", "Name,Type,ID\n");
        writeCsv("budget.csv", "Category ID,Amount,Period,ID\n");
        writeCsv(
            "transactions.csv",
            "Category ID,Amount,Type,Date,Description,ID\n"
        );

        BudgetTracker tracker = new BudgetTracker(dataDirectory);
        tracker.users.add(new User(0, "Alice"));
        tracker.categories.add(new Category(0, "Food", "Expense"));
        tracker.budgets.add(new Budget(0, 1, 100, "Monthly"));
        tracker.transactions.add(
            new Transaction(
                0,
                "Expense",
                12.5,
                1,
                LocalDate.parse("2026-12-01"),
                "Lunch, team"
            )
        );

        assertEquals(1, tracker.users.getAll().size());
        assertEquals(1, tracker.budgets.findById(1).orElseThrow().id);

        assertTrue(tracker.users.update(new User(1, "Alicia")));
        assertTrue(tracker.categories.update(new Category(1, "Meals", "Expense")));
        assertTrue(
            tracker.budgets.update(
                new Budget(1, 1, 200, "Monthly")
            )
        );
        assertTrue(
            tracker.transactions.update(
                new Transaction(
                    1,
                    "Expense",
                    15,
                    1,
                    LocalDate.parse("2026-12-02"),
                    "Dinner"
                )
            )
        );

        BudgetTracker updated = new BudgetTracker(dataDirectory);
        assertEquals("Alicia", updated.users.findById(1).orElseThrow().name);
        assertEquals("Meals", updated.categories.findById(1).orElseThrow().name);
        assertEquals(200, updated.budgets.findById(1).orElseThrow().amount);
        assertEquals(
            "Dinner",
            updated.transactions.findById(1).orElseThrow().description
        );

        assertTrue(tracker.users.delete(1));
        assertTrue(tracker.transactions.delete(1));
        assertTrue(tracker.budgets.delete(1));
        assertTrue(tracker.categories.delete(1));

        BudgetTracker reloaded = new BudgetTracker(dataDirectory);
        assertTrue(reloaded.users.getAll().isEmpty());
        assertTrue(reloaded.categories.getAll().isEmpty());
        assertTrue(reloaded.budgets.getAll().isEmpty());
        assertTrue(reloaded.transactions.getAll().isEmpty());
        assertFalse(Files.readString(dataDirectory.resolve("transactions.csv"))
            .contains("\"Lunch, team\""));
    }

    private void writeCsv(String fileName, String content) throws Exception {
        Files.writeString(dataDirectory.resolve(fileName), content);
    }
}
