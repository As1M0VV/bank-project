package bank.account;

import bank.exception.BankException;
import bank.exception.InsufficientFundsException;
import bank.exception.WithdrawalLimitExceededException;
import bank.model.Customer;
import bank.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/** Saving account: never negative, and only a few withdrawals/transfers out per calendar month. */
public class SavingsAccount extends Account {

    private final int maxDebitsPerMonth;

    public SavingsAccount(String id, Customer owner, InterestStrategy interestStrategy, int maxDebitsPerMonth) {
        super(id, owner, interestStrategy);
        this.maxDebitsPerMonth = maxDebitsPerMonth;
    }

    public int getMaxDebitsPerMonth() {
        return maxDebitsPerMonth;
    }

    @Override
    protected void checkDebitAllowed(BigDecimal amount, LocalDate date) throws BankException {
        if (amount.compareTo(getBalance()) > 0) {
            throw new InsufficientFundsException("Account " + getId() + " has balance " + getBalance()
                    + " but " + amount + " was requested");
        }
        YearMonth month = YearMonth.from(date);
        long debitsThisMonth = getHistory().stream()
                .filter(Transaction::isDebit)
                .filter(t -> YearMonth.from(t.date()).equals(month))
                .count();
        if (debitsThisMonth >= maxDebitsPerMonth) {
            throw new WithdrawalLimitExceededException("Account " + getId() + " already has "
                    + debitsThisMonth + " withdrawals in " + month + " (limit " + maxDebitsPerMonth + ")");
        }
    }
}
