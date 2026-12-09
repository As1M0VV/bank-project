package bank.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One immutable entry in an account's history. */
public record Transaction(TransactionType type, BigDecimal amount, LocalDate date, BigDecimal balanceAfter) {

    /** True when this entry took money out of the account. */
    public boolean isDebit() {
        return type == TransactionType.WITHDRAWAL || type == TransactionType.TRANSFER_OUT;
    }
}
