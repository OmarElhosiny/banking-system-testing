package com.banking.tdd;

import com.banking.service.CreditScoreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CreditScoreCheckTDDTest {

    private CreditScoreService creditScoreService;

    @BeforeEach
    public void setUp() {
        creditScoreService = new CreditScoreService();
    }

    // --- 1. Account State Guard Conditions ---

    @Test
    public void TDD01_closedAccountRejectedImmediatelyEvenWithInvalidScore() {
        boolean approved = creditScoreService.checkCreditScore(200, 100.00, "Closed");
        assertFalse(approved);
    }

    @Test
    public void TDD02_suspendedAccountRejectedImmediatelyWithHighScore() {
        boolean approved = creditScoreService.checkCreditScore(800, 200.00, "Suspended");
        assertFalse(approved);
    }

    @Test
    public void TDD03_unverifiedAccountRejectedWithValidScore() {
        boolean approved = creditScoreService.checkCreditScore(700, 100.00, "Unverified");
        assertFalse(approved);
    }

    // --- 2. Credit Score Range Validation (300 <= score <= 850) ---

    @Test
    public void TDD04_scoreBelowMinimumThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> creditScoreService.checkCreditScore(299, 250.00, "Verified")
        );
        assertEquals("Invalid credit score. Score must be between 300 and 850.", ex.getMessage());
    }

    @Test
    public void TDD05_scoreAboveMaximumThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> creditScoreService.checkCreditScore(851, 250.00, "Verified")
        );
        assertEquals("Invalid credit score. Score must be between 300 and 850.", ex.getMessage());
    }

    @Test
    public void TDD06_minimumBoundaryScore300AcceptedForLowValue() {
        assertTrue(creditScoreService.checkCreditScore(300, 250.00, "Verified"));
    }

    @Test
    public void TDD07_maximumBoundaryScore850AcceptedForHighValue() {
        assertTrue(creditScoreService.checkCreditScore(850, 900.00, "Verified"));
    }

    // --- 3. Low-to-Medium Value Transactions (<= $500.00) ---

    @Test
    public void TDD08_exactBoundary500ApprovedEvenWithScoreBelow600() {
        boolean approved = creditScoreService.checkCreditScore(450, 500.00, "Verified");
        assertTrue(approved);
    }

    // --- 4. High-Value Transactions (> $500.00) ---

    @Test
    public void TDD09_highValueAbove500RejectedWhenScoreIs599() {
        boolean approved = creditScoreService.checkCreditScore(599, 500.01, "Verified");
        assertAll(
                () -> assertFalse(approved),
                () -> assertEquals(
                        "Transaction denied: Credit score below 600 threshold for high-value requests.",
                        creditScoreService.getLastMessage())
        );
    }

    @Test
    public void TDD10_highValueAbove500ApprovedWhenScoreIsExactThreshold600() {
        boolean approved = creditScoreService.checkCreditScore(600, 500.01, "Verified");
        assertTrue(approved);
    }

    @Test
    public void TDD11_zeroOrNegativeAmountRejected() {
        assertAll(
                () -> assertFalse(creditScoreService.checkCreditScore(750, 0.0, "Verified")),
                () -> assertFalse(creditScoreService.checkCreditScore(750, -50.0, "Verified"))
        );
    }
}