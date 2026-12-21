# Mini Loan Origination Application

A menu-driven console application that takes a loan from customer registration through eligibility
assessment (EMI and FOIR), reviewer decision, simulated disbursement and a push to a simulated core
banking table. Built with **Java 21, JDBC and MySQL 8** as a campus assignment.

## Features
- Register and search customers (ID, name or mobile)
- DRAFT applications for PERSONAL and EDUCATION loans; edit allowed only in DRAFT
- Submission validates age, mobile, income, tenure and product limits, then calculates EMI and FOIR
- Reviewer approve / reject (rejection needs a reason); Application Form generated on approval
- One-time disbursement with a unique reference; full rollback on failure
- Application history (audit trail) for every action
- Nine SQL reports (`sql/reports.sql`) available from the menu
- Overdue-review utility (ScheduledExecutorService, alerts, CSV export)
- CoreDataPush utility (copies DISBURSED cases to `ng_core_banking`, then moves them to EXIT)
- Product limits are stored in the database, so the business can change them without code changes

## Workflow
`DRAFT -> UNDER_REVIEW -> APPROVED -> DISBURSED -> EXIT`, with `REJECTED` possible at submission
or at review. `REJECTED` and `EXIT` are terminal.

## Requirements
- JDK 17 or above (developed on Java 21)
- MySQL 8 and MySQL Workbench
- MySQL Connector/J (included in `lib/`)
- Eclipse IDE (or any Java IDE)

## Setup
1. Open `sql/schema.sql` in MySQL Workbench and run the whole script.
2. Import the project into Eclipse and make sure `lib/mysql-connector-j-9.7.0.jar` is on the build path.
3. Set these environment variables (Eclipse: Run > Run Configurations > MainMenu > Environment):
   - `DB_USER` (default `root`)
   - `DB_PASS` (your MySQL password)
   - `DB_URL` (optional, default `jdbc:mysql://localhost:3306/loan_origination`)
4. Run `com.loan.console.MainMenu`.

## Menu
| Option | Action |
|---|---|
| 1, 2 | Register / search customer |
| 3, 4, 5 | Create, edit, submit application |
| 6, 7 | View application with history; list a customer's applications |
| 8, 9, 10 | List pending reviews; approve (credit approval); reject |
| 11 | Disburse |
| 12 | Toggle simulated failure (for the rollback test) |
| 13 | Reports |
| 14, 15, 16 | Overdue-review scheduler: start, run now, stop |
| 17, 18, 19 | CoreDataPush: start, run now, stop |
| 20 | Change business date |
| 0 | Exit |

## Project structure
```
src/com/loan/
  model/     Customer, LoanApplication, ProductConfig, Disbursement, LoanStatus
  dao/       JDBC data access (PreparedStatement)
  service/   Business rules, EMI/FOIR, transactions, reports, documents
  util/      DBUtil, ValidationUtil, FormatUtil
  console/   MainMenu
  utility/   OverdueReviewUtility, CoreDataPush
sql/         schema.sql, reports.sql
```

## Rules at a glance
- Age 21 to 60 completed years on submission; mobile exactly 10 digits and unique
- PERSONAL: 50,000 to 5,00,000, 12 to 60 months, minimum income 20,000, 12% p.a.
- EDUCATION: 1,00,000 to 10,00,000, 12 to 84 months, minimum income 15,000, 10% p.a.
- `EMI = P x r x (1+r)^n / ((1+r)^n - 1)`, `FOIR = (obligations + EMI) / income x 100`, eligible if FOIR <= 50%
- One active application (DRAFT, UNDER_REVIEW, APPROVED) per customer per product

## Notes
All data in tests is fake. Generated files go to `documents/` (Application Forms) and `exports/` (CSV).
