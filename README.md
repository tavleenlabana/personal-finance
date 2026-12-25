# Personal Finance Tracker
Java 21, Swing, JDBC, MySQL, Maven (NetBeans).

## Setup
1. In NetBeans: Clean and Build, then Run.

## Features
Register and sign in, add/edit/delete income and expenses with receipts, history filtered by month and type,
monthly category budgets with warnings, dashboard with pie chart, bar chart, profile photo.

## Design decisions
- DAO layer: the UI never writes SQL. Builder pattern for User and Transaction. One shared connection (Singleton).
- PreparedStatement stops SQL injection; every transaction query also checks user_id.
- Passwords: PBKDF2 with a random salt (slow on purpose, unlike plain SHA-256).
- Money: DECIMAL in MySQL, BigDecimal in Java (double cannot store 0.1 exactly).
- Budgets: unique (user, category, month, year), so saving again updates the limit.

## Known limitations
- Queries run on the Swing event thread, so a slow database would freeze the window (fix: SwingWorker).
- Month totals are summed in Java; SQL SUM would scale better.
- One shared connection suits a single-user desktop app, not a server.
