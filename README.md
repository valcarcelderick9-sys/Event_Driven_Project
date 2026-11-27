# SafeConnect Banking Portal — Java Swing + PostgreSQL

This is the updated native Java Swing coursework project. The interface remains in one main Java class and preserves the SafeConnect navy-blue professional design, customer directory, transactions, loan applications/approvals, reports, user management, audit log, and light/dark theme.

## What changed

- Removed the Manager/Staff role-switch dropdown that rebuilt the whole window. The header now shows the signed-in username and role as read-only text.
- Login determines the role from the account; the user cannot elevate privileges by choosing a role in the interface.
- Added Admin as a separate system-administration role. Admin can create accounts and assign Staff, Manager, or Admin roles. Manager can create Staff accounts only. Staff cannot create accounts or open management sections.
- Added a PostgreSQL JDBC dependency and database schema for users, customers, transactions, loan applications, and audit logs.
- Removed ArrayList demo seeding for customers, transactions and loans. On startup, the application loads existing PostgreSQL records. Default demo login users are created in PostgreSQL only when the users table is empty.
- Customer balances, transactions, loan changes, user changes, and audit events are saved through JDBC. Transaction records and balances are persisted together as part of the application's save cycle.
- New user creation asks for a password and stores a SHA-256 password digest, not the plain password. This is a coursework demonstration and is not production-grade authentication; real deployments should use a password-specific KDF such as Argon2id or bcrypt and stronger access controls.
- If PostgreSQL is unavailable, the UI opens in demo mode and clearly labels the database as disconnected. Changes in demo mode are not persistent.

## Requirements

- Java 17 or newer
- Maven 3.8 or newer (or open the folder in IntelliJ IDEA and let Maven import dependencies)
- PostgreSQL installed and running
- pgAdmin 4 is recommended for database administration

## 1. Create the database in pgAdmin

1. Open pgAdmin 4 and connect to your PostgreSQL server.
2. Right-click **Databases** → **Create** → **Database**.
3. Name it `safeconnect_banking` and click **Save**.
4. Select the new database, open **Tools → Query Tool**, open `database/schema.sql`, and execute it. The Java application also creates these tables automatically when it connects.

## 2. Configure the connection

The application uses these environment variables, with the shown URL/user defaults:

- `SAFECONNECT_DB_URL` — default `jdbc:postgresql://localhost:5432/safeconnect_banking`
- `SAFECONNECT_DB_USER` — default `postgres`
- `SAFECONNECT_DB_PASSWORD` — the PostgreSQL password for that user. If this variable is not set, the app now prompts for the password at startup; it does not save the password in the project files.

Default connection settings are `jdbc:postgresql://localhost:5432/safeconnect_banking` and username `postgres`. If your PostgreSQL server uses a different port or username, set `SAFECONNECT_DB_URL` or `SAFECONNECT_DB_USER` in IntelliJ Run → Edit Configurations → Environment variables.

The app does not need pgAdmin to remain open, but the PostgreSQL Windows service must be running and the database must exist. Never commit your database password to GitHub.

### If the connection still fails

1. Open Windows Services (`Win + R`, type `services.msc`) and make sure the PostgreSQL service is Running.
2. In pgAdmin, connect to the server and confirm that `safeconnect_banking` exists under Databases. If not, right-click Databases → Create → Database.
3. Check the server's port in pgAdmin connection properties; the default is 5432.
4. Open the project folder in IntelliJ and click the Maven reload/reimport button. Wait for `org.postgresql:postgresql:42.7.14` to finish downloading.
5. Run `BankingCustomerServicePortal.main()` again and enter the PostgreSQL password when prompted.
6. The app now shows a connection error dialog with the failure reason. If it still fails, share the exact error text (hide any password) so the host, port, database, or authentication issue can be identified.

## 3. Run the project

**IntelliJ IDEA:** Open the `BankingCustomerServicePortal` folder, accept/import the Maven project, wait for Maven to download the PostgreSQL JDBC driver, set the three environment variables in Run → Edit Configurations, and run `BankingCustomerServicePortal.main()`.

**Windows:** Set the environment variables in Command Prompt and run `run.bat` from the project folder. Maven must be installed and available on PATH.

## Default login accounts (created in PostgreSQL only if no users exist)

These are initial demonstration accounts only:

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Manager | `manager` | `manager123` |
| Staff | `staff` | `staff123` |

Change these passwords before sharing the project. Default account records are created in the database on a fresh setup. Accounts created through User Management must be given the temporary password entered in the dialog.

## Verify database persistence

After signing in and adding a customer, recording a transaction, or submitting a loan, open pgAdmin → `safeconnect_banking` → Schemas → public → Tables. Right-click a table and choose **View/Edit Data → All Rows**. Close and reopen the Java app and confirm the saved data is still there.

## Important limitations

This is a coursework demonstration, not banking software suitable for real customer funds. The UI uses in-memory collections as working copies, but actions persist them to PostgreSQL. Customer edit/delete controls are included; delete removes dependent transactions and loan applications before removing the customer. Use a proper repository/service layer, database-enforced authorization, atomic database transactions for balance changes, migration/version management, and a strong password KDF before any real deployment. The optional customer photo is currently a local file path and is not copied into PostgreSQL. Do not use real customer or financial data.
