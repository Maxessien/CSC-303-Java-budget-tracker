import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;

/** Console menu. Only handles input and output; all logic lives in BudgetManager. */
public class Main {
    private static final Scanner IN = new Scanner(System.in);

    /** Thrown when input ends (Ctrl+D / piped input finished) so we can exit cleanly. */
    private static final class EndOfInputException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    public static void main(String[] args) {
        Path file = Path.of(args.length > 0 ? args[0] : "transactions.csv");
        BudgetManager manager;
        try {
            manager = new BudgetManager(new CsvTransactionRepository(file));
        } catch (IOException e) {
            System.err.println("Could not load data: " + e.getMessage());
            System.err.println("The file was left untouched. Fix or move it, then run again.");
            System.exit(1);
            return;
        }
        System.out.println("Personal Budget Tracker");
        System.out.println("Data file: " + file.toAbsolutePath());
        try {
            runMenu(manager);
        } catch (EndOfInputException e) {
            System.out.println();
        }
        System.out.println("Goodbye.");
    }

    private static void runMenu(BudgetManager manager) {
        while (true) {
            System.out.println();
            System.out.println("1) Add transaction");
            System.out.println("2) List all");
            System.out.println("3) Monthly report");
            System.out.println("4) All-time summary by category");
            System.out.println("5) View one category");
            System.out.println("6) Remove transaction");
            System.out.println("0) Exit");
            String choice = ask("Choose: ").trim();
            try {
                switch (choice) {
                    case "1" -> addTransaction(manager);
                    case "2" -> printList(manager.getAll());
                    case "3" -> monthlyReport(manager);
                    case "4" -> report("All time", manager.getAll());
                    case "5" -> viewCategory(manager);
                    case "6" -> removeTransaction(manager);
                    case "0" -> { return; }
                    default -> System.out.println("Please enter a number from the menu.");
                }
            } catch (IOException e) {
                System.out.println("Could not save data, change not applied: " + e.getMessage());
            }
        }
    }

    // ---- actions ---------------------------------------------------------------------------

    private static void addTransaction(BudgetManager manager) throws IOException {
        LocalDate date = askValid("Date (yyyy-MM-dd, Enter = today): ", Main::parseDate);
        TransactionType type = askValid("Type (income/expense): ", TransactionType::parse);
        System.out.println("Categories: " + Arrays.toString(Category.values()));
        Category category = askValid("Category: ", Category::parse);
        BigDecimal amount = askValid("Amount: ", Main::parseAmount);
        String description = ask("Description (optional): ").trim();

        manager.add(new Transaction(date, type, category, amount, description));
        System.out.println("Saved.");
    }

    private static void monthlyReport(BudgetManager manager) {
        YearMonth month = askValid("Month (yyyy-MM, Enter = this month): ", Main::parseMonth);
        report(month.toString(), manager.getByMonth(month));
    }

    private static void viewCategory(BudgetManager manager) {
        System.out.println("Categories: " + Arrays.toString(Category.values()));
        Category category = askValid("Category: ", Category::parse);
        List<Transaction> rows = BudgetManager.groupByCategory(manager.getAll())
                .getOrDefault(category, List.of());
        if (rows.isEmpty()) {
            System.out.println("No transactions in " + category + ".");
            return;
        }
        System.out.println(category + ":");
        rows.forEach(t -> System.out.println("  " + describe(t)));
    }

    private static void removeTransaction(BudgetManager manager) throws IOException {
        List<Transaction> all = manager.getAll();
        if (all.isEmpty()) {
            System.out.println("Nothing to remove.");
            return;
        }
        printList(all);
        int number = askValid("Number to remove (0 = cancel): ", Main::parseInt);
        if (number == 0) {
            return;
        }
        if (number < 1 || number > all.size()) {
            System.out.println("There is no transaction number " + number + ".");
            return;
        }
        Transaction target = all.get(number - 1);
        String confirm = ask("Delete " + describe(target) + "? (y/N): ").trim();
        if (confirm.equalsIgnoreCase("y")) {
            manager.remove(number - 1);
            System.out.println("Removed.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    // ---- output ----------------------------------------------------------------------------

    private static void printList(List<Transaction> list) {
        if (list.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            System.out.printf(Locale.US, "%3d. %s%n", i + 1, describe(list.get(i)));
        }
    }

    private static void report(String title, List<Transaction> list) {
        if (list.isEmpty()) {
            System.out.println("No transactions for " + title + ".");
            return;
        }
        System.out.println();
        System.out.println("=== " + title + " ===");
        printTotals("Expenses by category",
                BudgetManager.totalsByCategory(list, TransactionType.EXPENSE),
                BudgetManager.total(list, TransactionType.EXPENSE));
        printTotals("Income by category",
                BudgetManager.totalsByCategory(list, TransactionType.INCOME),
                BudgetManager.total(list, TransactionType.INCOME));
        System.out.println("Net balance: " + money(BudgetManager.balance(list)));
    }

    private static void printTotals(String heading, Map<Category, BigDecimal> totals, BigDecimal grandTotal) {
        System.out.println();
        System.out.println(heading + ":");
        if (totals.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        totals.entrySet().stream()
                .sorted(Map.Entry.<Category, BigDecimal>comparingByValue().reversed())
                .forEach(e -> {
                    BigDecimal percent = e.getValue().multiply(BigDecimal.valueOf(100))
                            .divide(grandTotal, 1, RoundingMode.HALF_UP);
                    System.out.printf(Locale.US, "  %-14s %14s  (%s%%)%n",
                            e.getKey(), money(e.getValue()), percent);
                });
        System.out.printf(Locale.US, "  %-14s %14s%n", "TOTAL", money(grandTotal));
    }

    private static String describe(Transaction t) {
        return String.format(Locale.US, "%s  %-7s %-13s %14s  %s",
                t.getDate(), t.getType(), t.getCategory(), money(t.getAmount()), t.getDescription());
    }

    private static String money(BigDecimal value) {
        return String.format(Locale.US, "%,.2f", value);
    }

    // ---- input -----------------------------------------------------------------------------

    private static String ask(String prompt) {
        System.out.print(prompt);
        if (!IN.hasNextLine()) {
            throw new EndOfInputException();
        }
        return IN.nextLine();
    }

    /** Keeps asking until the parser accepts the answer; shows the parser's message on a bad answer. */
    private static <T> T askValid(String prompt, Function<String, T> parser) {
        while (true) {
            String line = ask(prompt).trim();
            try {
                return parser.apply(line);
            } catch (IllegalArgumentException e) {
                System.out.println("  Invalid: " + e.getMessage());
            }
        }
    }

    private static LocalDate parseDate(String text) {
        if (text.isEmpty()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Use the format yyyy-MM-dd, for example 2026-11-18.");
        }
    }

    private static YearMonth parseMonth(String text) {
        if (text.isEmpty()) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(text);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Use the format yyyy-MM, for example 2026-11.");
        }
    }

    private static BigDecimal parseAmount(String text) {
        BigDecimal value;
        try {
            value = new BigDecimal(text.replace(",", "").replace(" ", ""));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a number such as 2500 or 2500.50.");
        }
        return Transaction.normalizeAmount(value);
    }

    private static int parseInt(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a whole number.");
        }
    }
}
