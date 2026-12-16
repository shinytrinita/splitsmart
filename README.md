# SplitSmart – Expense Splitting and Management System

**Share Smarter. Settle Faster.**

SplitSmart is a Java-based expense splitting and management application designed to make sharing expenses among friends and groups easier. It provides both a **console-based application** and a **web-based application** to record expenses, calculate individual shares, track balances, and manage settlements.

## Project Overview

Managing shared expenses manually can lead to calculation errors and confusion about who owes whom. SplitSmart simplifies this process by automating expense splitting and balance calculations.

Users can create accounts, manage friends and groups, record shared expenses, view balances, and settle outstanding amounts.

## Key Features

- User registration and login
- Friend management
- Group creation and management
- Personal and group expense management
- Multiple expense splitting methods:
  - Equal split
  - Exact amount split
  - Percentage-based split
  - Share-based split
- Multiple payers
- Expense editing and deletion
- Automatic balance calculation
- Debt simplification
- Partial and full settlements
- Expense analytics and reports
- Admin functionality

## Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java |
| Backend | Java, Spring Boot |
| Frontend | HTML, CSS, JavaScript |
| Template Engine | Thymeleaf |
| Database | MySQL |
| Database Connectivity | JDBC |
| Build Tool | Maven |

## Data Structures and Algorithms

SplitSmart uses programming concepts and algorithms to simplify expense management:

- Expense splitting calculations
- Balance calculation
- Searching and iteration
- Debt simplification
- Greedy matching concepts for reducing transactions

## Project Architecture

The application follows a layered structure:

1. **Presentation Layer:** Console menus and web controllers.
2. **Service Layer:** Handles authentication, expenses, groups, balances, and settlements.
3. **Repository Layer:** Performs database operations using JDBC.
4. **Database Layer:** MySQL stores application data.

## Project Structure

```text
splitsmart/
│
├── src/
│   ├── main/
│   │   ├── java/com/splitsmart/
│   │   │   ├── algorithm/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── enums/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   ├── ui/
│   │   │   ├── util/
│   │   │   ├── App.java
│   │   │   └── WebApplication.java
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── application.properties
│   │
│   └── test/
│
├── pom.xml
└── README.md
```

## Requirements

- Java JDK 21 or later
- Apache Maven
- MySQL Server
- Visual Studio Code or another Java IDE

## Database Configuration

1. Start your MySQL server.
2. Create the database named `splitsmart`.
3. Configure your database connection details.
4. Set your MySQL password using the `DB_PASSWORD` environment variable.

For Windows PowerShell:

```powershell
$env:DB_PASSWORD = Read-Host "Enter MySQL password"
```

Ensure the required database tables are created before running the application.

## Running the Application

Clone the repository:

```bash
git clone https://github.com/shinytrinita/splitsmart.git
```

Move into the project directory:

```bash
cd splitsmart
```

### Running the Web Application

```bash
mvn spring-boot:run
```

Open your browser and visit:

```text
http://localhost:8080/
```

### Running the Console Application

Open `src/main/java/com/splitsmart/App.java` in your Java IDE and run the `main()` method.

## Purpose of the Project

The main objective of SplitSmart is to simplify shared financial activities by reducing manual calculations, improving transparency, and helping users manage expenses and settlements efficiently.

---

**Project Name:** SplitSmart  
**Category:** Expense Splitting and Management System  
**Repository:** GitHub  
**Developed using:** Java, Spring Boot, MySQL and Maven
