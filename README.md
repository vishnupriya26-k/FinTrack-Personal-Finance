# FinTrack – Personal Finance Management System

FinTrack is a personal finance management web application developed using Java and Spring Boot. It helps users manage their income, expenses, budgets, and financial activities through a simple and interactive dashboard.

## Features

- **User Authentication** – User registration, login, and logout.
- **Transaction Management** – Add, view, and manage income and expense transactions.
- **Category Management** – Organize transactions into categories.
- **Budget Management** – Set and monitor monthly budgets.
- **Financial Dashboard** – View income, expenses, and financial summaries.
- **Data Visualization** – Interactive charts for income, expenses, and category-wise analytics.
- **CSV Import** – Import bank statement data using CSV files.

## Technologies Used

| Category | Technologies |
|---|---|
| Backend | Java, Spring Boot |
| Frontend | HTML, CSS, JavaScript |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Authentication | BCrypt, Session Management |
| Charts | Chart.js |
| Build Tool | Maven |
| Development Tools | VS Code, XAMPP |

## Project Structure

```text
FinTrack-Personal-Finance/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── Fintrack/
│   │   │       ├── controller/
│   │   │       ├── model/
│   │   │       ├── repository/
│   │   │       └── service/
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       └── application.properties
│   │
├── pom.xml
└── README.md
```

*The structure above is illustrative; adjust it to match your actual source folders.*

## Database Configuration

FinTrack uses MySQL to store user, transaction, category, and budget information.

Create a database:

```sql
CREATE DATABASE fintrack_db;
```

Configure your database connection in `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/fintrack_db
spring.datasource.username=root
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Update the username and password according to your MySQL configuration.

## How to Run the Project

1. Clone the repository:

```bash
git clone https://github.com/vishnupriya26-k/FinTrack-Personal-Finance.git
```

2. Open the project in VS Code or your preferred IDE.

3. Make sure Java 21, Maven, and MySQL are installed.

4. Create the `fintrack_db` database in MySQL.

5. Configure the database credentials in `application.properties`.

6. Run the Spring Boot application:

```bash
mvn spring-boot:run
```

7. Open your browser:

```text
http://localhost:8080
```

## Deployment

The application has been deployed using:

- Render – Application hosting
- TiDB Cloud – Cloud database

**Live Demo:** https://fintrack-personal-finance-eevb.onrender.com

*Note: The live application may experience authentication or other functionality issues while deployment fixes are in progress.*

## Learning Outcomes

- Developed REST APIs using Spring Boot.
- Practiced database connectivity using MySQL and Spring Data JPA.
- Implemented user authentication and session handling.
- Worked with financial data and CRUD operations.
- Integrated interactive charts using Chart.js.
- Gained practical experience with cloud database configuration and deployment.

## Author

**Vishnu Priya**

GitHub: [vishnupriya26-k](https://github.com/vishnupriya26-k)

---

If you find this project useful, feel free to explore the repository!
