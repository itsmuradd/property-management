# 🏢 Property Management System (Java Swing + MySQL + JDBC)

> A complete, fully functional, enterprise-grade **Property Management System** developed for university GUI & Database courses. Built using **Java Swing**, **FlatLaf Look & Feel**, **JDBC**, **MySQL RDBMS**, and **Node.js REST APIs**.

---

## 📸 Application Screenshots & Live Previews

### 📊 1. Main Dashboard & Real-Time Metrics
Real-time stats cards displaying Total Properties, Available Units, Rented Units, Registered Tenants, Active Leases, and Total Revenue loaded dynamically from MySQL.
![Dashboard Overview](assets/Screenshot%202026-08-25%20231852.png)

---

### 🏠 2. Property Management Directory
Interactive JTable displaying property records, types (`APARTMENT`, `HOUSE`, `OFFICE`, `SHOP`), monthly rent, owner details, and status badges.
![Property Management](assets/Screenshot%202026-08-25%20231902.png)

---

### 📝 3. Property Entry Modal (Radio Button Enum Demonstration)
Demonstrates `JRadioButton` group selection for `PropertyStatus` (`AVAILABLE`, `RENTED`, `MAINTENANCE`) as required by syllabus guidelines.
![Add Property Modal](assets/Screenshot%202026-08-25%20231939.png)

---

### 👥 4. Tenant Directory Module
Manage registered tenants, contact information, email formatting, and unique National ID numbers.
![Tenant Directory](assets/Screenshot%202026-08-25%20231911.png)

---

### 📄 5. Lease Agreements Module
Manage property lease contracts, connecting properties and tenants with automated property status synchronization.
![Lease Agreements](assets/Screenshot%202026-08-25%20231920.png)

---

### 📅 6. Create Lease Agreement Modal (Visual Date Pickers)
Integrated visual date pickers (`JDateChooser`) for **Lease Start Date** and **Lease End Date** with dynamic property & tenant selection.
![Create Lease Modal](assets/Screenshot%202026-08-25%20231954.png)

---

### 💳 7. Payment Records & Transaction History
Track rent payment transactions, payment dates (`JDateChooser`), payment methods (`CASH`, `BANK_TRANSFER`, `MOBILE_BANKING`), and status (`PAID`, `PENDING`).
![Payment Records](assets/Screenshot%202026-08-25%20231930.png)

---

## 🌟 Core Modules & Features

### 1. 📊 Main Dashboard Module
- **Live Statistical Metrics Cards**: Displays real-time database totals for **Total Properties**, **Available Units**, **Rented Units**, **Registered Tenants**, **Active Leases**, and **Total Revenue Collected ($)**.
- **Dynamic SQL Querying**: Data loaded directly from MySQL database without static or hardcoded values.
- **Sidebar Navigation**: Responsive sidebar navigation for switching between modules.

### 2. 🏠 Property Management Module
- **Comprehensive Fields**: Property ID, Property Name, Address, Type (`APARTMENT`, `HOUSE`, `OFFICE`, `SHOP`), Monthly Rent, Status (`AVAILABLE`, `RENTED`, `MAINTENANCE`), Owner Name.
- **Radio Button Enum Selection**: Implements `JRadioButton` group for categorical `PropertyStatus` selection as required by syllabus guidelines.
- **Interactive JTable**: Click row selection populates input fields instantly for updating or deleting records.
- **Real-Time Search**: Filter properties dynamically by name, address, owner, or status.

### 3. 👥 Tenant Management Module
- **Form Fields**: Tenant ID, Full Name, Phone Number, Email, Address, Identification Number (National ID).
- **Validation**: Strict email regex check, phone number formatting, non-empty fields, and **Unique National ID verification** to prevent duplicate tenant records.

### 4. 📄 Lease Agreement Management Module
- **Relationship Binding**: Connects properties and tenants using dynamic ComboBox selections (`Property Name - ID` and `Tenant Name - ID`).
- **Visual Date Picker**: Integrated `JDateChooser` date picker for selecting **Lease Start Date** and **Lease End Date** without manual date typing.
- **Automatic Status Sync**: Creating an `ACTIVE` lease automatically updates property status to `RENTED` in MySQL.
- **Date Range Validation**: Ensures `End Date > Start Date`, positive monthly rent, and non-negative security deposit.

### 5. 💳 Payment Management Module
- **Lease Selection**: ComboBox selection displaying active leases (`Lease #ID - Property - Tenant`).
- **Visual Payment Date Picker**: Pick transaction dates visually via `JDateChooser`.
- **Payment Method & Status**: Select methods (`CASH`, `BANK_TRANSFER`, `MOBILE_BANKING`) and status (`PAID`, `PENDING`) using **Radio Buttons**.

