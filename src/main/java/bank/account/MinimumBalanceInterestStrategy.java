package bank.account;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Pays a monthly rate only when the balance reaches a minimum. */
public class MinimumBalanceInterestStrategy implements InterestStrategy {

    private final BigDecimal monthlyRate;
    private final BigDecimal minimumBalance;

    public MinimumBalanceInterestStrategy(BigDecimal monthlyRate, BigDecimal minimumBalance) {
        this.monthlyRate = monthlyRate;
        this.minimumBalance = minimumBalance;
    }

    @Override
    public BigDecimal calculateInterest(BigDecimal balance) {
        if (balance.compareTo(minimumBalance) < 0 || balance.signum() <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return balance.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
    }
}
