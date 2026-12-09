package bank.account;

import bank.exception.AccountFrozenException;
import bank.exception.InsufficientFundsException;
import bank.exception.InvalidAmountException;
import bank.model.Customer;
import bank.model.Transaction;
import bank.model.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CheckingAccountTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 1);

    private CheckingAccount account;

    @BeforeEach
    void setUp() {
        account = new CheckingAccount("CHK-1", new Customer("C1", "Ayse"),
                new MinimumBalanceInterestStrategy(new BigDecimal("0.001"), new BigDecimal("1000")),
                new BigDecimal("500"));
    }

    private static BigDecimal money(String value) {
        return new BigDecimal(value);
    }

    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, money(expected).compareTo(actual), "expected " + expected + " but was " + actual);
    }

    @Test
    void deposit_increasesBalance() throws Exception {
        account.deposit(money("250"), DATE);

        assertMoney("250", account.getBalance());
    }

    @Test
    void deposit_zeroAmount_throwsInvalidAmountException() {
        assertThrows(InvalidAmountException.class, () -> account.deposit(BigDecimal.ZERO, DATE));
    }

    @Test
    void deposit_negativeAmount_throwsInvalidAmountException() {
        assertThrows(InvalidAmountException.class, () -> account.deposit(money("-5"), DATE));
    }

    @Test
    void deposit_nullAmount_throwsInvalidAmountException() {
        assertThrows(InvalidAmountException.class, () -> account.deposit(null, DATE));
    }

    @Test
    void withdraw_decreasesBalance() throws Exception {
        account.deposit(money("300"), DATE);

        account.withdraw(money("100"), DATE);

        assertMoney("200", account.getBalance());
    }

    @Test
    void withdraw_withinOverdraft_allowsNegativeBalance() throws Exception {
        account.deposit(money("100"), DATE);

        account.withdraw(money("600"), DATE);

        assertMoney("-500", account.getBalance());
    }

    @Test
    void withdraw_beyondOverdraft_throwsInsufficientFundsException() throws Exception {
        account.deposit(money("100"), DATE);

        assertThrows(InsufficientFundsException.class, () -> account.withdraw(money("600.01"), DATE));
    }

    @Test
    void withdraw_beyondOverdraft_leavesBalanceUnchanged() throws Exception {
        account.deposit(money("100"), DATE);

        assertThrows(InsufficientFundsException.class, () -> account.withdraw(money("1000"), DATE));

        assertMoney("100", account.getBalance());
    }

    @Test
    void withdraw_zeroAmount_throwsInvalidAmountException() {
        assertThrows(InvalidAmountException.class, () -> account.withdraw(BigDecimal.ZERO, DATE));
    }

    @Test
    void freeze_marksAccountFrozen() {
        account.freeze();

        assertTrue(account.isFrozen());
    }

    @Test
    void deposit_onFrozenAccount_throwsAccountFrozenException() {
        account.freeze();

        assertThrows(AccountFrozenException.class, () -> account.deposit(money("10"), DATE));
    }

    @Test
    void withdraw_onFrozenAccount_throwsAccountFrozenException() throws Exception {
        account.deposit(money("100"), DATE);
        account.freeze();

        assertThrows(AccountFrozenException.class, () -> account.withdraw(money("10"), DATE));
    }

    @Test
    void unfreeze_allowsDepositsAgain() throws Exception {
        account.freeze();
        account.unfreeze();

        account.deposit(money("10"), DATE);

        assertFalse(account.isFrozen());
        assertMoney("10", account.getBalance());
    }

    @Test
    void transferOut_recordsTransferOutEntry() throws Exception {
        account.deposit(money("100"), DATE);

        account.transferOut(money("40"), DATE);

        Transaction last = account.getHistory().get(1);
        assertEquals(TransactionType.TRANSFER_OUT, last.type());
        assertMoney("60", account.getBalance());
    }

    @Test
    void transferOut_beyondOverdraft_throwsInsufficientFundsException() {
        assertThrows(InsufficientFundsException.class, () -> account.transferOut(money("501"), DATE));
    }

    @Test
    void transferIn_recordsTransferInEntry() throws Exception {
        account.transferIn(money("75"), DATE);

        assertEquals(TransactionType.TRANSFER_IN, account.getHistory().get(0).type());
        assertMoney("75", account.getBalance());
    }

    @Test
    void transferIn_onFrozenAccount_throwsAccountFrozenException() {
        account.freeze();

        assertThrows(AccountFrozenException.class, () -> account.transferIn(money("75"), DATE));
    }

    @Test
    void getHistory_recordsEveryOperationInOrderWithBalanceAfter() throws Exception {
        account.deposit(money("100"), DATE);
        account.withdraw(money("30"), DATE.plusDays(1));

        List<Transaction> history = account.getHistory();

        assertEquals(2, history.size());
        assertEquals(TransactionType.DEPOSIT, history.get(0).type());
        assertEquals(TransactionType.WITHDRAWAL, history.get(1).type());
        assertEquals(DATE.plusDays(1), history.get(1).date());
        assertMoney("70", history.get(1).balanceAfter());
    }

    @Test
    void getHistory_cannotBeModifiedFromOutside() {
        assertThrows(UnsupportedOperationException.class,
                () -> account.getHistory().add(new Transaction(TransactionType.DEPOSIT, money("1"), DATE, money("1"))));
    }

    @Test
    void applyMonthlyInterest_aboveMinimum_paysInterest() throws Exception {
        account.deposit(money("2000"), DATE);

        BigDecimal interest = account.applyMonthlyInterest(DATE);

        assertMoney("2", interest);
        assertMoney("2002", account.getBalance());
        assertEquals(TransactionType.INTEREST, account.getHistory().get(1).type());
    }

    @Test
    void applyMonthlyInterest_belowMinimum_paysNothingAndRecordsNothing() throws Exception {
        account.deposit(money("999"), DATE);

        BigDecimal interest = account.applyMonthlyInterest(DATE);

        assertMoney("0", interest);
        assertEquals(1, account.getHistory().size());
    }

    @Test
    void applyMonthlyInterest_onFrozenAccount_throwsAccountFrozenException() {
        account.freeze();

        assertThrows(AccountFrozenException.class, () -> account.applyMonthlyInterest(DATE));
    }
}
