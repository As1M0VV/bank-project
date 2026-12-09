package bank.account;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Pays a fixed monthly rate on any positive balance. */
public class FixedRateInterestStrategy implements InterestStrategy {

    private final BigDecimal monthlyRate;

    public FixedRateInterestStrategy(BigDecimal monthlyRate) {
        this.monthlyRate = monthlyRate;
    }

    @Override
    public BigDecimal calculateInterest(BigDecimal balance) {
        if (balance.signum() <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return balance.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
    }
}
