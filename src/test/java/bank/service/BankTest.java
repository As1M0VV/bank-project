package bank.service;

import bank.account.Account;
import bank.account.AccountType;
import bank.account.CheckingAccount;
import bank.account.DefaultAccountFactory;
import bank.account.SavingsAccount;
import bank.exception.AccountFrozenException;
import bank.exception.AccountNotFoundException;
import bank.exception.BankException;
import bank.exception.DuplicateAccountException;
import bank.exception.InsufficientFundsException;
import bank.exception.InvalidAmountException;
import bank.exception.InvalidTransferException;
import bank.model.Customer;
import bank.model.Transaction;
import bank.model.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BankTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 1);

    private final Customer ayse = new Customer("C1", "Ayse");
    private final Customer mehmet = new Customer("C2", "Mehmet");

    private Bank bank;
    private String checkingId;
    private String savingsId;

    @BeforeEach
    void setUp() throws Exception {
        AtomicInteger counter = new AtomicInteger();
        bank = new Bank(new DefaultAccountFactory(), () -> "ACC-" + counter.incrementAndGet());
        checkingId = bank.openAccount(AccountType.CHECKING, ayse).getId();
        savingsId = bank.openAccount(AccountType.SAVINGS, mehmet).getId();
    }

    private static BigDecimal money(String value) {
        return new BigDecimal(value);
    }

    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, money(expected).compareTo(actual), "expected " + expected + " but was " + actual);
    }

    private BigDecimal balanceOf(String id) throws AccountNotFoundException {
        return bank.getAccount(id).getBalance();
    }

    // --- openAccount / getAccount ---

    @Test
    void openAccount_createsAccountOfRequestedTypeWithGeneratedId() throws Exception {
        Account account = bank.openAccount(AccountType.SAVINGS, ayse);

        assertInstanceOf(SavingsAccount.class, account);
        assertEquals("ACC-3", account.getId());
        assertEquals(ayse, account.getOwner());
    }

    @Test
    void openAccount_newAccountStartsWithZeroBalanceAndNoHistory() throws Exception {
        Account account = bank.openAccount(AccountType.CHECKING, ayse);

        assertMoney("0", account.getBalance());
        assertTrue(account.getHistory().isEmpty());
    }

    @Test
    void openAccount_withAlreadyUsedId_throwsDuplicateAccountException() throws Exception {
        Bank fixedIdBank = new Bank(new DefaultAccountFactory(), () -> "SAME");
        fixedIdBank.openAccount(AccountType.CHECKING, ayse);

        assertThrows(DuplicateAccountException.class, () -> fixedIdBank.openAccount(AccountType.SAVINGS, ayse));
    }

    @Test
    void getAccount_returnsOpenedAccount() throws Exception {
        Account account = bank.getAccount(checkingId);

        assertInstanceOf(CheckingAccount.class, account);
        assertSame(account, bank.getAccount(checkingId));
    }

    @Test
    void getAccount_unknownId_throwsAccountNotFoundException() {
        assertThrows(AccountNotFoundException.class, () -> bank.getAccount("NOPE"));
    }

    // --- deposit / withdraw ---

    @Test
    void deposit_addsMoneyToAccount() throws Exception {
        bank.deposit(checkingId, money("150"), DATE);

        assertMoney("150", balanceOf(checkingId));
    }

    @Test
    void deposit_toUnknownAccount_throwsAccountNotFoundException() {
        assertThrows(AccountNotFoundException.class, () -> bank.deposit("NOPE", money("10"), DATE));
    }

    @Test
    void deposit_negativeAmount_throwsInvalidAmountException() {
        assertThrows(InvalidAmountException.class, () -> bank.deposit(checkingId, money("-1"), DATE));
    }

    @Test
    void withdraw_takesMoneyFromAccount() throws Exception {
        bank.deposit(savingsId, money("300"), DATE);

        bank.withdraw(savingsId, money("120"), DATE);

        assertMoney("180", balanceOf(savingsId));
    }

    @Test
    void withdraw_fromUnknownAccount_throwsAccountNotFoundException() {
        assertThrows(AccountNotFoundException.class, () -> bank.withdraw("NOPE", money("10"), DATE));
    }

    @Test
    void withdraw_moreThanSavingsBalance_throwsInsufficientFundsException() {
        assertThrows(InsufficientFundsException.class, () -> bank.withdraw(savingsId, money("1"), DATE));
    }

    // --- transfer ---

    @Test
    void transfer_movesMoneyBetweenAccounts() throws Exception {
        bank.deposit(checkingId, money("500"), DATE);

        bank.transfer(checkingId, savingsId, money("200"), DATE);

        assertMoney("300", balanceOf(checkingId));
        assertMoney("200", balanceOf(savingsId));
    }

    @Test
    void transfer_recordsTransferOutAndTransferInEntries() throws Exception {
        bank.deposit(checkingId, money("500"), DATE);

        bank.transfer(checkingId, savingsId, money("200"), DATE);

        List<Transaction> from = bank.getTransactionHistory(checkingId);
        List<Transaction> to = bank.getTransactionHistory(savingsId);
        assertEquals(TransactionType.TRANSFER_OUT, from.get(from.size() - 1).type());
        assertEquals(TransactionType.TRANSFER_IN, to.get(to.size() - 1).type());
    }

    @Test
    void transfer_toSameAccount_throwsInvalidTransferException() {
        assertThrows(InvalidTransferException.class,
                () -> bank.transfer(checkingId, checkingId, money("10"), DATE));
    }

    @Test
    void transfer_fromUnknownAccount_throwsAccountNotFoundException() {
        assertThrows(AccountNotFoundException.class, () -> bank.transfer("NOPE", savingsId, money("10"), DATE));
    }

    @Test
    void transfer_toUnknownAccount_throwsAccountNotFoundExceptionAndKeepsSourceBalance() throws Exception {
        bank.deposit(checkingId, money("100"), DATE);

        assertThrows(AccountNotFoundException.class, () -> bank.transfer(checkingId, "NOPE", money("10"), DATE));

        assertMoney("100", balanceOf(checkingId));
    }

    @Test
    void transfer_toFrozenAccount_throwsAccountFrozenExceptionAndKeepsBothBalances() throws Exception {
        bank.deposit(checkingId, money("100"), DATE);
        bank.freezeAccount(savingsId);

        assertThrows(AccountFrozenException.class, () -> bank.transfer(checkingId, savingsId, money("50"), DATE));

        assertMoney("100", balanceOf(checkingId));
        assertMoney("0", balanceOf(savingsId));
    }

    @Test
    void transfer_fromFrozenAccount_throwsAccountFrozenException() throws Exception {
        bank.deposit(checkingId, money("100"), DATE);
        bank.freezeAccount(checkingId);

        assertThrows(AccountFrozenException.class, () -> bank.transfer(checkingId, savingsId, money("50"), DATE));
    }

    @Test
    void transfer_withInsufficientFunds_throwsInsufficientFundsExceptionAndKeepsBothBalances() throws Exception {
        bank.deposit(savingsId, money("40"), DATE);

        assertThrows(InsufficientFundsException.class, () -> bank.transfer(savingsId, checkingId, money("50"), DATE));

        assertMoney("40", balanceOf(savingsId));
        assertMoney("0", balanceOf(checkingId));
    }

    // --- history ---

    @Test
    void getTransactionHistory_returnsOperationsInOrder() throws Exception {
        bank.deposit(checkingId, money("100"), DATE);
        bank.withdraw(checkingId, money("30"), DATE.plusDays(1));

        List<Transaction> history = bank.getTransactionHistory(checkingId);

        assertEquals(2, history.size());
        assertEquals(TransactionType.DEPOSIT, history.get(0).type());
        assertEquals(TransactionType.WITHDRAWAL, history.get(1).type());
    }

    @Test
    void getTransactionHistory_unknownAccount_throwsAccountNotFoundException() {
        assertThrows(AccountNotFoundException.class, () -> bank.getTransactionHistory("NOPE"));
    }

    // --- freeze / unfreeze ---

    @Test
    void freezeAccount_blocksDeposits() throws Exception {
        bank.freezeAccount(checkingId);

        assertThrows(AccountFrozenException.class, () -> bank.deposit(checkingId, money("10"), DATE));
    }

    @Test
    void freezeAccount_unknownAccount_throwsAccountNotFoundException() {
        assertThrows(AccountNotFoundException.class, () -> bank.freezeAccount("NOPE"));
    }

    @Test
    void unfreezeAccount_allowsDepositsAgain() throws Exception {
        bank.freezeAccount(checkingId);
        bank.unfreezeAccount(checkingId);

        bank.deposit(checkingId, money("10"), DATE);

        assertFalse(bank.getAccount(checkingId).isFrozen());
        assertMoney("10", balanceOf(checkingId));
    }

    @Test
    void unfreezeAccount_unknownAccount_throwsAccountNotFoundException() {
        assertThrows(AccountNotFoundException.class, () -> bank.unfreezeAccount("NOPE"));
    }

    // --- monthly interest ---

    @Test
    void applyMonthlyInterest_paysDifferentRatesForCheckingAndSavings() throws Exception {
        bank.deposit(checkingId, money("2000"), DATE);
        bank.deposit(savingsId, money("2000"), DATE);

        int paid = bank.applyMonthlyInterest(DATE.plusMonths(1));

        assertEquals(2, paid);
        assertMoney("2002", balanceOf(checkingId));  // 0.1% per month
        assertMoney("2008", balanceOf(savingsId));   // 0.4% per month
    }

    @Test
    void applyMonthlyInterest_recordsInterestWithGivenDate() throws Exception {
        bank.deposit(savingsId, money("1000"), DATE);
        LocalDate endOfMonth = LocalDate.of(2026, 12, 31);

        bank.applyMonthlyInterest(endOfMonth);

        List<Transaction> history = bank.getTransactionHistory(savingsId);
        Transaction interest = history.get(history.size() - 1);
        assertEquals(TransactionType.INTEREST, interest.type());
        assertEquals(endOfMonth, interest.date());
    }

    @Test
    void applyMonthlyInterest_skipsFrozenAccounts() throws Exception {
        bank.deposit(savingsId, money("1000"), DATE);
        bank.freezeAccount(savingsId);

        int paid = bank.applyMonthlyInterest(DATE);

        assertEquals(0, paid);
        assertMoney("1000", balanceOf(savingsId));
    }

    @Test
    void applyMonthlyInterest_checkingBelowMinimum_earnsNothing() throws Exception {
        bank.deposit(checkingId, money("500"), DATE);

        int paid = bank.applyMonthlyInterest(DATE);

        assertEquals(0, paid);
        assertMoney("500", balanceOf(checkingId));
    }

    // --- exception hierarchy ---

    @Test
    void everyBankError_canBeCaughtAsBankException() {
        assertThrows(BankException.class, () -> bank.getAccount("NOPE"));
        assertThrows(BankException.class, () -> bank.deposit(checkingId, BigDecimal.ZERO, DATE));
        assertThrows(BankException.class, () -> bank.transfer(checkingId, checkingId, money("1"), DATE));
    }
}
