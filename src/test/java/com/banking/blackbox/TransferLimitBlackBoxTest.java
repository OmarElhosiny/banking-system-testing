package com.banking.blackbox;

import com.banking.controller.ClientController;
import com.banking.model.Client;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TransferLimitBlackBoxTest {

    private ClientController controller;
    private Client sender;
    private Client recipient;

    @BeforeEach
    public void setUp() {
        controller = new ClientController();
        sender = new Client("ACC-1001", "John Doe", 2500.00, "Verified", 720);
        recipient = new Client("ACC-1002", "Jane Smith", 500.00, "Verified", 700);
    }

    @Test
    public void TL01_validTransferWithinLimitUpdatesBothBalances() {
        boolean result = controller.transfer(sender, recipient, 400.00);
        assertAll(
                () -> assertTrue(result),
                () -> assertEquals(2100.00, sender.getBalance(), 0.0001),
                () -> assertEquals(900.00, recipient.getBalance(), 0.0001),
                () -> assertEquals("Transfer successful", controller.getLastResponseMessage())
        );
    }

    @Test
    public void TL02_exactSingleTransferLimit1000Succeeds() {
        boolean result = controller.transfer(sender, recipient, 1000.00);
        assertAll(
                () -> assertTrue(result),
                () -> assertEquals(1500.00, sender.getBalance(), 0.0001),
                () -> assertEquals(1500.00, recipient.getBalance(), 0.0001)
        );
    }

    @Test
    public void TL03_transferAbove1000LimitRejectedWithExactError() {
        boolean result = controller.transfer(sender, recipient, 1000.01);
        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(2500.00, sender.getBalance(), 0.0001),
                () -> assertEquals(
                        "Transfer failed: Check status, balance, or transfer limit ($1,000.00)",
                        controller.getLastResponseMessage())
        );
    }

    @Test
    public void TL04_cumulativeDailyTransfersExceeding1000Rejected() {
        assertTrue(controller.transfer(sender, recipient, 600.00));
        boolean secondResult = controller.transfer(sender, recipient, 400.01);
        assertAll(
                () -> assertFalse(secondResult),
                () -> assertEquals(1900.00, sender.getBalance(), 0.0001),
                () -> assertEquals(
                        "Transfer failed: Check status, balance, or transfer limit ($1,000.00)",
                        controller.getLastResponseMessage())
        );
    }

    @Test
    public void TL05_zeroAndNegativeTransfersRejected() {
        assertFalse(controller.transfer(sender, recipient, 0.0));
        assertEquals(
                "Transfer failed: Check status, balance, or transfer limit ($1,000.00)",
                controller.getLastResponseMessage());
        assertFalse(controller.transfer(sender, recipient, -50.0));
    }

    @Test
    public void TL06_transferExceedingAvailableBalanceRejected() {
        Client lowBalanceSender = new Client("ACC-1003", "Ali", 300.00, "Verified", 750);
        boolean result = controller.transfer(lowBalanceSender, recipient, 350.00);
        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(300.00, lowBalanceSender.getBalance(), 0.0001),
                () -> assertEquals(
                        "Transfer failed: Check status, balance, or transfer limit ($1,000.00)",
                        controller.getLastResponseMessage())
        );
    }

    @Test
    public void TL07_suspendedSenderCannotTransfer() {
        sender.setStatus("Suspended");
        boolean result = controller.transfer(sender, recipient, 100.00);
        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(2500.00, sender.getBalance(), 0.0001),
                () -> assertEquals(
                        "Transfer failed: Check status, balance, or transfer limit ($1,000.00)",
                        controller.getLastResponseMessage())
        );
    }

    @Test
    public void TL08_highValueTransferWithCreditScoreBelow600Denied() {
        sender.setCreditScore(550);
        boolean result = controller.transfer(sender, recipient, 750.00);
        assertAll(
                () -> assertFalse(result),
                () -> assertEquals(2500.00, sender.getBalance(), 0.0001),
                () -> assertEquals(
                        "Transaction denied: Credit score below 600 threshold for high-value requests.",
                        controller.getLastResponseMessage())
        );
    }
}