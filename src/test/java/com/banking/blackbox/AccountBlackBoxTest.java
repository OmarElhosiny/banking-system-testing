
package com.banking.blackbox;

import com.banking.model.Account;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AccountBlackBoxTest {

    @Test
    public void EP01_validDeposit() {
        Account account = new Account(100, "Verified");
        boolean result = account.deposit(50);
        assertAll(
                () -> assertEquals(true, result),
                () -> assertEquals(150, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void EP02_negativeDeposit() {
        Account account = new Account(100, "Verified");
        boolean result = account.deposit(-10);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void EP03_closedDeposit() {
        Account account = new Account(100, "Closed");
        boolean result = account.deposit(50);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void EP05_validWithdrawal() {
        Account account = new Account(100, "Verified");
        boolean result = account.withdraw(50);
        assertAll(
                () -> assertEquals(true, result),
                () -> assertEquals(50, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void EP06_overdraftWithdrawal() {
        Account account = new Account(100, "Verified");
        boolean result = account.withdraw(150);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void EP07_suspendedWithdrawal() {
        Account account = new Account(100, "Suspended");
        boolean result = account.withdraw(50);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void EP08_closedWithdrawal() {
        Account account = new Account(100, "Closed");
        boolean result = account.withdraw(50);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void BVA01_depositBelowZero() {
        Account account = new Account(100, "Verified");
        boolean result = account.deposit(-0.01);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void BVA02_zeroDeposit() {
        Account account = new Account(100, "Verified");
        boolean result = account.deposit(0);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void BVA03_minimumPositiveDeposit() {
        Account account = new Account(100, "Verified");
        boolean result = account.deposit(0.01);
        assertAll(
                () -> assertEquals(true, result),
                () -> assertEquals(100.01, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void BVA06_minimumPositiveWithdrawal() {
        Account account = new Account(100, "Verified");
        boolean result = account.withdraw(0.01);
        assertAll(
                () -> assertEquals(true, result),
                () -> assertEquals(99.99, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void BVA07_withdrawalBelowBalance() {
        Account account = new Account(100, "Verified");
        boolean result = account.withdraw(99.99);
        assertAll(
                () -> assertEquals(true, result),
                () -> assertEquals(0.01, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void BVA08_withdrawalEqualToBalance() {
        Account account = new Account(100, "Verified");
        boolean result = account.withdraw(100);
        assertAll(
                () -> assertEquals(true, result),
                () -> assertEquals(0, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void BVA09_withdrawalAboveBalance() {
        Account account = new Account(100, "Verified");
        boolean result = account.withdraw(100.01);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }
}
