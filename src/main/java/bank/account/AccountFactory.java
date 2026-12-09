package bank.account;

import bank.model.Customer;

/** Factory pattern: Bank asks for an account by type and never calls constructors itself. */
public interface AccountFactory {

    Account create(AccountType type, String id, Customer owner);
}
