package bank.exception;

/** Thrown when a transfer itself makes no sense, e.g. from an account to itself. */
public class InvalidTransferException extends BankException {

    public InvalidTransferException(String message) {
        super(message);
    }
}
