package model;

import model.enums.AccountType;

import java.math.BigDecimal;
import java.util.Objects;

public class Account {

    private String accountNumber;
    private BigDecimal balance;
    private AccountType type;
    private boolean active;
    private long clientId;

    public Account(String accountNumber, long clientId, AccountType type,
                   BigDecimal balance, boolean active) {
        this.accountNumber = accountNumber;
        this.clientId = clientId;
        this.type = type;
        this.balance = balance != null ? balance : BigDecimal.ZERO;
        this.active = active;
    }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public AccountType getType() { return type; }
    public void setType(AccountType type) { this.type = type; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public long getClientId() { return clientId; }
    public void setClientId(long clientId) { this.clientId = clientId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Account)) return false;
        Account other = (Account) o;
        return Objects.equals(accountNumber, other.accountNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(accountNumber);
    }

    @Override
    public String toString() {
        return "Account{" +
                "accountNumber='" + accountNumber + '\'' +
                ", clientId=" + clientId +
                ", type=" + type +
                ", balance=" + balance +
                ", active=" + active +
                '}';
    }
}
