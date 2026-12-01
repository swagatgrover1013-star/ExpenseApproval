# Department Expense Approval Workflow

A Java console app for submitting and approving department expenses, backed by MySQL.

## Features

- Register departments (with budgets), employees (EMPLOYEE / MANAGER / FINANCE) and expense categories (with a per-request limit)
- Submit expenses, with checks for:
  - category limits
  - duplicate bills
  - remaining department budget
- Approval workflow: `SUBMITTED → REVIEWED → APPROVED → PAID` (any pending step can be `REJECTED`)
  - Employees cannot approve, and nobody can approve their own expense
  - Only FINANCE can mark an expense as PAID
- Each status change is saved together with a decision-history record in one transaction
- Reports: approved, pending and remaining budget per department, and a list of pending approvals

## Requirements

- Java 21
- MySQL 8
- [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/)

## Setup

1. Create the database and tables:
   ```
   mysql -u root -p < sql/schema.sql
   ```
2. Copy `db.properties.example` to `db.properties` and enter your MySQL password.
3. Add the MySQL Connector/J jar to the classpath. In Eclipse: Project → Properties → Java Build Path → Libraries.

## Run

From Eclipse, run `Main.java`.

Or from the command line, in the project folder:

```
javac -encoding UTF-8 -d bin -cp path/to/mysql-connector-j.jar src/*.java
java -cp "bin;path/to/mysql-connector-j.jar" Main
```

On macOS or Linux, use `:` instead of `;` in the classpath.
