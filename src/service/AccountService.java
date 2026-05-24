package service;

import exception.AccountInactiveException;
import exception.AccountNotFoundException;
import exception.InsufficientFundsException;
import exception.NegativeOperationException;
import model.Account;
import model.enums.AccountType;
import util.IdGenerator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Manages account operations. All balance mutations go through this service.
 */
public class AccountService {

    private final Map<String, Account> accounts = new HashMap<>();

    public Account createAccount(long clientId, AccountType type) {
        String accountNumber = "ACC" + IdGenerator.generateId();
        Account account = new Account(accountNumber, clientId, type, BigDecimal.ZERO, true);
        accounts.put(accountNumber, account);
        return account;
    }

    public Optional<Account> getAccountByNumber(String accountNumber) {
        return Optional.ofNullable(accounts.get(accountNumber));
    }

    public List<Account> getAccountsByClientId(long clientId) {
        return accounts.values().stream()
                .filter(acc -> acc.getClientId() == clientId)
                .toList();
    }

    public List<Account> getAllAccounts() {
        return new ArrayList<>(accounts.values());
    }

    public void deposit(String accountNumber, BigDecimal amount) {
        Account account = requireAccount(accountNumber);
        requireActive(account);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new NegativeOperationException("Deposit amount must be positive");
        }

        account.setBalance(account.getBalance().add(amount));
    }

    public void withdraw(String accountNumber, BigDecimal amount) {
        Account account = requireAccount(accountNumber);
        requireActive(account);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new NegativeOperationException("Withdraw amount must be positive");
        }

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds on account " + accountNumber);
        }

        account.setBalance(account.getBalance().subtract(amount));
    }

    public void setActive(String accountNumber, boolean active) {
        requireAccount(accountNumber).setActive(active);
    }

    public void closeAccount(String accountNumber) {
        Account account = requireAccount(accountNumber);

        if (!account.isActive()) {
            throw new AccountInactiveException("Account " + accountNumber + " is already closed");
        }

        account.setActive(false);
    }

    private Account requireAccount(String accountNumber) {
        return getAccountByNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Account " + accountNumber + " not found"));
    }

    private void requireActive(Account account) {
        if (!account.isActive()) {
            throw new AccountInactiveException(
                    "Account " + account.getAccountNumber() + " is inactive");
        }
    }
}
