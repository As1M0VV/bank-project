package bank.account;

import bank.model.Customer;

import java.math.BigDecimal;

/** Builds accounts with the bank's standard rules and rates. */
public class DefaultAccountFactory implements AccountFactory {

    static final BigDecimal CHECKING_MONTHLY_RATE = new BigDecimal("0.001");
    static final BigDecimal CHECKING_MINIMUM_BALANCE = new BigDecimal("1000");
    static final BigDecimal CHECKING_OVERDRAFT_LIMIT = new BigDecimal("500");
    static final BigDecimal SAVINGS_MONTHLY_RATE = new BigDecimal("0.004");
    static final int SAVINGS_MAX_DEBITS_PER_MONTH = 3;

    @Override
    public Account create(AccountType type, String id, Customer owner) {
        return switch (type) {
            case CHECKING -> new CheckingAccount(id, owner,
                    new MinimumBalanceInterestStrategy(CHECKING_MONTHLY_RATE, CHECKING_MINIMUM_BALANCE),
                    CHECKING_OVERDRAFT_LIMIT);
            case SAVINGS -> new SavingsAccount(id, owner,
                    new FixedRateInterestStrategy(SAVINGS_MONTHLY_RATE),
                    SAVINGS_MAX_DEBITS_PER_MONTH);
        };
    }
}
