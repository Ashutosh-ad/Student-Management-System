
# Student Management System

![Java](https://img.shields.io/badge/Java-8-orange)
![MySQL](https://img.shields.io/badge/Database-MySQL-blue)
![Maven](https://img.shields.io/badge/Build-Maven-red)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing-green)

## Overview

A desktop-based Student Management System developed using Java Swing, JDBC, and MySQL.

The application provides interfaces for managing student records, course information, student profiles, and login workflows for students and administrators.

## Features

- Student and administrator login interfaces
- Student registration
- Student profile management
- Add, update, and delete student records
- Search and filter student information
- Course registration and management
- Database integration using JDBC
- Interactive desktop GUI
- Date selection using JCalendar

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 8 | Application development |
| Java Swing | Graphical user interface |
| MySQL | Database management |
| JDBC | Database connectivity |
| Maven | Build and dependency management |
| JCalendar | Date selection |

## Project Structure

```text
Student-Management-System/
├── src/
│   └── main/
│       ├── java/
│       │   ├── DataBaseConnector/
│       │   ├── Function/
│       │   ├── UserInterface/
│       │   ├── admin/
│       │   └── main/
│       └── resources/
├── Image/
├── pom.xml
└── README.md
```

## Getting Started

### Prerequisites

- JDK 8
- Apache Maven
- MySQL Server
- Java-compatible IDE

### Clone the Repository

```bash
git clone https://github.com/Ashutosh-ad/Student-Management-System.git
cd Student-Management-System
```

### Database Configuration

Configure a local MySQL database and update the connection settings in the DataBaseConnector package.

The database schema must be configured before running the application.

Do not commit real database credentials.

### Build and Run

```bash
mvn clean compile
mvn exec:java
```

## Development Concepts

- Object-oriented programming
- Java interfaces and implementations
- Event-driven programming
- Database connectivity
- CRUD operations
- SQL prepared statements
- Modular package organization

## Future Improvements

- Secure password hashing
- Parameterized authentication queries
- Environment-based database configuration
- Database initialization scripts
- Improved input validation
- Automated testing
- Migration to Spring Boot REST APIs
- Web-based frontend using React

## Project Status

Academic desktop application with ongoing improvements planned for security, maintainability, and deployment.

## Author

**Ashutosh Dwivedi**

Computer Science and Engineering

[GitHub](https://github.com/Ashutosh-ad) |
[LinkedIn](https://www.linkedin.com/in/ashutoshdwivedi1103/)
