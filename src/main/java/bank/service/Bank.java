package bank.service;

import bank.account.Account;
import bank.account.AccountFactory;
import bank.account.AccountType;
import bank.exception.AccountFrozenException;
import bank.exception.AccountNotFoundException;
import bank.exception.BankException;
import bank.exception.DuplicateAccountException;
import bank.exception.InvalidTransferException;
import bank.model.Customer;
import bank.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The bank: owns the accounts and coordinates operations between them.
 * The account factory and id generator are injected so tests can control both.
 */
public class Bank {

    private final AccountFactory accountFactory;
    private final Supplier<String> idGenerator;
    private final Map<String, Account> accounts = new LinkedHashMap<>();

    public Bank(AccountFactory accountFactory, Supplier<String> idGenerator) {
        this.accountFactory = accountFactory;
        this.idGenerator = idGenerator;
    }

    public Account openAccount(AccountType type, Customer owner) throws BankException {
        String id = idGenerator.get();
        if (accounts.containsKey(id)) {
            throw new DuplicateAccountException("An account with id " + id + " already exists");
        }
        Account account = accountFactory.create(type, id, owner);
        accounts.put(id, account);
        return account;
    }

    public Account getAccount(String id) throws AccountNotFoundException {
        Account account = accounts.get(id);
        if (account == null) {
            throw new AccountNotFoundException("No account with id " + id);
        }
        return account;
    }

    public void deposit(String accountId, BigDecimal amount, LocalDate date) throws BankException {
        getAccount(accountId).deposit(amount, date);
    }

    public void withdraw(String accountId, BigDecimal amount, LocalDate date) throws BankException {
        getAccount(accountId).withdraw(amount, date);
    }

    /**
     * Moves money between two accounts. Everything that can fail is checked before any
     * balance changes, so a failed transfer never leaves one side updated.
     */
    public void transfer(String fromId, String toId, BigDecimal amount, LocalDate date) throws BankException {
        if (fromId.equals(toId)) {
            throw new InvalidTransferException("Cannot transfer from account " + fromId + " to itself");
        }
        Account from = getAccount(fromId);
        Account to = getAccount(toId);
        if (to.isFrozen()) {
            throw new AccountFrozenException("Account " + toId + " is frozen and cannot receive money");
        }
        from.transferOut(amount, date);
        to.transferIn(amount, date);
    }

    public List<Transaction> getTransactionHistory(String accountId) throws AccountNotFoundException {
        return getAccount(accountId).getHistory();
    }

    public void freezeAccount(String accountId) throws AccountNotFoundException {
        getAccount(accountId).freeze();
    }

    public void unfreezeAccount(String accountId) throws AccountNotFoundException {
        getAccount(accountId).unfreeze();
    }

    /**
     * Pays one month of interest on every account that is not frozen.
     *
     * @return how many accounts actually received interest
     */
    public int applyMonthlyInterest(LocalDate date) throws AccountFrozenException {
        int paid = 0;
        for (Account account : accounts.values()) {
            if (account.isFrozen()) {
                continue;
            }
            if (account.applyMonthlyInterest(date).signum() > 0) {
                paid++;
            }
        }
        return paid;
    }
}
