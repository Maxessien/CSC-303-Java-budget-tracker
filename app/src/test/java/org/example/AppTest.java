package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AppTest {

    @TempDir
    Path dataDirectory;

    @Test
    void loadsStoredRecords() throws Exception {
        Files.writeString(
            dataDirectory.resolve("user.csv"),
            "Name,ID\nAlice,1\n"
        );
        Files.writeString(
            dataDirectory.resolve("categories.csv"),
            "Name,Type,ID\nFood,Expense,1\n"
        );
        Files.writeString(
            dataDirectory.resolve("budget.csv"),
            "Category ID,Amount,Period,ID\n1,250.50,Monthly,1\n"
        );
        Files.writeString(
            dataDirectory.resolve("transactions.csv"),
            "Category ID,Amount,Type,Date,Description,ID\n"
                + "1,12.25,Expense,2026-12-06,Lunch,1\n"
        );

        BudgetTracker tracker = new BudgetTracker(dataDirectory);

        assertEquals("Alice", tracker.users.findById(1).orElseThrow().name);
        assertEquals("Food", tracker.categories.findById(1).orElseThrow().name);
        assertEquals(250.50, tracker.budgets.findById(1).orElseThrow().amount);
        assertEquals(
            "Lunch",
            tracker.transactions.findById(1).orElseThrow().description
        );
    }

    @Test
    void savesRecordsAndReloadsThem() {
        BudgetTracker tracker = new BudgetTracker(dataDirectory);
        tracker.users.add(new User(0, "Alice"));
        tracker.categories.add(new Category(0, "Food", "Expense"));
        tracker.budgets.add(new Budget(0, 1, 300, "Monthly"));
        tracker.transactions.add(
            new Transaction(
                0,
                "Expense",
                18.75,
                1,
                LocalDate.parse("2026-12-06"),
                "Dinner"
            )
        );

        tracker.users.save();
        tracker.categories.save();
        tracker.budgets.save();
        tracker.transactions.save();

        BudgetTracker reloaded = new BudgetTracker(dataDirectory);
        assertEquals("Alice", reloaded.users.findById(1).orElseThrow().name);
        assertEquals("Food", reloaded.categories.findById(1).orElseThrow().name);
        assertEquals(300, reloaded.budgets.findById(1).orElseThrow().amount);
        assertEquals(
            "Dinner",
            reloaded.transactions.findById(1).orElseThrow().description
        );
    }

    @Test
    void initializesEmptyStorageWithEmptyLists() {
        BudgetTracker tracker = new BudgetTracker(dataDirectory);

        assertTrue(tracker.users.getAll().isEmpty());
        assertTrue(tracker.categories.getAll().isEmpty());
        assertTrue(tracker.budgets.getAll().isEmpty());
        assertTrue(tracker.transactions.getAll().isEmpty());
        assertTrue(Files.exists(dataDirectory.resolve("user.csv")));
        assertTrue(Files.exists(dataDirectory.resolve("categories.csv")));
        assertTrue(Files.exists(dataDirectory.resolve("budget.csv")));
        assertTrue(Files.exists(dataDirectory.resolve("transactions.csv")));
    }

    @Test
    void ignoresMalformedStorageRows() throws Exception {
        Path csvPath = dataDirectory.resolve("malformed.csv");
        Files.writeString(
            csvPath,
            "Wrong,Header\nAlice,1\nName,Valid,Extra\n"
        );
        CsvParser parser = new CsvParser(
            csvPath.toString(),
            List.of(new CsvFields("Name", false), new CsvFields("ID", false))
        );

        assertTrue(parser.load().isEmpty());

        Files.writeString(csvPath, "Name,ID\nAlice,1\nIncomplete\n");
        assertEquals(
            List.of(Map.of("Name", "Alice", "ID", "1")),
            parser.load()
        );
    }

    @Test
    void reportsUnavailableStorageWithoutLoadingOrSaving() {
        Path unavailableDirectory = dataDirectory.resolve("missing");
        Path csvPath = unavailableDirectory.resolve("records.csv");
        CsvParser parser = new CsvParser(
            csvPath.toString(),
            List.of(new CsvFields("Name", false), new CsvFields("ID", false))
        );

        assertFalse(parser.initCsvFile());
        assertTrue(parser.load().isEmpty());
        assertFalse(
            parser.saveToCsv(List.of(Map.of("Name", "Alice", "ID", "1")))
        );
    }
}
