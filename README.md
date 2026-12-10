# Smart Parking & Vehicle Tracking System — Web Version

## Stack
- Java 21
- Spring Boot 3.5.6
- Spring Web
- Spring JDBC
- MySQL
- HTML
- CSS
- JavaScript

## Setup

1. Start MySQL.
2. Run `database/parking.sql` in MySQL Workbench.
3. Open `src/main/resources/application.properties`.
4. Replace `YOUR_MYSQL_PASSWORD` with your local MySQL root password.
5. Open terminal in the project root.
6. Run:

```bash
mvn clean spring-boot:run
```

7. Open:

`http://localhost:8080`

## Features
- Dashboard statistics
- Vehicle registration
- Automatic slot allocation
- Live parking status
- Available slots
- Vehicle search
- Vehicle exit and parking bill
- Parked vehicle list
- Parking history

## Architecture

Browser → REST Controller → Service → Repository/JDBC → MySQL

Do not commit a real database password to GitHub.
