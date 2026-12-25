package com.banking.model;

public class Client {

    private final String clientId;
    private final String name;
    private final Account account;
    private String status;
    private int creditScore;
    private double dailyTransferredAmount;

    public Client(String clientId, String name, double initialBalance, String initialStatus, int creditScore) {
        this(clientId, name, new Account(initialBalance, initialStatus), initialStatus, creditScore);
    }

    public Client(String clientId, String name, Account account, String initialStatus, int creditScore) {
        this.clientId = clientId;
        this.name = name;
        this.account = account;
        this.status = initialStatus;
        this.account.setStatus(initialStatus);
        this.creditScore = creditScore;
        this.dailyTransferredAmount = 0.0;
    }

    public String getClientId() {
        return clientId;
    }

    public String getName() {
        return name;
    }

    public Account getAccount() {
        return account;
    }

    public double getBalance() {
        return account.getBalance();
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        this.account.setStatus(status);
    }

    public int getCreditScore() {
        return creditScore;
    }

    public void setCreditScore(int creditScore) {
        this.creditScore = creditScore;
    }

    public double getDailyTransferredAmount() {
        return dailyTransferredAmount;
    }

    public void addDailyTransferredAmount(double amount) {
        this.dailyTransferredAmount += amount;
    }

    public void resetDailyTransferredAmount() {
        this.dailyTransferredAmount = 0.0;
    }
}