package bank.account;

import bank.exception.AccountFrozenException;

/** Frozen state: every money operation is rejected. */
public class FrozenState implements AccountState {

    @Override
    public void ensureTransactionsAllowed(String accountId) throws AccountFrozenException {
        throw new AccountFrozenException("Account " + accountId + " is frozen");
    }

    @Override
    public boolean isFrozen() {
        return true;
    }
}
