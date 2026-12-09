package bank.account;

import bank.exception.InsufficientFundsException;
import bank.exception.WithdrawalLimitExceededException;
import bank.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SavingsAccountTest {

    private static final LocalDate DEC_1 = LocalDate.of(2026, 12, 1);

    private SavingsAccount account;

    @BeforeEach
    void setUp() throws Exception {
        account = new SavingsAccount("SAV-1", new Customer("C1", "Ayse"),
                new FixedRateInterestStrategy(new BigDecimal("0.004")), 3);
        account.deposit(new BigDecimal("1000"), DEC_1);
    }

    private static BigDecimal money(String value) {
        return new BigDecimal(value);
    }

    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, money(expected).compareTo(actual), "expected " + expected + " but was " + actual);
    }

    @Test
    void withdraw_withinBalance_decreasesBalance() throws Exception {
        account.withdraw(money("400"), DEC_1);

        assertMoney("600", account.getBalance());
    }

    @Test
    void withdraw_wholeBalance_leavesZero() throws Exception {
        account.withdraw(money("1000"), DEC_1);

        assertMoney("0", account.getBalance());
    }

    @Test
    void withdraw_moreThanBalance_throwsInsufficientFundsException() {
        assertThrows(InsufficientFundsException.class, () -> account.withdraw(money("1000.01"), DEC_1));
    }

    @Test
    void withdraw_fourthInSameMonth_throwsWithdrawalLimitExceededException() throws Exception {
        account.withdraw(money("10"), DEC_1);
        account.withdraw(money("10"), DEC_1.plusDays(5));
        account.withdraw(money("10"), DEC_1.plusDays(10));

        assertThrows(WithdrawalLimitExceededException.class,
                () -> account.withdraw(money("10"), DEC_1.plusDays(20)));
    }

    @Test
    void withdraw_afterLimitInPreviousMonth_isAllowedInNewMonth() throws Exception {
        account.withdraw(money("10"), DEC_1);
        account.withdraw(money("10"), DEC_1);
        account.withdraw(money("10"), DEC_1);

        account.withdraw(money("10"), LocalDate.of(2027, 1, 2));

        assertMoney("960", account.getBalance());
    }

    @Test
    void transferOut_countsTowardsMonthlyLimit() throws Exception {
        account.transferOut(money("10"), DEC_1);
        account.transferOut(money("10"), DEC_1);
        account.withdraw(money("10"), DEC_1);

        assertThrows(WithdrawalLimitExceededException.class, () -> account.transferOut(money("10"), DEC_1));
    }

    @Test
    void deposit_doesNotCountTowardsMonthlyLimit() throws Exception {
        account.deposit(money("10"), DEC_1);
        account.deposit(money("10"), DEC_1);
        account.deposit(money("10"), DEC_1);

        account.withdraw(money("10"), DEC_1);

        assertMoney("1020", account.getBalance());
    }

    @Test
    void applyMonthlyInterest_paysFixedRate() throws Exception {
        BigDecimal interest = account.applyMonthlyInterest(DEC_1);

        assertMoney("4", interest);
        assertMoney("1004", account.getBalance());
    }
}
