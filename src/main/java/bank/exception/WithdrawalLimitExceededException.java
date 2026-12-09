package bank.exception;

/** Thrown when a savings account exceeds its monthly withdrawal limit. */
public class WithdrawalLimitExceededException extends BankException {

    public WithdrawalLimitExceededException(String message) {
        super(message);
    }
}
