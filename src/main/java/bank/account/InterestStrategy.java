package bank.account;

import java.math.BigDecimal;

/** Strategy pattern: how much interest a balance earns in one month. */
public interface InterestStrategy {

    /** Returns the interest for one month, rounded to 2 decimals; never negative. */
    BigDecimal calculateInterest(BigDecimal balance);
}
