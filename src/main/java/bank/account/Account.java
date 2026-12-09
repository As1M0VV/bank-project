package bank.account;

import bank.exception.AccountFrozenException;
import bank.exception.BankException;
import bank.exception.InvalidAmountException;
import bank.model.Customer;
import bank.model.Transaction;
import bank.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Template Method: deposit/withdraw/transfer share one fixed flow
 * (validate amount, check state, check account-specific rule, update, record).
 * Subclasses only supply the account-specific debit rule.
 */
public abstract class Account {

    private final String id;
    private final Customer owner;
    private final InterestStrategy interestStrategy;
    private final List<Transaction> history = new ArrayList<>();
    private BigDecimal balance = BigDecimal.ZERO.setScale(2);
    private AccountState state = new ActiveState();

    protected Account(String id, Customer owner, InterestStrategy interestStrategy) {
        this.id = id;
        this.owner = owner;
        this.interestStrategy = interestStrategy;
    }

    public String getId() {
        return id;
    }

    public Customer getOwner() {
        return owner;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public boolean isFrozen() {
        return state.isFrozen();
    }

    /** Read-only view of the history, oldest entry first. */
    public List<Transaction> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public void freeze() {
        state = new FrozenState();
    }

    public void unfreeze() {
        state = new ActiveState();
    }

    public void deposit(BigDecimal amount, LocalDate date) throws BankException {
        credit(amount, date, TransactionType.DEPOSIT);
    }

    public void withdraw(BigDecimal amount, LocalDate date) throws BankException {
        debit(amount, date, TransactionType.WITHDRAWAL);
    }

    /** Money leaving this account as part of a transfer. */
    public void transferOut(BigDecimal amount, LocalDate date) throws BankException {
        debit(amount, date, TransactionType.TRANSFER_OUT);
    }

    /** Money arriving in this account as part of a transfer. */
    public void transferIn(BigDecimal amount, LocalDate date) throws BankException {
        credit(amount, date, TransactionType.TRANSFER_IN);
    }

    /**
     * Adds one month of interest using this account's strategy.
     *
     * @return the interest paid (zero when none is due)
     */
    public BigDecimal applyMonthlyInterest(LocalDate date) throws AccountFrozenException {
        state.ensureTransactionsAllowed(id);
        BigDecimal interest = interestStrategy.calculateInterest(balance);
        if (interest.signum() > 0) {
            balance = balance.add(interest);
            record(TransactionType.INTEREST, interest, date);
        }
        return interest;
    }

    /** Account-specific rule: throw when this debit is not allowed. */
    protected abstract void checkDebitAllowed(BigDecimal amount, LocalDate date) throws BankException;

    private void credit(BigDecimal amount, LocalDate date, TransactionType type) throws BankException {
        validateAmount(amount);
        state.ensureTransactionsAllowed(id);
        balance = balance.add(amount);
        record(type, amount, date);
    }

    private void debit(BigDecimal amount, LocalDate date, TransactionType type) throws BankException {
        validateAmount(amount);
        state.ensureTransactionsAllowed(id);
        checkDebitAllowed(amount, date);
        balance = balance.subtract(amount);
        record(type, amount, date);
    }

    private void validateAmount(BigDecimal amount) throws InvalidAmountException {
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero but was " + amount);
        }
    }

    private void record(TransactionType type, BigDecimal amount, LocalDate date) {
        history.add(new Transaction(type, amount, date, balance));
    }
}
