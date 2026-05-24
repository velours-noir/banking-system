package service;

import exception.AccountInactiveException;
import exception.AccountNotFoundException;
import model.Account;
import model.Transaction;
import model.enums.TransactionType;
import util.IdGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Coordinates multi-step transaction operations and maintains transaction history.
 * All balance mutations are delegated to {@link AccountService}.
 */
public class TransactionService {

    private final List<Transaction> transactions = new ArrayList<>();
    private final AccountService accountService;

    public TransactionService(AccountService accountService) {
        this.accountService = accountService;
    }

    public Transaction deposit(String accountNumber, BigDecimal amount) {
        accountService.deposit(accountNumber, amount);

        Transaction tx = new Transaction(
                IdGenerator.generateId(),
                accountNumber,
                null,
                amount,
                LocalDateTime.now(),
                TransactionType.DEPOSIT
        );
        transactions.add(tx);
        return tx;
    }

    public Transaction withdraw(String accountNumber, BigDecimal amount) {
        accountService.withdraw(accountNumber, amount);

        Transaction tx = new Transaction(
                IdGenerator.generateId(),
                accountNumber,
                null,
                amount,
                LocalDateTime.now(),
                TransactionType.WITHDRAW
        );
        transactions.add(tx);
        return tx;
    }

    /**
     * Transfers funds between two accounts.
     * Both accounts are validated before any balance is modified to minimise
     * the risk of partial-state corruption.
     */
    public Transaction transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
        // Pre-validate destination so we don't leave balances in a half-changed state
        Account destination = accountService.getAccountByNumber(toAccountNumber)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Destination account " + toAccountNumber + " not found"));

        if (!destination.isActive()) {
            throw new AccountInactiveException(
                    "Destination account " + toAccountNumber + " is inactive");
        }

        accountService.withdraw(fromAccountNumber, amount);
        accountService.deposit(toAccountNumber, amount);

        Transaction tx = new Transaction(
                IdGenerator.generateId(),
                fromAccountNumber,
                toAccountNumber,
                amount,
                LocalDateTime.now(),
                TransactionType.TRANSFER
        );
        transactions.add(tx);
        return tx;
    }

    public List<Transaction> getTransactionsByAccount(String accountNumber) {
        return transactions.stream()
                .filter(t -> accountNumber.equals(t.getFromAccount())
                          || accountNumber.equals(t.getToAccount()))
                .collect(Collectors.toList());
    }

    public List<Transaction> getAllTransactions() {
        return new ArrayList<>(transactions);
    }
}
