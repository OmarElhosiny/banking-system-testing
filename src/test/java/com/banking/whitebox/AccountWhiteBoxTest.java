
package com.banking.whitebox;

import com.banking.model.Account;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AccountWhiteBoxTest {

    @Test
    public void depositClosedAccount() {
        Account account = new Account(100, "Closed");

        assertFalse(account.deposit(50));
        assertEquals(100, account.getBalance(), 0.0001);
    }

    @Test
    public void depositInvalidAmount() {
        Account account = new Account(100, "Verified");

        assertFalse(account.deposit(0));
        assertEquals(100, account.getBalance(), 0.0001);
    }

    @Test
    public void depositValidAmount() {
        Account account = new Account(100, "Verified");

        assertTrue(account.deposit(50));
        assertEquals(150, account.getBalance(), 0.0001);
    }

    @Test
    public void withdrawClosedAccount() {
        Account account = new Account(100, "Closed");

        assertFalse(account.withdraw(50));
        assertEquals(100, account.getBalance(), 0.0001);
    }

    @Test
    public void withdrawSuspendedAccount() {
        Account account = new Account(100, "Suspended");

        assertFalse(account.withdraw(50));
        assertEquals(100, account.getBalance(), 0.0001);
    }

    @Test
    public void withdrawInsufficientBalance() {
        Account account = new Account(100, "Verified");

        assertFalse(account.withdraw(150));
        assertEquals(100, account.getBalance(), 0.0001);
    }

    @Test
    public void withdrawSufficientBalance() {
        Account account = new Account(100, "Verified");

        assertTrue(account.withdraw(50));
        assertEquals(50, account.getBalance(), 0.0001);
    }
}
