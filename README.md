# ScrapCycle — Ready-to-Run Single Application

ScrapCycle is a single Spring Boot application. The website pages (frontend) and Java backend run together on **one port: 8080**.

## Technology
- Java 17
- Spring Boot 3.4.5
- Thymeleaf (HTML pages)
- MySQL 8
- Spring Data JPA
- BCrypt password hashing

## Requirements
1. JDK 17 or newer
2. IntelliJ IDEA (Community is fine)
3. MySQL Server running locally
4. Internet connection on the first Maven build (to download dependencies)

## Setup (Windows)
1. Extract `ScrapCycle_Ready_To_Run.zip`.
2. Open the extracted `ScrapCycle_Ready_To_Run` folder in IntelliJ IDEA.
3. Wait for Maven dependencies to finish downloading.
4. Open `src/main/resources/application.properties`.
5. Change `spring.datasource.username` and `spring.datasource.password` to your MySQL username/password.
6. Make sure MySQL Server is running. The application creates the `scrapcycle_db` database automatically.
7. Open `ScrapCycleApplication.java` and click the green Run arrow.
8. Open **http://localhost:8080**.

There is no React folder, no npm install, and no separate frontend terminal.

## First admin login
- Email: `admin@scrapcycle.com`
- Password: `Admin@12345`

Change the default admin password after the first login. The first admin is created automatically if that email does not already exist.

## How to create staff accounts
- Public registration creates Customer accounts only.
- Login as Admin.
- Open **Manage users**.
- Change a user's role to COLLECTOR or RECYCLER.
- New users can register as Customer first; Admin assigns their staff role.

## Role features
### Customer
- Register/login
- Book scrap pickup
- View own pickup history and status

### Collector
- View unassigned requested pickups and their own assigned pickups
- Accept a request
- Pick up an accepted request
- Cancel an accepted request
- Complete a picked-up request

### Recycler
- Browse collected pickup materials
- Place a purchase order with quantity and offered total price
- View own purchase orders

### Admin
- Dashboard summary
- View all pickups
- Manage users and assign roles
- Enable/disable accounts
- Add scrap categories

## Important notes
- This is a fresh starter project. It does not import data from your old ScrapCycle database.
- `spring.jpa.hibernate.ddl-auto=update` creates/updates tables; it does not intentionally drop them.
- Keep the database password private. Do not upload real credentials to GitHub.
- Before public deployment, add production-grade security protections, HTTPS, CSRF hardening and managed database credentials.
