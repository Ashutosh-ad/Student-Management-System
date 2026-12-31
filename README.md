# CampusOS — Student Management System

A Java Swing desktop application for managing student records, courses and course enrollments, backed by MySQL. CampusOS extends an existing student-management project with redesigned role-based dashboards, account security and enrollment workflows.

## Live interactive demo

[**Launch CampusOS Web Demo**](https://student-campusos-demo.netlify.app/)

Explore the administrator and student workflows directly in your browser, without installing Java or MySQL. This separate HTML/CSS/JavaScript demonstration uses fictional sample data and browser-local storage. It does not connect to the Java desktop application's database or provide production authentication.

## Features

| Administrator | Student |
| --- | --- |
| Dashboard with database statistics | Personal dashboard |
| Register, search, edit and delete student records | View profile and update contact information |
| Create, search, edit and delete courses | Browse and search available courses |
| Review and remove course enrollments | Enroll, view enrolled courses and withdraw |
| Change own password | Change own password |

## Application screenshots

Actual application screens captured during local testing. Sample course records are used for demonstration.

### Role-based sign-in

![Role-based sign-in](screenshots/login.png)

### Administrator overview

![Administrator overview](screenshots/admin-overview.png)

### Course management

![Course management](screenshots/course-catalogue.png)

### Student enrollment workspace

![Student enrollment workspace](screenshots/my-courses.png)

## Technology stack

- Java (Java 8 source target; JDK 11 or newer recommended)
- Swing desktop UI
- JDBC and MySQL 8.0 (8.0.18+ recommended for the account setup below)
- Maven, MySQL Connector/J 8.0.33
- PBKDF2-HMAC-SHA256, random per-password salts, 600,000 iterations

## Database design

`students` and `course` are linked through `enrollments`. The composite primary key prevents duplicate student/course pairs; foreign keys preserve referential integrity. `addmin` stores administrator accounts. The original table and column names are retained for compatibility.

## Local setup (Windows PowerShell)

### 1. Clone the project

```powershell
git clone https://github.com/Ashutosh-ad/Student-Management-System.git
cd Student-Management-System
```

Run `java -version` and `mvn -version` to verify the prerequisites. Start a local MySQL server on port 3306.

### 2. Create the database

Using an administrative MySQL connection in Workbench, open and run `database/schema.sql`. It creates the four tables in dependency order and contains no real data or credentials. Existing tables are not dropped or altered.

For a fresh installation only, run the following statements in Workbench as a database administrator. MySQL returns a generated password; store it privately. If `sms_app` already exists, skip the `CREATE USER` statement and use the existing credentials or rotate them intentionally.

```sql
CREATE USER 'sms_app'@'localhost' IDENTIFIED BY RANDOM PASSWORD;
GRANT SELECT, INSERT, UPDATE, DELETE
ON studentmanagmentsystemuniversity.* TO 'sms_app'@'localhost';
```

### 3. Configure the application and build

Run from the directory containing `pom.xml`:

```powershell
$secret = Read-Host "Enter MySQL password" -AsSecureString
$env:SMS_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $secret).Password
Remove-Variable secret
mvn clean install
```

The application uses the local `sms_app` account. The database password is supplied through an environment variable and should never be committed.

### 4. Create the first administrator

For a **fresh, empty database only**, run:

```powershell
mvn exec:java "-Dexec.mainClass=security.CreateAdmin"
```

Choose an administrator ID and a unique password in the dialog. The password is hashed before insertion. There are no default application login credentials. Skip this step if an administrator already exists. Run setup once, with the application closed.

### 5. Launch

```powershell
mvn exec:java "-Dexec.mainClass=main.main"
```

Sign in as the administrator to register a test student and create courses. Sign in as that student to explore enrollment and profile management. Use fictional data for screenshots and demonstrations. Keep using the same PowerShell session, or set the environment variable again in a new session.

For an older, pre-hashing installation only, back up the database privately before running `mvn exec:java "-Dexec.mainClass=security.PasswordMigration"`. Do not run migration against unrelated databases.

## Project structure

```text
CampusOS/
├── database/schema.sql
├── src/main/java/
│   ├── DataBaseConnector/   # JDBC connection
│   ├── UserInterface/       # Swing views and dashboards
│   ├── admin/               # Login adapters and counts
│   ├── security/            # Password hashing and account utilities
│   └── main/                # Application entry point
├── src/main/resources/
├── screenshots/
├── pom.xml
└── README.md
```

## Security and testing notes

Authentication uses parameterized queries and salted password hashes. Profile editing is separate from password changes. The application is a local desktop portfolio project, not a production multi-user security boundary: it uses a shared database account. Manual functional testing has been performed during development; a comprehensive automated test suite and formal security audit are not included. Legacy classes remain for compatibility. Do not publish database dumps containing user records or secrets.
