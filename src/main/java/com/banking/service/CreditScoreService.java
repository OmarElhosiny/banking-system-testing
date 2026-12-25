package com.banking.service;

public class CreditScoreService {

    public static final int MIN_SCORE = 300;
    public static final int MAX_SCORE = 850;
    public static final int HIGH_VALUE_SCORE_THRESHOLD = 600;
    public static final double HIGH_VALUE_AMOUNT_THRESHOLD = 500.00;

    public static final String INVALID_SCORE_MSG =
            "Invalid credit score. Score must be between 300 and 850.";
    public static final String LOW_SCORE_DENIAL_MSG =
            "Transaction denied: Credit score below 600 threshold for high-value requests.";

    private String lastMessage = "";

    public boolean checkCreditScore(int creditScore, double amount, String accountStatus) {
        // 1. Account State Check: Closed or Suspended rejected immediately regardless of credit score
        if ("Closed".equals(accountStatus) || "Suspended".equals(accountStatus)) {
            lastMessage = "Transaction denied: Account is " + accountStatus + ".";
            return false;
        }

        // 2. Credit Score Range Validation (inclusive: 300 <= creditScore <= 850)
        if (creditScore < MIN_SCORE || creditScore > MAX_SCORE) {
            throw new IllegalArgumentException(INVALID_SCORE_MSG);
        }

        // Account must be Verified and transaction amount must be positive
        if (!"Verified".equals(accountStatus) || amount <= 0) {
            lastMessage = "Transaction denied: Account must be Verified and amount must be positive.";
            return false;
        }

        // 3. Threshold & Score Evaluation
        if (amount <= HIGH_VALUE_AMOUNT_THRESHOLD) {
            lastMessage = "Credit check approved.";
            return true;
        }

        if (creditScore >= HIGH_VALUE_SCORE_THRESHOLD) {
            lastMessage = "Credit check approved.";
            return true;
        }

        lastMessage = LOW_SCORE_DENIAL_MSG;
        return false;
    }

    public String getLastMessage() {
        return lastMessage;
    }
}