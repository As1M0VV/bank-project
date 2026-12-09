package bank.account;

import bank.exception.AccountFrozenException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountStateTest {

    @Test
    void activeState_allowsTransactions() {
        assertDoesNotThrow(() -> new ActiveState().ensureTransactionsAllowed("A1"));
    }

    @Test
    void activeState_isNotFrozen() {
        assertFalse(new ActiveState().isFrozen());
    }

    @Test
    void frozenState_rejectsTransactions_withAccountFrozenException() {
        AccountFrozenException e = assertThrows(AccountFrozenException.class,
                () -> new FrozenState().ensureTransactionsAllowed("A1"));
        assertTrue(e.getMessage().contains("A1"));
    }

    @Test
    void frozenState_isFrozen() {
        assertTrue(new FrozenState().isFrozen());
    }
}
