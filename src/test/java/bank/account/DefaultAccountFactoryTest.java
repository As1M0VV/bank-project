package bank.account;

import bank.model.Customer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class DefaultAccountFactoryTest {

    private final AccountFactory factory = new DefaultAccountFactory();
    private final Customer owner = new Customer("C1", "Ayse");

    @Test
    void create_checking_returnsCheckingAccountWithStandardOverdraft() {
        Account account = factory.create(AccountType.CHECKING, "A1", owner);

        CheckingAccount checking = assertInstanceOf(CheckingAccount.class, account);
        assertEquals(DefaultAccountFactory.CHECKING_OVERDRAFT_LIMIT, checking.getOverdraftLimit());
    }

    @Test
    void create_savings_returnsSavingsAccountWithStandardWithdrawalLimit() {
        Account account = factory.create(AccountType.SAVINGS, "A2", owner);

        SavingsAccount savings = assertInstanceOf(SavingsAccount.class, account);
        assertEquals(DefaultAccountFactory.SAVINGS_MAX_DEBITS_PER_MONTH, savings.getMaxDebitsPerMonth());
    }

    @Test
    void create_setsGivenIdAndOwner() {
        Account account = factory.create(AccountType.SAVINGS, "A3", owner);

        assertEquals("A3", account.getId());
        assertEquals(owner, account.getOwner());
    }
}
