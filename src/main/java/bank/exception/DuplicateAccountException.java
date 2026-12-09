package bank.exception;

/** Thrown when an account with the same id is registered twice. */
public class DuplicateAccountException extends BankException {

    public DuplicateAccountException(String message) {
        super(message);
    }
}
