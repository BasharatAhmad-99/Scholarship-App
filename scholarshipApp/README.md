# Scholarship and Financial Aid Management System

**Course:** Software Design and Analysis (SDA) - FAST-NUCES Peshawar, BS (CS 3B), Fall 2026
**Scenario:** Scholarship and Financial Aid Management System
**Group members:** basharat ahmad ali 25p-0568 and saeedullahumar 25p-0522

A Java Swing desktop application. The main entity is **Scholarship** (full Create, Read, Update, Delete).
Students apply, a reviewer approves or rejects, every decision goes into an audit log and an approved
award is linked to the student's fee account.

## How to run

Needs Java 17 or newer (tested with Java 21).

```bash
# compile
mkdir out
javac -d out $(find src -name "*.java")      # on Windows PowerShell: javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName

# run
java -cp out Main
```

Data is kept in memory, so it resets when the program is closed. Two sample scholarships are added at start.

## Tabs

| Tab                    | Who                   | What it does                                |
| ---------------------- | --------------------- | ------------------------------------------- |
| Officer: Scholarships  | Financial Aid Officer | Create, read, update, delete scholarships   |
| Student: Apply         | Student               | Apply, see eligibility result, track status |
| Reviewer: Applications | Reviewer              | Score, add remarks, approve or reject       |
| Audit Log              | Everyone (read only)  | Every decision with user and date/time      |
| Fund Report            | Donor / Admin         | Total fund, awarded, remaining              |

## Project structure

```
src/
  Main.java              creates all objects and starts the window
  model/                 Scholarship, Application, Student, Decision, AuditEntry, ApplicationStatus
  rules/                 EligibilityRule (interface), CgpaRule, FamilyIncomeRule, EligibilityChecker, EligibilityResult
  repository/            ScholarshipRepository, ApplicationRepository (in-memory storage)
  service/               ScholarshipService, ApplicationService, ReviewService, AuditService,
                         FeeService, FeeAccountGateway (interface), DummyFeeAccountGateway, Validator
  ui/                    MainFrame and one panel per tab
```

## Design principles used (from Assignment 4)

- **SRP:** each service has one job. ReviewService saves the decision, AuditService writes the log,
  FeeService posts the award. EligibilityChecker only checks eligibility.
- **OCP:** eligibility conditions are classes that implement `EligibilityRule`. A new rule is a new class
  and is added with `scholarship.addRule(...)`. `EligibilityChecker` is never edited.
- **Dependency Inversion / injection:** `FeeService` depends on the `FeeAccountGateway` interface, and the
  object is passed in through the constructor in `Main`.
- **Information hiding:** `AuditService` keeps its list private. There is only `append()` and a read-only view.

## Input validation

All checks are in `service/Validator.java`: required fields, numbers, CGPA between 0 and 4, strict dates
(`45-02-2027` is rejected), roll number format `25P-0522`, letters-only names, score 0 to 100, remarks required,
deadline not in the past, no duplicate application, no application after the deadline.
