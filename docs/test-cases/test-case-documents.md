# Final Report Notes — Key Defect Findings

## Defect: `Account.java` Does Not Block `"Unverified"` Accounts (Sample Code)

- **File**: `src/main/java/com/banking/model/Account.java`
- **Issue**:
  - `deposit(double amount)` only checks `status.equals("Closed") || amount <= 0` — it does **not** reject `"Unverified"` accounts.
  - `withdraw(double amount)` only checks `status.equals("Closed") || status.equals("Suspended")` — it does **not** reject `"Unverified"` accounts.
- **Additional Observation**:
  - Constructors (`new Account(balance, "Unverified")`, `new Client(..., balance, "Unverified", ...)`) and `setStatus("Unverified")` do not restrict non-zero initial balances. These were intentionally kept flexible so test suites can set up preconditions directly.
- **Why `Account.java` Was Kept Unchanged**:
  - `Account.java` is the original provided code *"To Be Tested"*. Keeping it unchanged preserves the baseline for Youssef's mutation testing (`M1`–`M6`) and black-box bug-reproduction tests (`AccountBugTest.java`: `EP04_unverifiedDeposit`, `EP09_unverifiedWithdrawal`).
- **Proper Enforcement in Application Layer**:
  - `TransactionProcessor.java` and `ClientController.java` properly block deposits, withdrawals, and transfers for `"Unverified"` accounts.
