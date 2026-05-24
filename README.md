# Banking System

A console-based banking application written in Java. Supports full client and account management with a complete transaction history.

## Features

| Feature | Details |
|---|---|
| Client management | Create, view, and delete clients |
| Account management | Open DEBIT, CREDIT, or SAVINGS accounts; close accounts |
| Transactions | Deposit, withdraw, transfer funds |
| History | Per-account or full transaction log |
| Input validation | Email, phone, name, and amount formats enforced at the UI layer |

## Project Structure

```
src/
├── exception/               # Custom runtime exceptions
│   ├── AccountInactiveException.java
│   ├── AccountNotFoundException.java
│   ├── ClientNotFoundException.java
│   ├── InsufficientFundsException.java
│   └── NegativeOperationException.java
├── model/                   # Domain models
│   ├── Client.java
│   ├── Account.java
│   ├── Transaction.java
│   └── enums/
│       ├── AccountType.java       (DEBIT, CREDIT, SAVINGS)
│       └── TransactionType.java   (DEPOSIT, WITHDRAW, TRANSFER)
├── service/                 # Business logic
│   ├── ClientService.java
│   ├── AccountService.java
│   └── TransactionService.java
├── ui/                      # Console interface
│   ├── Main.java
│   └── BankConsoleUI.java
└── util/
    └── IdGenerator.java     # UUID-based long ID generator
```

## Getting Started

### Prerequisites

- Java 17 or higher (uses text blocks and `List.toList()`)

### Run in IntelliJ IDEA

1. Open the project folder in IntelliJ IDEA.
2. Mark `src/` as the **Sources Root** (right-click → Mark Directory as → Sources Root).
3. Run `ui.Main`.

### Run from the command line

```bash
# Compile (from project root)
javac -d out -sourcepath src $(find src -name "*.java")

# Run
java -cp out ui.Main
```

## Architecture

```
BankConsoleUI
      │
      ├── ClientService       (create / find / delete clients)
      ├── AccountService      (open / close / deposit / withdraw)
      └── TransactionService  (deposit / withdraw / transfer + history)
                │
                └──► AccountService  (all balance mutations delegated here)
```

`TransactionService` owns the transaction log and coordinates multi-step operations (e.g. transfer), but delegates every actual balance change to `AccountService` — keeping the single source of truth for account state in one place.

## Limitations

- **In-memory storage only** — all data is lost when the application exits.
- **Single-threaded** — not designed for concurrent access.
- A real system would require database persistence and atomic (transactional) fund transfers.
