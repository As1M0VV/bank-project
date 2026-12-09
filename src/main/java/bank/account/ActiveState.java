package bank.account;

/** Normal state: every operation is allowed. */
public class ActiveState implements AccountState {

    @Override
    public void ensureTransactionsAllowed(String accountId) {
        // nothing to check
    }

    @Override
    public boolean isFrozen() {
        return false;
    }
}
