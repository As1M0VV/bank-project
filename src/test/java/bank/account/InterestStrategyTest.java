package bank.account;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InterestStrategyTest {

    private static final BigDecimal RATE = new BigDecimal("0.01");

    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), "expected " + expected + " but was " + actual);
    }

    @Test
    void fixedRate_paysRateOnPositiveBalance() {
        assertMoney("12.35", new FixedRateInterestStrategy(RATE).calculateInterest(new BigDecimal("1234.50")));
    }

    @Test
    void fixedRate_paysNothingOnZeroBalance() {
        assertMoney("0", new FixedRateInterestStrategy(RATE).calculateInterest(BigDecimal.ZERO));
    }

    @Test
    void fixedRate_paysNothingOnNegativeBalance() {
        assertMoney("0", new FixedRateInterestStrategy(RATE).calculateInterest(new BigDecimal("-50")));
    }

    @Test
    void minimumBalance_paysRateWhenBalanceReachesMinimum() {
        InterestStrategy strategy = new MinimumBalanceInterestStrategy(RATE, new BigDecimal("1000"));
        assertMoney("10.00", strategy.calculateInterest(new BigDecimal("1000")));
    }

    @Test
    void minimumBalance_paysNothingWhenBalanceBelowMinimum() {
        InterestStrategy strategy = new MinimumBalanceInterestStrategy(RATE, new BigDecimal("1000"));
        assertMoney("0", strategy.calculateInterest(new BigDecimal("999.99")));
    }

    @Test
    void minimumBalance_paysNothingOnNegativeBalance() {
        InterestStrategy strategy = new MinimumBalanceInterestStrategy(RATE, BigDecimal.ZERO);
        assertMoney("0", strategy.calculateInterest(new BigDecimal("-10")));
    }
}
