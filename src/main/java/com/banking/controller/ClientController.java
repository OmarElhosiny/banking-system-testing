package com.banking.controller;

import com.banking.model.Client;
import com.banking.service.CreditScoreService;
import com.banking.service.TransactionProcessor;

public class ClientController {

    public static final double DAILY_TRANSFER_LIMIT = 1000.00;
    public static final double HIGH_VALUE_THRESHOLD = 500.00;
    public static final String TRANSFER_FAILED_MSG =
            "Transfer failed: Check status, balance, or transfer limit ($1,000.00)";

    private final TransactionProcessor transactionProcessor;
    private final CreditScoreService creditScoreService;
    private String lastResponseMessage = "";

    public ClientController() {
        this(new TransactionProcessor(), new CreditScoreService());
    }

    public ClientController(TransactionProcessor transactionProcessor, CreditScoreService creditScoreService) {
        this.transactionProcessor = transactionProcessor;
        this.creditScoreService = creditScoreService;
    }

    public boolean deposit(Client client, double amount) {
        if (transactionProcessor.processDeposit(client, amount)) {
            lastResponseMessage = "Deposit successful";
            return true;
        }
        lastResponseMessage = "Deposit failed: Invalid amount or account status.";
        return false;
    }

    public boolean withdraw(Client client, double amount) {
        if (client == null || amount <= 0 || !"Verified".equals(client.getStatus()) || amount > client.getBalance()) {
            lastResponseMessage = "Withdrawal failed: Check status or available balance.";
            return false;
        }

        if (amount > HIGH_VALUE_THRESHOLD) {
            boolean approved = creditScoreService.checkCreditScore(
                    client.getCreditScore(), amount, client.getStatus());
            if (!approved) {
                lastResponseMessage = creditScoreService.getLastMessage();
                return false;
            }
        }

        if (transactionProcessor.processWithdrawal(client, amount)) {
            lastResponseMessage = "Withdrawal successful";
            return true;
        }
        lastResponseMessage = "Withdrawal failed: Check status or available balance.";
        return false;
    }

    public boolean transfer(Client sender, Client recipient, double amount) {
        if (sender == null || recipient == null || sender == recipient) {
            lastResponseMessage = TRANSFER_FAILED_MSG;
            return false;
        }

        // Enforce account status, positive amount, sufficient balance, per-transaction limit ($1,000), and daily limit ($1,000)
        if (!"Verified".equals(sender.getStatus())
                || "Closed".equals(recipient.getStatus())
                || "Unverified".equals(recipient.getStatus())
                || amount <= 0
                || amount > sender.getBalance()
                || amount > DAILY_TRANSFER_LIMIT
                || (sender.getDailyTransferredAmount() + amount) > DAILY_TRANSFER_LIMIT) {
            lastResponseMessage = TRANSFER_FAILED_MSG;
            return false;
        }

        // Evaluate Credit Score Check (propagates IllegalArgumentException if score < 300 or > 850)
        boolean creditApproved = creditScoreService.checkCreditScore(
                sender.getCreditScore(), amount, sender.getStatus());
        if (!creditApproved) {
            lastResponseMessage = creditScoreService.getLastMessage();
            return false;
        }

        if (transactionProcessor.processTransfer(sender, recipient, amount)) {
            sender.addDailyTransferredAmount(amount);
            lastResponseMessage = "Transfer successful";
            return true;
        }

        lastResponseMessage = TRANSFER_FAILED_MSG;
        return false;
    }

    public boolean requestLoan(Client client, double loanAmount) {
        if (client == null || loanAmount <= 0) {
            lastResponseMessage = "Loan denied: Invalid client or loan amount.";
            return false;
        }
        boolean approved = creditScoreService.checkCreditScore(
                client.getCreditScore(), loanAmount, client.getStatus());
        lastResponseMessage = creditScoreService.getLastMessage();
        return approved;
    }

    public String getLastResponseMessage() {
        return lastResponseMessage;
    }
}