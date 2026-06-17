# Inventory Management System

A console-based Inventory Management System built with **Java**, **JDBC**, and **MySQL**, following a clean layered architecture (Model → DAO → Service → Main). Built as a portfolio project to demonstrate core Java, OOP, JDBC, and database design fundamentals.

## Features

- Add a new product
- View all products
- Search for a product by ID
- Update product information
- Delete a product
- Low stock alert (quantity below 10)
- Calculate total inventory value
- Sort products by price (ascending/descending)

## Tech Stack

- Java 17+
- JDBC (`java.sql`)
- MySQL 8/9
- Maven
- MySQL Connector/J

## Project Architecture

```
src/main/java/com/inventory/
├── model/
│   └── Product.java              # Represents a product (POJO)
├── dao/
│   └── ProductDAO.java           # All JDBC / SQL queries
├── service/
│   └── InventoryService.java     # Business logic & validation
├── util/
│   ├── DatabaseConnection.java   # Manages the JDBC connection
│   └── ProductNotFoundException.java
└── main/
    └── Main.java                 # Console menu / entry point
```

| Layer   | Responsibility                                              |
|---------|---------------------------------------------------------------|
| Model   | Represents a `products` table row as a Java object            |
| DAO     | Executes all SQL via JDBC `PreparedStatement`                  |
| Service | Validates input and applies business rules (e.g., low stock)  |
| Main    | Handles console input/output only                              |

## Database Schema

```sql
CREATE DATABASE IF NOT EXISTS inventory_db;

USE inventory_db;

CREATE TABLE IF NOT EXISTS products (
    product_id     INT AUTO_INCREMENT PRIMARY KEY,
    product_name   VARCHAR(100)  NOT NULL,
    category       VARCHAR(50)   NOT NULL,
    quantity       INT           NOT NULL DEFAULT 0,
    price          DOUBLE        NOT NULL DEFAULT 0.0,
    supplier_name  VARCHAR(100)  NOT NULL
);
```

The full script (with sample data included) is in [`sql/inventory_db.sql`](sql/inventory_db.sql).

## Prerequisites

Before running this project, make sure you have:

- **Java 17 or newer** — check with `java -version`
- **MySQL Server** (8.x or 9.x) — running locally or remotely
- **Maven** — check with `mvn -version`

## Setup & Installation

### 1. Clone the repository

```bash
git clone https://github.com/<your-username>/inventory-management-system.git
cd inventory-management-system
```

### 2. Create the database

Run the SQL script against your MySQL server:

```bash
mysql -u root -p < sql/inventory_db.sql
```

This creates the `inventory_db` database, the `products` table, and inserts 5 sample rows.

### 3. Configure your database credentials

Open `src/main/java/com/inventory/util/DatabaseConnection.java` and update the username/password to match your local MySQL setup:

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/inventory_db";
private static final String DB_USERNAME = "root";
private static final String DB_PASSWORD = "your_mysql_password";
```

> **Note:** For a real public repo, avoid committing your actual password — consider reading it from an environment variable or a local config file excluded via `.gitignore` if you plan to push this with real credentials in history.

### 4. Build and run with Maven

Maven automatically downloads the MySQL Connector/J dependency declared in `pom.xml`, so no manual jar download is needed.

```bash
mvn clean compile exec:java
```

For subsequent runs (no code changes), you only need:

```bash
mvn exec:java
```

If you changed any `.java` file, recompile first:

```bash
mvn compile exec:java
```

### Alternative: compile and run without Maven

If you prefer plain `javac`/`java`:

1. Download `mysql-connector-j-x.x.x.jar` from the [official MySQL site](https://dev.mysql.com/downloads/connector/j/).
2. Compile:
   ```bash
   javac -d out $(find src -name "*.java")
   ```
3. Run (include the driver jar on the classpath):
   ```bash
   # Linux/Mac
   java -cp "out:mysql-connector-j-x.x.x.jar" com.inventory.main.Main

   # Windows
   java -cp "out;mysql-connector-j-x.x.x.jar" com.inventory.main.Main
   ```

### Windows shortcut (optional)

To avoid retyping the Maven command every time, create a file named `run.bat` in the project root with:

```bat
mvn exec:java
pause
```

Then just double-click `run.bat` to launch the app.

## Sample Output

```
=========================================
 INVENTORY MANAGEMENT SYSTEM
=========================================
-----------------------------------------
1. Add Product
2. View All Products
3. Search Product by ID
4. Update Product Information
5. Delete Product
6. Low Stock Alert (Quantity < 10)
7. Calculate Total Inventory Value
8. Sort Products by Price
9. Exit Application
-----------------------------------------
Enter your choice: 2
--- All Products ---
ID    Name                 Category        Quantity   Price      Supplier
---------------------------------------------------------------------------
1     HP Laptop 15s        Electronics     25         45999.00   HP India Pvt Ltd
2     Logitech Mouse M235  Accessories     8          699.00     Logitech Distributors
3     Office Chair Deluxe  Furniture       15         5499.00    Comfort Furnitures
4     A4 Paper Ream        Stationery      5          250.00     Paper World
5     Samsung Monitor 24in Electronics     12         11999.00   Samsung Electronics
```

## Troubleshooting

| Error message                          | Likely cause                                                   |
|------------------------------------------|------------------------------------------------------------------|
| `Communications link failure`            | MySQL server isn't running, or wrong host/port                  |
| `Access denied for user`                  | Wrong username/password in `DatabaseConnection.java`            |
| `Unknown database 'inventory_db'`         | You haven't run the `sql/inventory_db.sql` script yet            |
| `No suitable driver found`                | MySQL Connector/J isn't on the classpath (only an issue without Maven) |
| `'mvn' is not recognized`                 | Maven isn't installed or not added to your system `PATH`         |

## Future Enhancements

- Migrate to Spring Boot with Spring Data JPA
- Expose functionality as a REST API
- Add authentication and role-based access (Spring Security + JWT)
- Containerize with Docker and Docker Compose
- Add connection pooling (HikariCP)
- Add unit tests with JUnit 5 and Mockito

## Author

Manikandan Nadar

## License

This project is open source and available for learning purposes.
