
package com.banking.mutation;

import com.banking.model.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AccountMutationTest {

    private static final int MUTANT = 2;

    private AccountOperations createAccount(double balance, String status) {
        switch (MUTANT) {
            case 1:
                return new M1_AccountDepositBoundary(balance, status);
            case 2:
                return new M2_AccountDepositStatusCheck(balance, status);
            case 3:
                return new M3_AccountDepositCalculation(balance, status);
            case 4:
                return new M4_AccountWithdrawalBoundary(balance, status);
            case 5:
                return new M5_AccountWithdrawalStatusCheck(balance, status);
            case 6:
                return new M6_AccountWithdrawalCalculation(balance, status);
            default:
                throw new IllegalArgumentException("Invalid mutant number");
        }
    }

    @Test
    public void EP01_validDeposit() {
        AccountOperations account = createAccount(100, "Verified");
        boolean result = account.deposit(50);
        assertAll(
                () -> assertEquals(true, result),
                () -> assertEquals(150, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void EP02_negativeDeposit() {
        AccountOperations account = createAccount(100, "Verified");
        boolean result = account.deposit(-10);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void EP03_closedDeposit() {
        AccountOperations account = createAccount(100, "Closed");
        boolean result = account.deposit(50);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void EP05_validWithdrawal() {
        AccountOperations account = createAccount(100, "Verified");
        boolean result = account.withdraw(50);
        assertAll(
                () -> assertEquals(true, result),
                () -> assertEquals(50, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void EP06_overdraftWithdrawal() {
        AccountOperations account = createAccount(100, "Verified");
        boolean result = account.withdraw(150);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void EP07_suspendedWithdrawal() {
        AccountOperations account = createAccount(100, "Suspended");
        boolean result = account.withdraw(50);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void EP08_closedWithdrawal() {
        AccountOperations account = createAccount(100, "Closed");
        boolean result = account.withdraw(50);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void BVA01_depositBelowZero() {
        AccountOperations account = createAccount(100, "Verified");
        boolean result = account.deposit(-0.01);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void BVA02_zeroDeposit() {
        AccountOperations account = createAccount(100, "Verified");
        boolean result = account.deposit(0);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void BVA03_minimumPositiveDeposit() {
        AccountOperations account = createAccount(100, "Verified");
        boolean result = account.deposit(0.01);
        assertAll(
                () -> assertEquals(true, result),
                () -> assertEquals(100.01, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void BVA06_minimumPositiveWithdrawal() {
        AccountOperations account = createAccount(100, "Verified");
        boolean result = account.withdraw(0.01);
        assertAll(
                () -> assertEquals(true, result),
                () -> assertEquals(99.99, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void BVA07_withdrawalBelowBalance() {
        AccountOperations account = createAccount(100, "Verified");
        boolean result = account.withdraw(99.99);
        assertAll(
                () -> assertEquals(true, result),
                () -> assertEquals(0.01, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void BVA08_withdrawalEqualToBalance() {
        AccountOperations account = createAccount(100, "Verified");
        boolean result = account.withdraw(100);
        assertAll(
                () -> assertEquals(true, result),
                () -> assertEquals(0, account.getBalance(), 0.0001)
        );
    }

    @Test
    public void BVA09_withdrawalAboveBalance() {
        AccountOperations account = createAccount(100, "Verified");
        boolean result = account.withdraw(100.01);
        assertAll(
                () -> assertEquals(false, result),
                () -> assertEquals(100, account.getBalance(), 0.0001)
        );
    }
}
