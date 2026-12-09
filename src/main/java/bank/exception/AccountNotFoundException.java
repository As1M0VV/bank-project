package bank.exception;

/** Thrown when the bank has no account with the requested id. */
public class AccountNotFoundException extends BankException {

    public AccountNotFoundException(String message) {
        super(message);
    }
}
