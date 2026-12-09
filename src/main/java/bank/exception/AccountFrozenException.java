package bank.exception;

/** Thrown when a money operation is attempted on a frozen account. */
public class AccountFrozenException extends BankException {

    public AccountFrozenException(String message) {
        super(message);
    }
}
