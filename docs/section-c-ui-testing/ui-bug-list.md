# Section C: Client Dashboard (`dashboard.html`) — UI Bug List

**Author:** Omar Elhosiny (Member 2)  
**Scope:** `src/main/resources/static/dashboard.html` & `src/main/java/com/banking/ui/ClientDashboard.java`

---

## Identified & Resolved UI Bugs

- **BUG-UI-01 — Programmatic Bypass on Disabled Buttons**
  - **Issue**: Relying only on the HTML `disabled` attribute allowed direct handler/method invocation when the account status was `Suspended` or `Closed`.
  - **Fix**: Added explicit state guard checks inside `handleWithdraw()`, `handleTransfer()`, `handleLoanRequest()`, and all `submit*` methods in `ClientDashboard.java` so automated calls fail safely without modifying balance.
  - **Verified By**: `UI04` (`ClientDashboardUITest`).

- **BUG-UI-02 — Partial Numeric String Parsing**
  - **Issue**: JavaScript's `parseFloat("100abc")` silently parses `100` instead of rejecting invalid alphanumeric text.
  - **Fix**: Added strict regex validation (`/^-?\d+(\.\d{1,2})?$/`) before parsing so mixed characters, blank values, `0`, and negative numbers always display an inline error.
  - **Verified By**: `UI05` and screenshot `ui-04-negative-amount-validation.jpg`.

- **BUG-UI-03 — Self-Transfer Allowed**
  - **Issue**: Entering the client's own account ID (`ACC-1001`) as the transfer recipient would deduct from the daily transfer allowance without moving funds to another account.
  - **Fix**: Added validation enforcing `ACC-XXXX` format and blocking `target === state.accountNumber` (and `sender == recipient` in `ClientController`).

- **BUG-UI-04 — Floating-Point Currency Formatting**
  - **Issue**: Decimal transactions (e.g., `0.10`) could display without trailing zeros (`$1000.1`).
  - **Fix**: Standardized currency display using fixed two-decimal formatting (`$1,000.10` in `dashboard.html` and `String.format("$%.2f", ...)` in `ClientDashboard.java`).

- **BUG-UI-05 — Missing Request Loan Control in Initial Dashboard**
  - **Issue**: `ClientController.requestLoan(...)` existed in the backend to satisfy the spec's Credit Score Check requirement, but the button was not initially exposed in `dashboard.html` or `ClientDashboard.java`.
  - **Fix**: Added **Request Loan** (`#loanBtn`) to `dashboard.html`, added `isRequestLoanButtonEnabled()` and `submitLoanRequest(...)` to `ClientDashboard.java`, enforced state disabling for `Suspended`/`Closed`, and added `UI08_loanRequestUsesCreditScoreCheck`.
  - **Verified By**: Screenshots `ui-07-loan-approved.jpg` and `ui-08-loan-denied-low-score.jpg`.

---

## Visual Notes From Manual Testing
- Notice in `ui-01` through `ui-06` (captured before adding `Request Loan`), the button row had 4 buttons cleanly aligned in one row; after adding **Request Loan** (`ui-07` and `ui-08`), the 5th button **View Statement** wrapped cleanly onto a second full-width row due to `flex: 1 1 140px`. Both layouts remain readable and responsive on desktop and mobile widths.
