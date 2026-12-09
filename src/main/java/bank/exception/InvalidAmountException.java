package bank.exception;

/** Thrown when an amount is zero, negative or otherwise unusable. */
public class InvalidAmountException extends BankException {

    public InvalidAmountException(String message) {
        super(message);
    }
}
