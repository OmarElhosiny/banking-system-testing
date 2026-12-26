# Section E: Test-Driven Development (TDD) — Client Credit Score Check

**Author:** Omar Elhosiny (Member 2)  
**Test Suite:** `src/test/java/com/banking/tdd/CreditScoreCheckTDDTest.java`  
**Implementation:** `src/main/java/com/banking/service/CreditScoreService.java`  
**CSV Test Cases:** [`../test-cases/credit-score-tdd-tests.csv`](../test-cases/credit-score-tdd-tests.csv)

---

## 1. Feature Overview & Expected Behavior

When a client initiates a high-value withdrawal, transfer, or loan request (`> $500.00`), the banking system runs `CreditScoreService.checkCreditScore(int creditScore, double amount, String accountStatus)`:

1. **Account State Guard**: If `accountStatus` is `"Closed"` or `"Suspended"`, reject immediately (`return false`) regardless of credit score.
2. **Credit Score Range Validation**: Credit score must satisfy `300 <= creditScore <= 850`. Any score `< 300` or `> 850` throws `IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.")`.
3. **Active Account & Positive Amount**: Account must be `"Verified"` and `amount > 0`; otherwise reject (`return false`).
4. **Threshold & Score Evaluation**:
   - **Low-to-Medium Value (`amount <= $500.00`)**: Approved (`return true`) for any valid credit score (`300`–`850`).
   - **High-Value (`amount > $500.00`)**:
     - Approved (`return true`) if `creditScore >= 600`.
     - Rejected (`return false`) if `creditScore < 600` with message: `"Transaction denied: Credit score below 600 threshold for high-value requests."`

---

## 2. TDD Test Plan (CSV: `credit-score-tdd-tests.csv`)

All 11 JUnit tests were written **before** the real implementation, combining **Equivalence Partitioning (EP)**, **Boundary Value Analysis (BVA)**, **state guards**, and **100% branch coverage** of `checkCreditScore(...)`.

| Test ID | Input `(score, amount, status)` | What It Checks | Expected Result | Final Status |
|---|---|---|---|---|
| TDD01 | `(200, 100.00, Closed)` | Closed account rejected immediately even with invalid score | `false` | Pass |
| TDD02 | `(800, 200.00, Suspended)` | Suspended account rejected immediately even with high score | `false` | Pass |
| TDD03 | `(700, 100.00, Unverified)` | Unverified account rejected | `false` | Pass |
| TDD04 | `(299, 250.00, Verified)` | Score below minimum 300 | Throws `IllegalArgumentException`: `Invalid credit score. Score must be between 300 and 850.` | Pass |
| TDD05 | `(851, 250.00, Verified)` | Score above maximum 850 | Throws `IllegalArgumentException`: `Invalid credit score. Score must be between 300 and 850.` | Pass |
| TDD06 | `(300, 250.00, Verified)` | Exact minimum boundary score 300 accepted | `true` | Pass |
| TDD07 | `(850, 900.00, Verified)` | Exact maximum boundary score 850 accepted for high value | `true` | Pass |
| TDD08 | `(450, 500.00, Verified)` | Exact `$500.00` approved even when score `< 600` | `true` | Pass |
| TDD09 | `(599, 500.01, Verified)` | High value (`> $500.00`) denied at score 599 | `false` + `Transaction denied: Credit score below 600 threshold for high-value requests.` | Pass |
| TDD10 | `(600, 500.01, Verified)` | High value (`> $500.00`) approved at exact threshold 600 | `true` | Pass |
| TDD11 | `(750, 0.0 / -50.0, Verified)` | Zero and negative amounts rejected | `false` | Pass |

---

## 3. Red → Green → Refactor Progression

### Phase 1: Red (TDD Stub Code — Tests Written First)

Minimal compiling stub written before any business logic:

```java
package com.banking.service;

public class CreditScoreService {

    private String lastMessage = "";

    public boolean checkCreditScore(int creditScore, double amount, String accountStatus) {
        // TDD Stub: minimal placeholder before full implementation
        return false;
    }

    public String getLastMessage() {
        return lastMessage;
    }
}
```

**Red Phase Execution Result (`7 failed, 4 passed of 11 tests — 104 ms`):**

![TDD Red Phase — 7 failed, 4 passed](screenshots/tdd-red-phase-7-failed-4-passed.jpg)

- **Failed (7 tests)**: `TDD04`, `TDD05` (missing `IllegalArgumentException`), `TDD06`, `TDD07`, `TDD08`, `TDD10` (expected `true`, stub returned `false`), and `TDD09` (missing exact denial message).
- **Passed (4 tests)**: `TDD01`, `TDD02`, `TDD03`, `TDD11` (all expected `false`, which happened to match the stub's default `return false;`).

---

### Phase 2: Green (Full Implementation)

```java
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
```

Re-running `CreditScoreCheckTDDTest` passed **11/11 tests (Green)** via Maven Surefire (`mvn test`).

---

### Phase 3: Refactor

- Extracted all magic numbers (`300`, `850`, `600`, `500.00`) and error message strings into `public static final` constants.
- Integrated `CreditScoreService` into `ClientController.withdraw(...)`, `ClientController.transfer(...)`, and `ClientController.requestLoan(...)`, and wired `requestLoan` into `ClientDashboard.java` and `dashboard.html`.
- Re-ran the full test suite (`CreditScoreCheckTDDTest` 11/11, `TransferLimitBlackBoxTest` 8/8, `ClientDashboardUITest` 8/8) with zero regressions.

---

## 4. TDD Narrative Summary & Key Learning Points

Applying TDD to **Client Credit Score Check** forced us to resolve rule-ordering and boundary decisions **before** writing any conditional statements:

1. **Guard ordering mattered**: Writing `TDD01` first clarified that a `Closed` or `Suspended` account must return `false` immediately *before* evaluating credit score range validation — even if the score is invalid (`200`).
2. **Boundary precision**: Defining `299/300`, `599/600`, `850/851`, and `$500.00/$500.01` upfront eliminated off-by-one bugs (`<` vs `<=`).
3. **Proving tests actually catch defects**: Seeing **7 tests fail** on the stub (Red phase) confirmed the suite genuinely verifies behavior rather than passing trivially.
4. **Confidence during refactoring & integration**: Having all 11 passing tests made integrating the credit check into the `$1,000.00` daily transfer limit (`ClientController`) and **Request Loan** feature (`ClientDashboard` / `dashboard.html`) fast and regression-free.
