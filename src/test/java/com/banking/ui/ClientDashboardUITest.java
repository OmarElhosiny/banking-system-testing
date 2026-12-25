package com.banking.ui;

import com.banking.controller.ClientController;
import com.banking.model.Client;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class ClientDashboardUITest {

    private Client client;
    private Client recipient;
    private ClientDashboard dashboard;

    @BeforeEach
    public void setUp() {
        client = new Client("ACC-1001", "John Doe", 1000.00, "Verified", 720);
        recipient = new Client("ACC-1002", "Jane Smith", 500.00, "Verified", 700);
        dashboard = new ClientDashboard(client, new ClientController());
    }

    @Test
    public void UI01_verifiedStateRendersGreenStatusAndEnablesAllButtons() {
        assertAll(
                () -> assertEquals("Verified", dashboard.getStatusLabel()),
                () -> assertEquals("Green", dashboard.getStatusColor()),
                () -> assertTrue(dashboard.isDepositButtonEnabled()),
                () -> assertTrue(dashboard.isWithdrawButtonEnabled()),
                () -> assertTrue(dashboard.isTransferButtonEnabled()),
                () -> assertTrue(dashboard.isRequestLoanButtonEnabled()),
                () -> assertTrue(dashboard.isViewStatementButtonEnabled())
        );
    }

    @Test
    public void UI02_suspendedStateRendersOrangeAndDisablesWithdrawAndTransfer() {
        client.setStatus("Suspended");
        assertAll(
                () -> assertEquals("Suspended", dashboard.getStatusLabel()),
                () -> assertEquals("Orange", dashboard.getStatusColor()),
                () -> assertTrue(dashboard.isDepositButtonEnabled()),
                () -> assertFalse(dashboard.isWithdrawButtonEnabled()),
                () -> assertFalse(dashboard.isTransferButtonEnabled()),
                () -> assertFalse(dashboard.isRequestLoanButtonEnabled()),
                () -> assertTrue(dashboard.isViewStatementButtonEnabled())
        );
    }

    @Test
    public void UI03_closedStateRendersRedAndDisablesAllTransactionButtons() {
        client.setStatus("Closed");
        assertAll(
                () -> assertEquals("Closed", dashboard.getStatusLabel()),
                () -> assertEquals("Red", dashboard.getStatusColor()),
                () -> assertFalse(dashboard.isDepositButtonEnabled()),
                () -> assertFalse(dashboard.isWithdrawButtonEnabled()),
                () -> assertFalse(dashboard.isTransferButtonEnabled()),
                () -> assertFalse(dashboard.isRequestLoanButtonEnabled()),
                () -> assertFalse(dashboard.isViewStatementButtonEnabled())
        );
    }

    @Test
    public void UI04_programmaticInvocationFailsWhenButtonsDisabledInSuspendedOrClosed() {
        client.setStatus("Suspended");
        assertFalse(dashboard.submitWithdraw("50"));
        assertFalse(dashboard.submitTransfer("50", "ACC-1002", recipient));
        assertFalse(dashboard.submitLoanRequest("600"));
        assertEquals("$1000.00", dashboard.getBalanceLabel());

        client.setStatus("Closed");
        assertFalse(dashboard.submitDeposit("50"));
        assertEquals("$1000.00", dashboard.getBalanceLabel());
    }

    @Test
    public void UI05_inputValidationRejectsEmptyZeroNegativeAndNonNumeric() {
        assertFalse(dashboard.submitDeposit(""));
        assertTrue(dashboard.getNotificationMessage().contains("empty"));

        assertFalse(dashboard.submitDeposit("abc"));
        assertTrue(dashboard.getNotificationMessage().contains("valid number"));

        assertFalse(dashboard.submitDeposit("0"));
        assertTrue(dashboard.getNotificationMessage().contains("greater than zero"));

        assertFalse(dashboard.submitWithdraw("-25"));
        assertTrue(dashboard.getNotificationMessage().contains("greater than zero"));

        assertEquals("$1000.00", dashboard.getBalanceLabel());
    }

    @Test
    public void UI06_validTransactionsUpdateBalanceDisplayNotificationAndStatement() {
        assertTrue(dashboard.submitDeposit("250.50"));
        assertEquals("$1250.50", dashboard.getBalanceLabel());
        assertEquals("Deposit successful", dashboard.getNotificationMessage());

        assertTrue(dashboard.submitTransfer("250.50", "ACC-1002", recipient));
        assertEquals("$1000.00", dashboard.getBalanceLabel());
        assertEquals("Transfer successful", dashboard.getNotificationMessage());
        assertEquals(2, dashboard.getStatementEntries().size());
    }

    @Test
    public void UI07_dashboardHtmlContainsRequiredUIElementsAndStatusStyles() throws IOException {
        Path htmlPath = Path.of("src/main/resources/static/dashboard.html");
        assertTrue(Files.exists(htmlPath), "dashboard.html must exist");
        String html = Files.readString(htmlPath);

        assertAll(
                () -> assertTrue(html.contains("id=\"clientName\"")),
                () -> assertTrue(html.contains("id=\"accountNumber\"")),
                () -> assertTrue(html.contains("id=\"balance\"")),
                () -> assertTrue(html.contains("id=\"statusLabel\"")),
                () -> assertTrue(html.contains("id=\"amountInput\"")),
                () -> assertTrue(html.contains("id=\"targetAccountInput\"")),
                () -> assertTrue(html.contains("id=\"depositBtn\"")),
                () -> assertTrue(html.contains("id=\"withdrawBtn\"")),
                () -> assertTrue(html.contains("id=\"transferBtn\"")),
                () -> assertTrue(html.contains("id=\"loanBtn\"")),
                () -> assertTrue(html.contains("id=\"statementBtn\"")),
                () -> assertTrue(html.contains("id=\"notificationBox\"")),
                () -> assertTrue(html.contains("status-verified")),
                () -> assertTrue(html.contains("status-suspended")),
                () -> assertTrue(html.contains("status-closed"))
        );
    }

    @Test
    public void UI08_loanRequestUsesCreditScoreCheck() {
        assertTrue(dashboard.submitLoanRequest("600.00"));
        assertEquals("Credit check approved.", dashboard.getNotificationMessage());

        client.setCreditScore(550);
        assertFalse(dashboard.submitLoanRequest("600.00"));
        assertEquals(
                "Transaction denied: Credit score below 600 threshold for high-value requests.",
                dashboard.getNotificationMessage());
        assertEquals(1, dashboard.getStatementEntries().size());
    }
}