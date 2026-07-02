# Sports Equipment Management System

A Java + MySQL desktop application for a school sports department to track
equipment inventory and student equipment requests.

## What it does

- Students log in, request equipment for a sport, and view their request history.
- Teachers log in and manage sports, manage inventory (add/update/delete),
  issue equipment (via student requests), process returns (with condition
  checks), see low-stock/damaged alerts, and generate/export reports.

## 1. Set up the database

1. Open **phpMyAdmin** (or the MySQL command line).
2. Import `sql/schema.sql`. This drops/creates a `sports_equipment` database,
   creates all tables, and inserts two test accounts plus some sample stock.

Test accounts created by the seed data:

| Role    | Username  | Password    |
|---------|-----------|-------------|
| Teacher | teacher1  | teacher123  |
| Student | student1  | student123  |

3. If your MySQL root user has a password, or you use a different username,
   update the three constants at the top of
   `src/main/java/com/sportsequip/db/Database.java`.

## 2. Open the project in NetBeans

1. In NetBeans: **File > Open Project**, and select the `PROJECT` folder.
   NetBeans recognises the `pom.xml` file automatically as a Maven project
   (no manual jar setup needed - the MySQL driver is pulled in by Maven).
2. Right-click the project > **Clean and Build** to download dependencies.
3. Right-click the project > **Run** (or run `Main.java` directly).

## 3. Project layout

```
src/main/java/com/sportsequip/
  Main.java              entry point
  db/                     database connection
  model/                  plain data classes (User, Sport, InventoryItem, ...)
  util/                   PasswordUtil, Validator
  dao/                    all SQL access (PreparedStatements only)
  service/                AlertManager, ReportGenerator
  ui/                     Swing screens
    student/              student-only panels
    teacher/               teacher-only panels
```

## Notes

- Passwords are stored as SHA-256 hashes, never in plain text.
- All database writes use `PreparedStatement`, so the app is not vulnerable
  to SQL injection.
- Submitting a request and reducing stock happen inside a single database
  transaction, so the two can never go out of sync.
