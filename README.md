# CSC 303 GROUP 10 Java Budget Tracker

A desktop budget tracking application built with **Java 25**, **JavaFX (OpenJFX 25)**, and **Gradle**, backed by local CSV file persistence.

## Features
- **Summary Header & User Switcher:** Displays live **Total Balance**, **Total Income**, and **Total Expenses**, along with an **Active User** dropdown and quick-add input (`user.csv`).
- **Transactions:** Add, update, and delete income or expense entries with date, category, and description (`transactions.csv`). Starter categories (`Food`, `Transport`, `Bills`, `Salary`) are seeded automatically if `categories.csv` is empty.
- **Expenses:** Filtered expense history table paired with a live category **Expense Breakdown** `PieChart`.
- **Budgets:** Set, update, and delete spending limits per category and period (`Weekly`, `Monthly`, `Yearly`), with real-time **Spent**, **Remaining**, and **Status** (`On Track` / `Over Budget`) tracking (`budget.csv`).
- **CSV Persistence:** All data is automatically saved to and loaded from local CSV files in the `app/` directory.

## Tech Stack
- **Language:** Java 25
- **UI Framework:** JavaFX (OpenJFX 25, FXML, CSS)
- **Build Tool:** Gradle (Kotlin DSL)
- **Storage:** Local CSV files (`CsvParser`)

## Project Structure
```text
app/src/main/
├── java/org/example/
│   ├── BudgetApp.java           # JavaFX application entry point
│   ├── DashboardController.java # UI controller wired to backend lists
│   ├── BudgetTracker.java       # Backend facade
│   ├── Models.java              # User, Transaction, Budget, Category models
│   ├── TransactionList.java     # Transaction CRUD + CSV persistence
│   ├── BudgetList.java          # Budget CRUD + CSV persistence
│   ├── CategoryList.java        # Category CRUD + CSV persistence
│   ├── UserList.java            # User CRUD + CSV persistence
│   └── CsvParser.java           # CSV read/write utility
└── resources/org/example/
    ├── dashboard.fxml           # JavaFX layout
    └── styles.css               # UI styling
```

## Prerequisites
- **JDK 25** installed and configured in `JAVA_HOME`

## How to Run
Run with `--no-configuration-cache` to avoid the OpenJFX Gradle plugin conflict with Gradle 9's configuration cache:

**Windows (PowerShell):**
```powershell
.\gradlew.bat run --no-configuration-cache
```

**macOS / Linux:**
```bash
./gradlew run --no-configuration-cache
```

## Running Tests
```powershell
.\gradlew.bat test
```