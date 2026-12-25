package com.banking.service;

import com.banking.model.Client;

public class TransactionProcessor {

    public boolean processDeposit(Client client, double amount) {
        if (client == null || amount <= 0) {
            return false;
        }
        if ("Unverified".equals(client.getStatus()) || "Closed".equals(client.getStatus())) {
            return false;
        }
        return client.getAccount().deposit(amount);
    }

    public boolean processWithdrawal(Client client, double amount) {
        if (client == null || amount <= 0) {
            return false;
        }
        if (!"Verified".equals(client.getStatus())) {
            return false;
        }
        return client.getAccount().withdraw(amount);
    }

    public boolean processTransfer(Client sender, Client recipient, double amount) {
        if (sender == null || recipient == null || sender == recipient || amount <= 0) {
            return false;
        }
        if (!"Verified".equals(sender.getStatus())) {
            return false;
        }
        if ("Closed".equals(recipient.getStatus()) || "Unverified".equals(recipient.getStatus())) {
            return false;
        }

        boolean withdrawn = sender.getAccount().withdraw(amount);
        if (!withdrawn) {
            return false;
        }

        boolean deposited = recipient.getAccount().deposit(amount);
        if (!deposited) {
            sender.getAccount().deposit(amount); // Roll back sender debit
            return false;
        }

        return true;
    }
}