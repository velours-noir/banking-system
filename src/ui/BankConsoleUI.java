package ui;

import exception.ClientNotFoundException;
import model.Client;
import model.Transaction;
import model.enums.AccountType;
import service.AccountService;
import service.ClientService;
import service.TransactionService;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class BankConsoleUI {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ClientService clientService = new ClientService();
    private final AccountService accountService = new AccountService();
    private final TransactionService transactionService = new TransactionService(accountService);
    private final Scanner scanner = new Scanner(System.in);

    // ─────────────────────────── MAIN LOOP ───────────────────────────

    public void start() {
        while (true) {
            printMenu();
            int choice = readInt("Choose an option: ");

            try {
                switch (choice) {
                    case 1  -> createClient();
                    case 2  -> createAccount();
                    case 3  -> deposit();
                    case 4  -> withdraw();
                    case 5  -> transfer();
                    case 6  -> closeAccount();
                    case 7  -> showClients();
                    case 8  -> showClientAccounts();
                    case 9  -> showTransactionHistory();
                    case 10 -> deleteClient();
                    case 0  -> {
                        System.out.println("Goodbye!");
                        scanner.close();
                        return;
                    }
                    default -> System.out.println("Unknown option. Try again.");
                }
            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("""

                ╔══════════════════════╗
                ║      BANK MENU       ║
                ╠══════════════════════╣
                ║  1.  Create client   ║
                ║  2.  Create account  ║
                ║  3.  Deposit         ║
                ║  4.  Withdraw        ║
                ║  5.  Transfer        ║
                ║  6.  Close account   ║
                ║  7.  Show clients    ║
                ║  8.  Show accounts   ║
                ║  9.  Transactions    ║
                ║  10. Delete client   ║
                ║  0.  Exit            ║
                ╚══════════════════════╝""");
    }

    // ─────────────────────────── INPUT UTILITIES ───────────────────────────

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }

    private long readLong(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Long.parseLong(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }

    private BigDecimal readBigDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Try again.");
            }
        }
    }

    private AccountType readAccountType() {
        while (true) {
            System.out.print("Account type (DEBIT / CREDIT / SAVINGS): ");
            String input = scanner.nextLine().trim().toUpperCase();
            try {
                return AccountType.valueOf(input);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid type. Enter DEBIT, CREDIT, or SAVINGS.");
            }
        }
    }

    private String readName(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.matches("[a-zA-Z'\\-]+")) {
                return input;
            }
            System.out.println("Invalid input. Only letters, hyphens, and apostrophes are allowed.");
        }
    }

    private String readEmail() {
        while (true) {
            System.out.print("Email: ");
            String input = scanner.nextLine().trim();
            if (input.matches("^[\\w.+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
                return input;
            }
            System.out.println("Invalid email format. Example: user@example.com");
        }
    }

    private String readPhone() {
        while (true) {
            System.out.print("Phone (e.g. +380991234567): ");
            String input = scanner.nextLine().trim();
            if (input.matches("\\+?\\d{9,15}")) {
                return input;
            }
            System.out.println("Invalid phone. Digits only with optional leading '+', 9–15 digits total.");
        }
    }

    private String readAccountNumber(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim().toUpperCase();
    }

    // ─────────────────────────── CLIENT METHODS ───────────────────────────

    private void createClient() {
        String firstName = readName("First name: ");
        String lastName  = readName("Last name: ");
        String email     = readEmail();
        String phone     = readPhone();

        Client client = clientService.createClient(firstName, lastName, email, phone);
        System.out.println("Client created successfully:");
        printClient(client);
    }

    private void showClients() {
        List<Client> clients = clientService.getAllClients();
        if (clients.isEmpty()) {
            System.out.println("No clients found.");
            return;
        }
        System.out.println("─── All Clients ───────────────────────────────");
        clients.forEach(this::printClient);
    }

    private void deleteClient() {
        long id = readLong("Enter client ID to delete: ");
        clientService.deleteClient(id);
        System.out.println("Client " + id + " deleted.");
    }

    private void printClient(Client c) {
        System.out.printf("  ID: %-20d  %s %s  |  %s  |  %s%n",
                c.getId(), c.getFirstName(), c.getLastName(),
                c.getEmail(), c.getPhone());
    }

    // ─────────────────────────── ACCOUNT METHODS ───────────────────────────

    private void createAccount() {
        long clientId = readLong("Client ID: ");
        clientService.getClientById(clientId)
                .orElseThrow(() -> new ClientNotFoundException(
                        "Client with id " + clientId + " not found"));

        AccountType type = readAccountType();
        var account = accountService.createAccount(clientId, type);

        System.out.println("Account created successfully:");
        System.out.printf("  Number: %-25s  Type: %-8s  Balance: 0.00%n",
                account.getAccountNumber(), account.getType());
    }

    private void showClientAccounts() {
        long clientId = readLong("Enter client ID: ");
        var accounts = accountService.getAccountsByClientId(clientId);
        if (accounts.isEmpty()) {
            System.out.println("No accounts found for client " + clientId + ".");
            return;
        }
        System.out.println("─── Accounts for client " + clientId + " ───────────────");
        accounts.forEach(acc -> System.out.printf(
                "  %-25s  Type: %-8s  Balance: %10.2f  [%s]%n",
                acc.getAccountNumber(),
                acc.getType(),
                acc.getBalance(),
                acc.isActive() ? "Active" : "Closed"
        ));
    }

    private void closeAccount() {
        String accNumber = readAccountNumber("Account number: ");
        accountService.closeAccount(accNumber);
        System.out.println("Account " + accNumber + " has been closed.");
    }

    // ─────────────────────────── TRANSACTION METHODS ───────────────────────────

    private void deposit() {
        String acc    = readAccountNumber("Account number: ");
        BigDecimal amount = readBigDecimal("Amount: ");
        transactionService.deposit(acc, amount);
        System.out.printf("Deposit of %.2f to %s — successful.%n", amount, acc);
    }

    private void withdraw() {
        String acc    = readAccountNumber("Account number: ");
        BigDecimal amount = readBigDecimal("Amount: ");
        transactionService.withdraw(acc, amount);
        System.out.printf("Withdrawal of %.2f from %s — successful.%n", amount, acc);
    }

    private void transfer() {
        String from   = readAccountNumber("From account: ");
        String to     = readAccountNumber("To account: ");
        BigDecimal amount = readBigDecimal("Amount: ");
        transactionService.transfer(from, to, amount);
        System.out.printf("Transfer of %.2f from %s to %s — successful.%n", amount, from, to);
    }

    private void showTransactionHistory() {
        System.out.println("1. History for a specific account");
        System.out.println("2. All transactions");
        int choice = readInt("Choose: ");

        List<Transaction> txs = (choice == 1)
                ? transactionService.getTransactionsByAccount(readAccountNumber("Account number: "))
                : transactionService.getAllTransactions();

        if (txs.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        System.out.println("─── Transaction History ────────────────────────");
        txs.forEach(this::printTransaction);
    }

    private void printTransaction(Transaction t) {
        String direction = t.getToAccount() != null
                ? t.getFromAccount() + " -> " + t.getToAccount()
                : t.getFromAccount();
        System.out.printf("  [%s]  %-9s  %-55s  %.2f%n",
                t.getDate().format(DATE_FMT),
                t.getType(),
                direction,
                t.getAmount());
    }
}
