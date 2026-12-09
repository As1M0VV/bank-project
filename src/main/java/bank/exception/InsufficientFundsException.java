package bank.exception;

/** Thrown when an account cannot cover a withdrawal or transfer. */
public class InsufficientFundsException extends BankException {

    public InsufficientFundsException(String message) {
        super(message);
    }
}
