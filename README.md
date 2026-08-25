# Property Management System (Java Swing + MySQL + JDBC)

A complete, fully functional, desktop-based **Property Management System** built with **Java**, **Java Swing GUI**, **MySQL Database**, and **JDBC**. Designed for managing real estate properties, tenants, rental lease agreements, and rent payment transactions with dynamic database synchronization.

---

## 🌟 Technologies Used

* **Language**: Java (JDK 21 / 17+)
* **GUI Framework**: Java Swing with modern **FlatLaf 3.5.2** Look & Feel
* **Date Picker**: `JDateChooser` (`jcalendar-1.4.jar`)
* **Database**: MySQL RDBMS (`property_management` database)
* **Connectivity**: JDBC (`mysql-connector-j-8.3.0.jar`) using `PreparedStatement`
* **Architecture**: Clean Layered Architecture (Model, Enums, DAO, Database, GUI, Util)

---

## 📋 Features

1. **Main Dashboard**:
   - Live metrics summary cards showing **Total Properties**, **Available Properties**, **Rented Properties**, **Total Tenants**, **Active Leases**, and **Total Revenue Collected**.
   - Dynamic data loaded directly from MySQL.
   - Professional sidebar navigation.

2. **Property Management Module**:
   - Form fields: Property ID, Name, Address, Type (`APARTMENT`, `HOUSE`, `OFFICE`, `SHOP`), Monthly Rent, Status (`AVAILABLE`, `RENTED`, `MAINTENANCE`), Owner Name.
   - Demonstrates **Radio Button Group** selection for `PropertyStatus`.
   - Full CRUD: Add, Update, Delete with confirmation dialogs, Search, Refresh, Clear.
   - Interactive `JTable` with row selection auto-filling form fields.

3. **Tenant Management Module**:
   - Form fields: Tenant ID, Full Name, Phone, Email, Address, Identification Number (National ID).
   - Validations: Email format check, Phone check, Non-empty fields, Unique Identification Number verification to prevent duplicates.
   - Interactive `JTable` display with search capability.

4. **Lease Management Module**:
   - Connects properties and tenants using dynamic ComboBox selections (`Property Name - ID` and `Tenant Name - ID`).
   - Integrated visual **JDateChooser Date Picker** for **Lease Start Date** and **Lease End Date**.
   - Validations: End Date must be after Start Date, Rent > 0, Security Deposit >= 0.
   - **Automatic Status Synchronization**: Creating an `ACTIVE` lease automatically updates property status to `RENTED` in MySQL.

5. **Payment Management Module**:
   - Select active lease from dynamic ComboBox (`Lease #ID - Property - Tenant`).
   - Visual **JDateChooser Date Picker** for **Payment Date**.
   - Payment Method (`CASH`, `BANK_TRANSFER`, `MOBILE_BANKING`) ComboBox.
   - Payment Status (`PAID`, `PENDING`) using **Radio Buttons**.
   - Full CRUD & JTable tracking.

---

## 🎓 Teacher Requirement Mapping Table

This table explicitly maps every requirement requested by the course instructor to its exact implementation in the codebase:

| Teacher Requirement | Implementation Details in Codebase |
| :--- | :--- |
| **Requirement 1 — JDBC** | Implemented using standard JDBC `DriverManager`, `Connection`, `ResultSet`, and `PreparedStatement` across all DAO classes (`PropertyDAO`, `TenantDAO`, `LeaseDAO`, `PaymentDAO`). No ORMs (Hibernate, Spring, etc.) used. |
| **Requirement 2 — RDBMS** | MySQL database named `property_management` created with proper primary keys (`AUTO_INCREMENT`) and foreign keys (`ON DELETE CASCADE`). |
| **Requirement 3 — Minimum 3 GUI Forms** | Includes **Main Dashboard** plus **4 Major Forms**: `PropertyForm`, `TenantForm`, `LeaseForm`, and `PaymentForm`. |
| **Requirement 4 — Date Class** | Modern `java.time.LocalDate` used throughout application models (`Lease.java`, `Payment.java`) and mapped to/from `java.sql.Date`. Utility class `DateUtil.java` provides helper conversions. |
| **Requirement 5 — Date Picker** | Integrated visual `JDateChooser` date picker components for **Lease Start Date**, **Lease End Date**, and **Payment Date**. Manual date typing is prohibited. |
| **Requirement 6 — Enum Class** | Created 5 Java Enum classes in `src/enums/`: `PropertyType`, `PropertyStatus`, `LeaseStatus`, `PaymentMethod`, `PaymentStatus`. Demonstrated via **Radio Button Groups** for `PropertyStatus` and `PaymentStatus`. |
| **Requirement 7 — JTable** | Customized non-editable `JTable` on every form loading live records from MySQL. Table auto-refreshes on Add/Update/Delete/Search. Clicking a row populates form fields. |
| **Search & Filtering** | Dedicated real-time search field on every form querying MySQL using parameterized `PreparedStatement` `LIKE` queries. |
| **Delete Confirmation** | Modal confirmation dialog (`JOptionPane.showConfirmDialog`) asking *"Are you sure you want to delete this record?"* before deletion. |
| **Property Status Logic** | Active lease creation automatically changes property status to `RENTED` in MySQL. |

---

## 🗄️ Database Setup Instructions

1. Ensure **MySQL Server** is running on your machine (e.g., via XAMPP Control Panel on port `3306`).
2. Open terminal/command line or MySQL Workbench/phpMyAdmin.
3. Import the provided `schema.sql` script into MySQL:

   ```bash
   mysql -u root < schema.sql
   ```

   *Or run the SQL statements in `schema.sql` inside phpMyAdmin or MySQL Workbench.*

---

## 🚀 Build and Run Instructions

### Option 1: Run via Provided Scripts (Recommended)

1. Double-click **`build.bat`** (or run `.\build.bat` in terminal) to compile all source code.
2. Double-click **`run.bat`** (or run `.\run.bat` in terminal) to launch the desktop application.

### Option 2: Run via Command Line

**Compile**:
```bash
javac -d bin -cp "lib/*;src" src/enums/*.java src/model/*.java src/util/*.java src/database/*.java src/dao/*.java src/gui/*.java src/Main.java
```

**Run**:
```bash
java -cp "bin;lib/*" Main
```

---

## 📁 Project Structure

```text
property management/
├── lib/
│   ├── mysql-connector-j-8.3.0.jar
│   ├── jcalendar-1.4.jar
│   └── flatlaf-3.5.2.jar
├── schema.sql
├── build.bat
├── run.bat
├── README.md
└── src/
    ├── Main.java
    ├── enums/
    │   ├── PropertyType.java
    │   ├── PropertyStatus.java
    │   ├── LeaseStatus.java
    │   ├── PaymentMethod.java
    │   └── PaymentStatus.java
    ├── model/
    │   ├── Property.java
    │   ├── Tenant.java
    │   ├── Lease.java
    │   └── Payment.java
    ├── database/
    │   └── DatabaseConnection.java
    ├── dao/
    │   ├── PropertyDAO.java
    │   ├── TenantDAO.java
    │   ├── LeaseDAO.java
    │   └── PaymentDAO.java
    ├── util/
    │   ├── DateUtil.java
    │   ├── ValidationUtil.java
    │   └── UIUtil.java
    └── gui/
        ├── MainDashboard.java
        ├── PropertyForm.java
        ├── TenantForm.java
        ├── LeaseForm.java
        └── PaymentForm.java
```
