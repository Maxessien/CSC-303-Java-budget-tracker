# Personal Budget Tracker (Java)

Console app for recording income and expenses, saved to a CSV file, with reports grouped by category.

## Run

Needs JDK 14 or newer (tested on 21).

    mkdir out
    javac -d out src/*.java
    java -cp out Main                 # uses transactions.csv in the current folder
    java -cp out Main mydata.csv      # or choose the file

## Structure

| Class | Role |
|---|---|
| `Transaction` | Immutable, validated entry (date, type, category, amount, description) |
| `Category`, `TransactionType` | Enums, so values can't be misspelled or mixed up |
| `TransactionRepository` | Storage interface |
| `CsvTransactionRepository` | CSV implementation (quoting, safe save, line-numbered errors) |
| `BudgetManager` | Add/remove/filter/group/total logic |
| `Main` | Menu and input handling only |

## Design decisions

- Money is `BigDecimal` with at most 2 decimal places, never `double`, so totals are exact.
- CSV fields are quoted when needed, so descriptions containing commas or quotes survive saving and loading.
- Saving writes a temp file then swaps it in, and `BudgetManager` saves before changing memory, so a failure cannot leave file and memory out of sync.
- A malformed CSV line stops loading with its line number instead of being skipped, and the file is never overwritten.
- `BudgetManager` depends on the `TransactionRepository` interface, so storage can be swapped without touching other classes.

## CSV format

    date,type,category,amount,description
    2026-11-03,EXPENSE,FOOD,3500.00,"Lunch, with ""friends"""
