package bank.account;

import bank.exception.AccountFrozenException;

/** State pattern: decides whether an account may currently move money. */
public interface AccountState {

    void ensureTransactionsAllowed(String accountId) throws AccountFrozenException;

    boolean isFrozen();
}
