package bank.exception;

/**
 * Base class of every business-rule failure in the bank domain.
 * Checked on purpose: callers are forced to decide what to do when an
 * operation (withdraw, transfer, ...) cannot be completed.
 * Abstract because code should always throw a specific subclass;
 * callers that do not care which rule failed can still catch BankException.
 */
public abstract class BankException extends Exception {

    protected BankException(String message) {
        super(message);
    }
}
