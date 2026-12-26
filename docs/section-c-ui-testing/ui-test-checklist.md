# Section C: Client Dashboard (`dashboard.html`) — UI Test Checklist

**Author:** Omar Elhosiny (Member 2)  
**Web Page:** `src/main/resources/static/dashboard.html`  
**Java UI Component:** `src/main/java/com/banking/ui/ClientDashboard.java`  
**Automated Test Suite:** `src/test/java/com/banking/ui/ClientDashboardUITest.java` (`8/8` passing)  
**CSV Test Cases:** [`../test-cases/client-dashboard-ui-tests.csv`](../test-cases/client-dashboard-ui-tests.csv)

---

## 1. Automated UI Test Checklist (`client-dashboard-ui-tests.csv`)

| Test ID | Input | What It Checks | Expected Result | Status |
|---|---|---|---|---|
| UI01 | `status = Verified` | Verified state badge color and buttons | Badge=`Verified` (Green); all 5 buttons enabled | Pass |
| UI02 | `status = Suspended` | Suspended state badge color and locked actions | Badge=`Suspended` (Orange); Withdraw, Transfer, and Loan disabled; Deposit and Statement enabled | Pass |
| UI03 | `status = Closed` | Closed state badge color and all buttons locked | Badge=`Closed` (Red); all 5 buttons disabled | Pass |
| UI04 | Suspended: `submitWithdraw/Transfer/Loan`; Closed: `submitDeposit` | Direct calls blocked when buttons are disabled | All return `false`; balance stays `$1000.00` | Pass |
| UI05 | Deposit/Withdraw with `""`, `"abc"`, `"0"`, `"-25"` | Input validation rejects invalid amounts | All return `false` with inline error message; balance stays `$1000.00` | Pass |
| UI06 | Deposit `$250.50` then Transfer `$250.50` to `ACC-1002` | Valid transactions update UI balance, toast, and statement | Balance=`$1000.00`; success messages shown; 2 statement entries | Pass |
| UI07 | `dashboard.html` DOM | Required HTML IDs and status CSS classes exist | All required element IDs (incl. `loanBtn`) and `status-*` classes found | Pass |
| UI08 | Loan `$600.00` with score `720` then score `550` | Request Loan uses Credit Score Check | `720`=`Credit check approved.`; `550`=denied with exact threshold message; 1 statement entry | Pass |

---

## 2. Manual Browser Verification Screenshots (`dashboard.html`)

### Verified State — Deposit Successful & Statement Updated
![Verified State and Deposit](screenshots/ui-01-verified-deposit-statement.jpg)

### Suspended State — Orange Badge, Withdraw & Transfer Disabled
![Suspended State](screenshots/ui-02-suspended-state.jpg)

### Closed State — Red Badge, All Buttons Disabled
![Closed State](screenshots/ui-03-closed-state.jpg)

### Input Validation Error — Negative Amount (`-50`) Rejected
![Negative Amount Validation](screenshots/ui-04-negative-amount-validation.jpg)

### Transfer Limit Rejection — `$1,300` Exceeds `$1,000.00` Limit
![Transfer Limit Exceeded](screenshots/ui-05-transfer-limit-exceeded.jpg)

### Credit Score Rejection — High-Value Transfer (`$600`, Score `550`)
![Credit Score Transfer Denied](screenshots/ui-06-credit-score-transfer-denied.jpg)

### Request Loan Approved — Credit Score `720`
![Loan Approved](screenshots/ui-07-loan-approved.jpg)

### Request Loan Denied — High-Value (`$900`, Score `550`)
![Loan Denied Low Score](screenshots/ui-08-loan-denied-low-score.jpg)
