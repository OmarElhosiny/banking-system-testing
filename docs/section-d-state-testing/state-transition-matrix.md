# Section D - Account state transition matrix

[AdminController](../../src/main/java/com/banking/controller/AdminController.java) handles five events across four client states. Each cell shows the expected next state when the guard holds. **Blocked** means the event is invalid in the current state even when its guard holds.

| Current state | Verify | Reject | Suspend | Appeal | Close |
| --- | --- | --- | --- | --- | --- |
| Unverified | Verified (TC01) | Closed (TC02-TC04) | Blocked (TC17) | Blocked (TC18) | Blocked (TC19) |
| Verified | Blocked (TC20) | Blocked (TC21) | Suspended (TC05) | Blocked (TC22) | Closed (TC07) |
| Suspended | Blocked (TC23) | Blocked (TC24) | Blocked (TC25) | Verified (TC06) | Closed (TC08) |
| Closed | Blocked (TC26) | Blocked (TC27) | Blocked (TC28) | Blocked (TC29) | Blocked (TC30) |

## Guard conditions

An accepted event returns true and changes the status. A blocked event or a failed guard returns false and leaves the status unchanged.

| Current state | Event | Required condition | Guard passes | Guard fails |
| --- | --- | --- | --- | --- |
| Unverified | Verify | kycVerified | TC01 | TC09 |
| Unverified | Reject | invalidDocuments OR timeout | TC02-TC04 | TC10 |
| Verified | Suspend | violationDetected | TC05 | TC11 |
| Suspended | Appeal | appealSubmitted AND feePaid | TC06 | TC12-TC14 |
| Verified | Close | closureApproved | TC07 | TC15 |
| Suspended | Close | closureApproved | TC08 | TC16 |

Reject succeeds for invalid documents alone (TC02), a timeout alone (TC03), or both (TC04). Appeal fails without payment (TC12), without an appeal (TC13), or without either (TC14).

## Test execution

[AccountStateTransitionTest](../../src/test/java/com/banking/state/AccountStateTransitionTest.java) ran 31 JUnit tests. All 31 passed.

| Test cases | Scenario | Passed |
| --- | --- | ---: |
| TC01-TC08 | Valid transitions | 8/8 |
| TC09-TC16 | Failed guards in valid source states | 8/8 |
| TC17-TC30 | Events blocked by the current state | 14/14 |
| TC31 | Consecutive transitions on one client | 1/1 |

TC31 follows one client through Unverified → Verified → Suspended → Verified → Closed using Verify, Suspend, Appeal and Close in order.

## State model coverage

| Measure | Covered / total | Coverage |
| --- | ---: | ---: |
| States | 4/4 | 100% |
| Valid transitions | 6/6 | 100% |
| Invalid state-event pairs | 14/14 | 100% |

The matrix contains 20 state-event pairs. The three successful Reject cases exercise one transition. Guard variations and TC31 add tests without adding new pairs. These percentages measure the model above and do not measure Java line or branch coverage.
