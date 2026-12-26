package com.banking.integration;
import com.banking.controller.AdminController;
import com.banking.controller.ClientController;
import com.banking.model.Client;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
public class BankingIntegrationTest {

    private final AdminController admin = new AdminController();
    private final ClientController bank = new ClientController();

    // Account Activation and Restrictions

    @Test
    void IT01_VerifyThenDeposit() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Unverified", 700);

        assertFalse(bank.deposit(client, 200));
        assertEquals(1000, client.getBalance(), 0.001);

        assertTrue(admin.verify(client, true));

        assertTrue(bank.deposit(client, 200));
        assertEquals(1200, client.getBalance(), 0.001);
    }


    @Test
    void IT02_SuspendThenWithdraw() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Verified", 700);

        assertTrue(admin.suspend(client, true));

        assertFalse(bank.withdraw(client, 200));
        assertEquals(1000, client.getBalance(), 0.001);
    }


    @Test
    void IT03_SuspendThenTransfer() {

        Client sender = new Client("ACC-1001", "Mark", 1000, "Verified", 700);
        Client recipient = new Client("ACC-1002", "Omar", 500, "Verified", 700);

        assertTrue(admin.suspend(sender, true));

        assertFalse(bank.transfer(sender, recipient, 200));

        assertEquals(1000, sender.getBalance(), 0.001);
        assertEquals(500, recipient.getBalance(), 0.001);
        assertEquals(0, sender.getDailyTransferredAmount(), 0.001);
    }


    //  Account Recovery and Closure

    @Test
    void IT04_AppealThenWithdraw() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Suspended", 700);

        assertFalse(admin.appeal(client, true, false));

        assertFalse(bank.withdraw(client, 200));
        assertEquals(1000, client.getBalance(), 0.001);

        assertTrue(admin.appeal(client, true, true));

        assertTrue(bank.withdraw(client, 200));
        assertEquals(800, client.getBalance(), 0.001);
    }


    @Test
    void IT05_CloseThenBlockTransactions() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Verified", 700);
        Client recipient = new Client("ACC-1002", "Omar", 500, "Verified", 700);

        assertTrue(admin.close(client, true));

        assertFalse(bank.deposit(client, 200));
        assertFalse(bank.withdraw(client, 100));
        assertFalse(bank.transfer(client, recipient, 300));

        assertEquals(1000, client.getBalance(), 0.001);
        assertEquals(500, recipient.getBalance(), 0.001);
    }


    @Test
    void IT06_RejectThenBlockDeposit() {

        Client client = new Client("ACC-1001", "Mark", 1000, "Unverified", 700);

        assertTrue(admin.reject(client, true, false));

        assertEquals("Closed", client.getStatus());

        assertFalse(bank.deposit(client, 200));
        assertEquals(1000, client.getBalance(), 0.001);
    }


    // Section 3: Credit Score and Transfer Limit

    @Test
    void IT07_LowCreditBlocksHighTransfer() {

        Client sender = new Client("ACC-1001", "Mark", 2000, "Verified", 550);
        Client recipient = new Client("ACC-1002", "Omar", 500, "Verified", 700);

        assertFalse(bank.transfer(sender, recipient, 700));

        assertEquals(2000, sender.getBalance(), 0.001);
        assertEquals(500, recipient.getBalance(), 0.001);
        assertEquals(0, sender.getDailyTransferredAmount(), 0.001);
    }


    @Test
    void IT08_DailyLimitAfterSuccessfulTransfer() {

        Client sender = new Client("ACC-1001", "Mark", 2000, "Verified", 700);
        Client recipient = new Client("ACC-1002", "Omar", 500, "Verified", 700);

        assertTrue(bank.transfer(sender, recipient, 700));

        assertEquals(1300, sender.getBalance(), 0.001);
        assertEquals(1200, recipient.getBalance(), 0.001);
        assertEquals(700, sender.getDailyTransferredAmount(), 0.001);

        assertFalse(bank.transfer(sender, recipient, 400));

        assertEquals(1300, sender.getBalance(), 0.001);
        assertEquals(1200, recipient.getBalance(), 0.001);
        assertEquals(700, sender.getDailyTransferredAmount(), 0.001);
    }
}