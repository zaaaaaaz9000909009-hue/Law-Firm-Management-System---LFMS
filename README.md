# LFMS — Law Firm Management System (منظومة إدارة مكتب المحاماة)

Desktop application (Java Swing) for managing a law firm: clients, cases, court sessions, documents,
fees/invoices/payments and reports. Built for the *Advanced Object-Oriented
Programming* course (Libyan Academy for Postgraduate Studies, Jabal Al-Akhdar Branch — Fall 2026).

## Features
- Roles: Managing Attorney, Associate Lawyer, Secretary (lawyers only see their own cases).
- Cases with litigation stages, automatic next-session scheduling, appeal-deadline calculation, alerts.
- Fees by **Strategy pattern** (fixed / hourly / percentage) with a **Factory**; invoices and partial payments.
- Document archive with versions, AES-GCM encryption of sensitive fields, and **scanning on Windows (WIA), macOS/Linux (SANE) and any OS via network scanners (eSCL/AirScan)**.
- Editable role-permission matrix, audit log, backup & restore.
- Works on one device (SQLite) or a local network (MySQL main device + other devices).

## OOP design (what to look for in the code)
| Concept | Where |
|---|---|
| Encapsulation | private fields + getters/setters in `lfms.model.*` |
| Inheritance | `Person` → `User`, `Client`; `LfmsException` → 6 specific exceptions; `AbstractCrudPanel` → all data screens |
| Abstract classes | `Person` (abstract `getDisplayInfo`), `BaseDao`, `AbstractCrudPanel` |
| Interfaces | `FeeStrategy`, `Refreshable`, `RowMapper`, `TxWork` |
| Polymorphism / overriding | fee strategies, `getDisplayInfo()`, panels' `reload()` |
| Design patterns | Strategy, Factory (`FeeFactory`), Template Method, Singleton-style `AppSession` |
| Exception handling | `lfms.exception` hierarchy; `Guard` (permissions), `StaleDataException` (optimistic locking) |
| Layering | `model` → `dao` → `service` → `ui` (+ `util`, `billing`, `exception`) |

## Security
PBKDF2 (120k iterations) password hashing with per-user salt (legacy hashes upgraded at login), password policy,
no default accounts (first-run setup), account lock after 5 failed logins, per-installation random encryption key,
permission checks in the **service layer**, role-based data isolation, optional MySQL SSL (`mysql.ssl=true`).

## Run
1. Install **JDK 8+**. For multi-device mode install **MySQL 8** and run `tools/setup-mysql-server.bat` once.
2. Open the project in NetBeans (or run `tools/build-dist.sh` / `.bat` then `dist/run-windows.bat`, `run-mac.command`).
3. **No default accounts or passwords.** On first run the program asks you to create the manager account with your own password.
4. Copy `config/lfms.properties.example` to `config/lfms.properties` to customise (it is git-ignored).

## Tests
`tools/run-tests.sh` (or `.bat`) — 25 automated checks on a temporary SQLite DB (first-run setup, security, permissions, lawyer data isolation,
optimistic locking, transactions, billing, sessions, crypto, scanning via a mock eSCL server / fake SANE, schema upgrade).

## Javadoc
Generated HTML documentation: `Javadoc_03441.zip` (open `index.html`), or run `javadoc` on `src`.

## Author
Student ID: 03441
