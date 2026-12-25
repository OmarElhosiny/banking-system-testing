package com.banking.ui;

import com.banking.controller.ClientController;
import com.banking.model.Client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ClientDashboard {

    private final Client client;
    private final ClientController controller;
    private final List<String> statementEntries = new ArrayList<>();
    private String notificationMessage = "";

    public ClientDashboard(Client client, ClientController controller) {
        this.client = client;
        this.controller = controller;
    }

    public String getClientNameLabel() {
        return client.getName();
    }

    public String getAccountNumberLabel() {
        return client.getClientId();
    }

    public String getBalanceLabel() {
        return String.format("$%.2f", client.getBalance());
    }

    public String getStatusLabel() {
        return client.getStatus();
    }

    public String getStatusColor() {
        String status = client.getStatus();
        if ("Verified".equals(status)) {
            return "Green";
        }
        if ("Suspended".equals(status)) {
            return "Orange";
        }
        if ("Closed".equals(status)) {
            return "Red";
        }
        return "Gray";
    }

    public boolean isDepositButtonEnabled() {
        String status = client.getStatus();
        return "Verified".equals(status) || "Suspended".equals(status);
    }

    public boolean isWithdrawButtonEnabled() {
        return "Verified".equals(client.getStatus());
    }

    public boolean isTransferButtonEnabled() {
        return "Verified".equals(client.getStatus());
    }

    public boolean isRequestLoanButtonEnabled() {
        return "Verified".equals(client.getStatus());
    }

    public boolean isViewStatementButtonEnabled() {
        return !"Closed".equals(client.getStatus());
    }

    public boolean submitDeposit(String rawAmount) {
        if (!isDepositButtonEnabled()) {
            notificationMessage = "Action blocked: Deposit is disabled when account is " + client.getStatus() + ".";
            return false;
        }
        Double parsed = parseAndValidateAmount(rawAmount);
        if (parsed == null) {
            return false;
        }
        boolean success = controller.deposit(client, parsed);
        notificationMessage = controller.getLastResponseMessage();
        if (success) {
            statementEntries.add(String.format("DEPOSIT +$%.2f | Balance: $%.2f", parsed, client.getBalance()));
        }
        return success;
    }

    public boolean submitWithdraw(String rawAmount) {
        if (!isWithdrawButtonEnabled()) {
            notificationMessage = "Action blocked: Withdraw is disabled when account is " + client.getStatus() + ".";
            return false;
        }
        Double parsed = parseAndValidateAmount(rawAmount);
        if (parsed == null) {
            return false;
        }
        boolean success = controller.withdraw(client, parsed);
        notificationMessage = controller.getLastResponseMessage();
        if (success) {
            statementEntries.add(String.format("WITHDRAW -$%.2f | Balance: $%.2f", parsed, client.getBalance()));
        }
        return success;
    }

    public boolean submitTransfer(String rawAmount, String targetAccountId, Client recipient) {
        if (!isTransferButtonEnabled()) {
            notificationMessage = "Action blocked: Transfer is disabled when account is " + client.getStatus() + ".";
            return false;
        }
        Double parsed = parseAndValidateAmount(rawAmount);
        if (parsed == null) {
            return false;
        }
        if (targetAccountId == null || !targetAccountId.trim().matches("^ACC-[0-9]{4}$")) {
            notificationMessage = "Invalid target account format. Expected format: ACC-XXXX.";
            return false;
        }
        boolean success = controller.transfer(client, recipient, parsed);
        notificationMessage = controller.getLastResponseMessage();
        if (success) {
            statementEntries.add(String.format(
                    "TRANSFER -$%.2f to %s | Balance: $%.2f", parsed, targetAccountId.trim(), client.getBalance()));
        }
        return success;
    }

    public boolean submitLoanRequest(String rawAmount) {
        if (!isRequestLoanButtonEnabled()) {
            notificationMessage = "Action blocked: Request Loan is disabled when account is " + client.getStatus() + ".";
            return false;
        }
        Double parsed = parseAndValidateAmount(rawAmount);
        if (parsed == null) {
            return false;
        }
        boolean approved = controller.requestLoan(client, parsed);
        notificationMessage = controller.getLastResponseMessage();
        if (approved) {
            statementEntries.add(String.format("LOAN REQUEST $%.2f | Status: Approved", parsed));
        }
        return approved;
    }

    private Double parseAndValidateAmount(String rawAmount) {
        if (rawAmount == null || rawAmount.trim().isEmpty()) {
            notificationMessage = "Validation error: Amount cannot be empty.";
            return null;
        }
        double value;
        try {
            value = Double.parseDouble(rawAmount.trim());
        } catch (NumberFormatException ex) {
            notificationMessage = "Validation error: Amount must be a valid number.";
            return null;
        }
        if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0) {
            notificationMessage = "Validation error: Amount must be greater than zero.";
            return null;
        }
        return value;
    }

    public String getNotificationMessage() {
        return notificationMessage;
    }

    public List<String> getStatementEntries() {
        return Collections.unmodifiableList(statementEntries);
    }
}