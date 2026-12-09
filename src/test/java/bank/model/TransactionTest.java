package bank.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 1);

    private Transaction of(TransactionType type) {
        return new Transaction(type, new BigDecimal("10"), DATE, new BigDecimal("10"));
    }

    @Test
    void isDebit_returnsTrue_forWithdrawal() {
        assertTrue(of(TransactionType.WITHDRAWAL).isDebit());
    }

    @Test
    void isDebit_returnsTrue_forTransferOut() {
        assertTrue(of(TransactionType.TRANSFER_OUT).isDebit());
    }

    @Test
    void isDebit_returnsFalse_forDeposit() {
        assertFalse(of(TransactionType.DEPOSIT).isDebit());
    }

    @Test
    void isDebit_returnsFalse_forTransferInAndInterest() {
        assertFalse(of(TransactionType.TRANSFER_IN).isDebit());
        assertFalse(of(TransactionType.INTEREST).isDebit());
    }
}
