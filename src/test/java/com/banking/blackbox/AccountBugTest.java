
package com.banking.blackbox;

import com.banking.model.Account;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AccountBugTest {

    @Test
    public void EP04_unverifiedDeposit() {
        Account account = new Account(100, "Unverified");
        boolean result = account.deposit(50);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void EP09_unverifiedWithdrawal() {
        Account account = new Account(100, "Unverified");
        boolean result = account.withdraw(50);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void EP10_negativeWithdrawal() {
        Account account = new Account(100, "Verified");
        boolean result = account.withdraw(-10);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void BVA04_withdrawalBelowZero() {
        Account account = new Account(100, "Verified");
        boolean result = account.withdraw(-0.01);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void BVA05_zeroWithdrawal() {
        Account account = new Account(100, "Verified");
        boolean result = account.withdraw(0);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }
}
