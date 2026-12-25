
package com.banking.whitebox;

import com.banking.model.Account;
import com.banking.model.Client;
import com.banking.service.TransactionProcessor;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TransactionProcessorWhiteBoxTest {

    private final TransactionProcessor processor = new TransactionProcessor();

    private Client createClient(String id, double balance, String status) {
        return new Client(id, "Test Client", balance, status, 650);
    }

    @Test
    public void depositNullClient() {
        assertFalse(processor.processDeposit(null, 50));
    }

    @Test
    public void depositInvalidAmount() {
        Client client = createClient("ACC-1001", 100, "Verified");

        assertFalse(processor.processDeposit(client, 0));
        assertEquals(100, client.getBalance(), 0.0001);
    }

    @Test
    public void depositUnverifiedClient() {
        Client client = createClient("ACC-1001", 100, "Unverified");

        assertFalse(processor.processDeposit(client, 50));
        assertEquals(100, client.getBalance(), 0.0001);
    }

    @Test
    public void depositClosedClient() {
        Client client = createClient("ACC-1001", 100, "Closed");

        assertFalse(processor.processDeposit(client, 50));
        assertEquals(100, client.getBalance(), 0.0001);
    }

    @Test
    public void depositVerifiedClient() {
        Client client = createClient("ACC-1001", 100, "Verified");

        assertTrue(processor.processDeposit(client, 50));
        assertEquals(150, client.getBalance(), 0.0001);
    }

    @Test
    public void withdrawalNullClient() {
        assertFalse(processor.processWithdrawal(null, 50));
    }

    @Test
    public void withdrawalInvalidAmount() {
        Client client = createClient("ACC-1001", 100, "Verified");

        assertFalse(processor.processWithdrawal(client, 0));
        assertEquals(100, client.getBalance(), 0.0001);
    }

    @Test
    public void withdrawalSuspendedClient() {
        Client client = createClient("ACC-1001", 100, "Suspended");

        assertFalse(processor.processWithdrawal(client, 50));
        assertEquals(100, client.getBalance(), 0.0001);
    }

    @Test
    public void withdrawalSufficientBalance() {
        Client client = createClient("ACC-1001", 100, "Verified");

        assertTrue(processor.processWithdrawal(client, 50));
        assertEquals(50, client.getBalance(), 0.0001);
    }

    @Test
    public void withdrawalInsufficientBalance() {
        Client client = createClient("ACC-1001", 100, "Verified");

        assertFalse(processor.processWithdrawal(client, 150));
        assertEquals(100, client.getBalance(), 0.0001);
    }

    @Test
    public void transferNullSender() {
        Client recipient = createClient("ACC-1002", 50, "Verified");

        assertFalse(processor.processTransfer(null, recipient, 40));
        assertEquals(50, recipient.getBalance(), 0.0001);
    }

    @Test
    public void transferNullRecipient() {
        Client sender = createClient("ACC-1001", 100, "Verified");

        assertFalse(processor.processTransfer(sender, null, 40));
        assertEquals(100, sender.getBalance(), 0.0001);
    }

    @Test
    public void transferToSameClient() {
        Client sender = createClient("ACC-1001", 100, "Verified");

        assertFalse(processor.processTransfer(sender, sender, 40));
        assertEquals(100, sender.getBalance(), 0.0001);
    }

    @Test
    public void transferInvalidAmount() {
        Client sender = createClient("ACC-1001", 100, "Verified");
        Client recipient = createClient("ACC-1002", 50, "Verified");

        assertFalse(processor.processTransfer(sender, recipient, 0));
        assertEquals(100, sender.getBalance(), 0.0001);
        assertEquals(50, recipient.getBalance(), 0.0001);
    }

    @Test
    public void transferSuspendedSender() {
        Client sender = createClient("ACC-1001", 100, "Suspended");
        Client recipient = createClient("ACC-1002", 50, "Verified");

        assertFalse(processor.processTransfer(sender, recipient, 40));
        assertEquals(100, sender.getBalance(), 0.0001);
        assertEquals(50, recipient.getBalance(), 0.0001);
    }

    @Test
    public void transferClosedRecipient() {
        Client sender = createClient("ACC-1001", 100, "Verified");
        Client recipient = createClient("ACC-1002", 50, "Closed");

        assertFalse(processor.processTransfer(sender, recipient, 40));
        assertEquals(100, sender.getBalance(), 0.0001);
        assertEquals(50, recipient.getBalance(), 0.0001);
    }

    @Test
    public void transferUnverifiedRecipient() {
        Client sender = createClient("ACC-1001", 100, "Verified");
        Client recipient = createClient("ACC-1002", 50, "Unverified");

        assertFalse(processor.processTransfer(sender, recipient, 40));
        assertEquals(100, sender.getBalance(), 0.0001);
        assertEquals(50, recipient.getBalance(), 0.0001);
    }

    @Test
    public void transferInsufficientBalance() {
        Client sender = createClient("ACC-1001", 100, "Verified");
        Client recipient = createClient("ACC-1002", 50, "Verified");

        assertFalse(processor.processTransfer(sender, recipient, 150));
        assertEquals(100, sender.getBalance(), 0.0001);
        assertEquals(50, recipient.getBalance(), 0.0001);
    }

    @Test
    public void transferRollback() {
        Client sender = createClient("ACC-1001", 100, "Verified");

        Account rejectedAccount = new Account(50, "Verified") {
            @Override
            public boolean deposit(double amount) {
                return false;
            }
        };

        Client recipient = new Client(
                "ACC-1002", "Test Client", rejectedAccount, "Verified", 650
        );

        assertFalse(processor.processTransfer(sender, recipient, 40));
        assertEquals(100, sender.getBalance(), 0.0001);
        assertEquals(50, recipient.getBalance(), 0.0001);
    }

    @Test
    public void transferSuccessful() {
        Client sender = createClient("ACC-1001", 100, "Verified");
        Client recipient = createClient("ACC-1002", 50, "Verified");

        assertTrue(processor.processTransfer(sender, recipient, 40));
        assertEquals(60, sender.getBalance(), 0.0001);
        assertEquals(90, recipient.getBalance(), 0.0001);
    }
}
