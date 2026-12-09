package bank.account;

import bank.exception.BankException;
import bank.exception.InsufficientFundsException;
import bank.model.Customer;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Everyday account: no withdrawal limit, but may go negative up to an overdraft limit. */
public class CheckingAccount extends Account {

    private final BigDecimal overdraftLimit;

    public CheckingAccount(String id, Customer owner, InterestStrategy interestStrategy, BigDecimal overdraftLimit) {
        super(id, owner, interestStrategy);
        this.overdraftLimit = overdraftLimit;
    }

    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }

    @Override
    protected void checkDebitAllowed(BigDecimal amount, LocalDate date) throws BankException {
        BigDecimal available = getBalance().add(overdraftLimit);
        if (amount.compareTo(available) > 0) {
            throw new InsufficientFundsException("Account " + getId() + " has only " + available
                    + " available (including overdraft) but " + amount + " was requested");
        }
    }
}