---

## 🎓 Teacher Requirement Mapping Table

This project strictly satisfies 100% of the university course requirements:

| Teacher Requirement | Implementation Details in Codebase |
| :--- | :--- |
| **Requirement 1 — JDBC** | All database operations use pure JDBC `DriverManager`, `Connection`, `ResultSet`, and `PreparedStatement` across all DAO classes (`PropertyDAO`, `TenantDAO`, `LeaseDAO`, `PaymentDAO`). Zero ORMs (Hibernate/Spring) used. |
| **Requirement 2 — RDBMS** | MySQL database named `property_management` created with normalized tables, primary keys (`AUTO_INCREMENT`), and foreign keys (`ON DELETE CASCADE`). |
| **Requirement 3 — Minimum 3 GUI Forms** | Includes **Main Dashboard** plus **4 Major Forms**: `PropertyForm`, `TenantForm`, `LeaseForm`, and `PaymentForm`. |
| **Requirement 4 — Date Class** | Modern `java.time.LocalDate` model fields (`Lease.java`, `Payment.java`) mapped to/from MySQL `DATE` columns via utility `DateUtil.java`. |
| **Requirement 5 — Date Picker** | Integrated visual `JDateChooser` date pickers for **Lease Start Date**, **Lease End Date**, and **Payment Date**. |
| **Requirement 6 — Enum Class** | Created 5 Java Enums in `src/enums/`: `PropertyType`, `PropertyStatus`, `LeaseStatus`, `PaymentMethod`, `PaymentStatus`. Demonstrated via **Radio Button Groups**. |
| **Requirement 7 — JTable** | Customized non-editable `JTable` on every form loading live records from MySQL. Auto-refreshes on Add/Update/Delete/Search. Clicking a row populates form fields. |
| **Search Functionality** | Parameterized SQL `LIKE` queries in DAOs bound to real-time search bars on all management forms. |
| **Delete Confirmation** | Modal confirmation dialog (`JOptionPane.showConfirmDialog`) asking *"Are you sure you want to delete this record?"* before execution. |
| **Property Status Logic** | Active lease creation automatically syncs property status to `RENTED` in MySQL. |

---

## 🏗️ Project Architecture

```text
property management/
├── assets/
│   ├── Screenshot 2026-08-25 231852.png  # Dashboard Screenshot
│   ├── Screenshot 2026-08-25 231902.png  # Property Management Screenshot
│   ├── Screenshot 2026-08-25 231911.png  # Tenant Directory Screenshot
│   ├── Screenshot 2026-08-25 231920.png  # Lease Agreements Screenshot
│   ├── Screenshot 2026-08-25 231930.png  # Payment Records Screenshot
│   ├── Screenshot 2026-08-25 231939.png  # Add Property Modal Screenshot
│   └── Screenshot 2026-08-25 231954.png  # Create Lease Modal Screenshot
├── lib/
│   ├── mysql-connector-j-8.3.0.jar
│   ├── jcalendar-1.4.jar
│   └── flatlaf-3.5.2.jar
├── public/                               # Web Application Frontend (http://localhost:3000)
│   ├── index.html
│   ├── style.css
│   └── app.js
├── schema.sql                            # MySQL Database Migration & Test Data Script
├── server.js                             # Node.js REST API Server
├── build.bat                             # 1-Click Compilation Script
├── run.bat                               # 1-Click Desktop App Runner Script
├── README.md                             # Project Documentation
└── src/
    ├── Main.java                         # Swing Application Launcher & FlatLaf Theme Config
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

---

## 🗄️ Database Setup Instructions

1. Ensure **MySQL Server** is active (e.g., via XAMPP Control Panel on port `3306`).
2. Open terminal/command prompt or phpMyAdmin.
3. Execute the provided `schema.sql` database script:

   ```bash
   mysql -u root < schema.sql
   ```

---

## 🚀 How to Run the Application

### 🖥️ Option 1: Desktop Application (Java Swing)
- **1-Click Run**: Double-click **`run.bat`** (or run `.\run.bat` in terminal).
- **Manual Compilation & Execution**:
  ```bash
  # Compile
  javac -d bin -cp "lib/*;src" src/enums/*.java src/model/*.java src/util/*.java src/database/*.java src/dao/*.java src/gui/*.java src/Main.java

  # Run
  java -cp "bin;lib/*" Main
  ```

### 🌐 Option 2: Web Application (Browser Dashboard)
- Open terminal and start server:
  ```bash
  npm start
  ```
- Open browser at: **[http://localhost:3000](http://localhost:3000)**

---

## 📄 License
Developed for Academic & Educational Demonstrations. Free to use and customize.
