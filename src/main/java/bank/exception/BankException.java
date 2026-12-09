package bank.exception;

/**
 * Base class of every business-rule failure in the bank domain.
 * Checked on purpose: callers are forced to decide what to do when an
 * operation (withdraw, transfer, ...) cannot be completed.
 */
public class BankException extends Exception {

    public BankException(String message) {
        super(message);
    }
}
