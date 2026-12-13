# Vidanage Transport — Vehicle Hire and Rental Management System

A complete JavaFX, MySQL (JDBC), and JasperReports desktop application built using a **4-Layer + Utilities Architecture** (`controller` -> `service` -> `dao` -> `MySQL`).

## Quick Setup Guide

1. **Import the MySQL Database**:
   Run the separate `vidanage_transport.sql` script in MySQL Workbench or CLI:
   ```sql
   SOURCE /path/to/vidanage_transport.sql;
   ```
2. **Verify MySQL Credentials**:
   Check `src/main/java/lk/ijse/vidanage_transport/db/DBConnection.java` (defaults: `localhost:3306/vidanage_transport`, user `root`, password `12345`).
3. **Run the Application**:
   - Open the project as a **Maven Project** in Apache NetBeans or IntelliJ IDEA.
   - Run `lk.ijse.vidanage_transport.AppInitializer` (or `mvn javafx:run`).

## Default Login Credentials
| Role | Username | Password | Access |
|---|---|---|---|
| **OWNER** | `admin` | `admin123` | Full access to all 12 modules, discounts/refunds, reports & backup |
| **EMPLOYEE** | `staff` | `staff123` | Daily operations (view vehicles/drivers/maintenance, customers without deactivate, bookings with owner approval for cancel, issue/return/payments without discounts or refunds) |

> Passwords are stored in MySQL as **SHA-256 hashes**, never plain text.
"# Vidanage_Transport" 
