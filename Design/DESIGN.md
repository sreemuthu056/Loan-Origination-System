# Design: Mini Loan Origination Application

Console application in **Java 21, JDBC and MySQL 8**. A loan moves from application to eligibility check, review, disbursement and a push to a simulated core banking table.

## 1. Workflow

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> UNDER_REVIEW: submit, rules pass
    DRAFT --> REJECTED: submit, a rule fails
    UNDER_REVIEW --> APPROVED: reviewer approves
    UNDER_REVIEW --> REJECTED: reviewer rejects (reason required)
    APPROVED --> DISBURSED: disburse once
    DISBURSED --> EXIT: CoreDataPush
    REJECTED --> [*]
    EXIT --> [*]
```

- Transitions are checked in `LoanStatus.canMoveTo()` and again in every `UPDATE ... WHERE status = expected`.
- One active application (DRAFT, UNDER_REVIEW, APPROVED) per customer per product.
- Credit approval is the `APPROVED` status. The Application Form is generated at that point.

## 2. Structure

| Package | Role |
|---|---|
| `console` | `MainMenu`: input and output only |
| `service` | Business rules, EMI/FOIR, transactions, reports, documents |
| `dao` | All SQL using `PreparedStatement` |
| `model` | Data classes and the `LoanStatus` enum |
| `util` | `DBUtil`, `ValidationUtil`, `FormatUtil` (Indian number format) |
| `utility` | `OverdueReviewUtility`, `CoreDataPush` |

## 3. Database

[ER diagram](Loan_originating_application ER.png)

**How the tables fit together**

- A **customer** can have many **loan applications**, and each application belongs to one **product** in `product_config`.
- Every application keeps its audit trail in `application_history`, and can have at most one row in `disbursement`.
- Overdue reviews are recorded in `system_alerts`. After a successful push, the loan is copied to `ng_core_banking`.
- `utility_run` stands alone and logs each run of the overdue-review utility.

**Constraints that protect the data**

| Table | Constraint | What it prevents |
|---|---|---|
| `customer` | `UNIQUE(mobile)` | Two customers with the same mobile number |
| `disbursement` | `UNIQUE(application_id)`, `UNIQUE(reference)` | Paying an application twice, or reusing a reference |
| `system_alerts` | `UNIQUE(application_id, alert_type)` | More than one overdue alert per application |
| `ng_core_banking` | `UNIQUE(application_id)` | The same loan being pushed twice |
| `loan_application` | `CHECK` on `status` | Any status outside the allowed six |

**Configurable rules:** limits, tenures, minimum income and interest rates are stored in `product_config`, so the business can change them with a simple update, with no code change.

## 4. Rules

- **Customer:** age 21 to 60 completed years on submission; future date of birth rejected; mobile exactly 10 digits and unique.
- **Inputs:** income positive, obligations 0 or more, tenure a whole number.
- **Products:** PERSONAL 50,000 to 5,00,000, 12 to 60 months, income at least 20,000, 12%. EDUCATION 1,00,000 to 10,00,000, 12 to 84 months, income at least 15,000, 10%.
- **EMI:** `P x r x (1+r)^n / ((1+r)^n - 1)`, with `r = annual rate / 12 / 100`.
- **FOIR:** `(obligations + EMI) / income x 100`. Eligible when at most 50%.
- Money uses `BigDecimal` (HALF_UP, 2 decimals). All failed rules are listed together.

## 5. Integrity

| Mechanism | Purpose |
|---|---|
| Transactions (`commit` / `rollback`) | Submit, decide, disburse and each core push succeed or fail as a whole, with a history row |
| `SELECT ... FOR UPDATE` | Locks the row so two actions cannot change one application together |
| `UNIQUE(application_id)`, `UNIQUE(reference)` | One disbursement per application; no duplicate reference |
| `INSERT IGNORE` + unique keys | Re-running a utility never creates duplicate alerts or core rows |
| `PreparedStatement` | No SQL injection |

Files (Application Form, CSV) are written after the commit, because a file cannot be rolled back.

## 6. Utilities

- **Overdue review:** `ScheduledExecutorService` at set times, or "Run now" (same method). `UNDER_REVIEW` older than 2 calendar days gets one `REVIEW_OVERDUE` alert. Status is unchanged. Exports `exports/pending_reviews_YYYYMMDD.csv` with an `OverdueFlag` column and logs each run in `utility_run`.
- **CoreDataPush:** every 10 seconds, or "Run now". For each `DISBURSED` case, in one transaction: lock, copy to `ng_core_banking`, set `EXIT`, write history. A failed case rolls back and is retried, so nothing is missed or duplicated.

## 7. Reports (`sql/reports.sql`, menu 13)

Application register, product and branch pipeline, disbursement (daily, monthly, quarterly, branch), overdue reviews, customers without disbursement, repeat applicants.

## 8. Run it

1. Run `sql/schema.sql` in MySQL Workbench.
2. Set environment variables `DB_USER` and `DB_PASS` (optional `DB_URL`).
3. Run `com.loan.console.MainMenu`.

| Menu | Action |
|---|---|
| 1, 2 | Register / search customer |
| 3, 4, 5 | Create, edit, submit application |
| 6, 7 | View with history; list a customer's applications |
| 8, 9, 10 | Pending reviews; approve; reject |
| 11, 12 | Disburse; toggle simulated failure |
| 13 | Reports |
| 14, 15, 16 | Overdue scheduler: start, run now, stop |
| 17, 18, 19 | CoreDataPush: start, run now, stop |
| 20 | Change business date |
