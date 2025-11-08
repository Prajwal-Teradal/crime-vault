# 🛡️ CrimeVault - Crime Record Management System

A comprehensive web-based Crime Record Management System built with Spring Boot, MySQL, and Thymeleaf. This system helps police departments and law enforcement agencies efficiently manage crime-related data.

## 📋 Features

- **User Authentication**: Secure login and signup with Spring Security
- **Criminal Management**: Add, view, edit, and delete criminal records
- **Victim Management**: Track and manage victim information
- **Police Officer Management**: Maintain police officer details and assignments
- **Crime Case Management**: Create and track crime cases with relationships
- **Court Hearing Management**: Schedule and track court hearings
- **Evidence Management**: Record and manage evidence with automatic case status updates
- **Dashboard**: View statistics and quick access to all modules
- **Responsive Design**: Modern UI with navbar and footer

## 🛠️ Tech Stack

- **Backend**: Spring Boot 3.5.7
- **Security**: Spring Security with BCrypt password encoding
- **Database**: MySQL
- **ORM**: Spring Data JPA / Hibernate
- **Frontend**: Thymeleaf Templates
- **Build Tool**: Maven
- **Java Version**: 21

## 📦 Prerequisites

- Java 21 or higher
- MySQL Server
- Maven (or use Maven Wrapper included)

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/crimevault.git
cd crimevault
```

### 2. Database Setup

1. Start MySQL Server
2. Create the database:
```sql
CREATE DATABASE IF NOT EXISTS crimevault;
```

### 3. Configure Application

1. Copy `src/main/resources/application.properties.example` to `src/main/resources/application.properties`
2. Update the database credentials in `application.properties`:
```properties
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

### 4. Run the Application

**Using Maven Wrapper:**
```bash
# Windows
./mvnw.cmd spring-boot:run

# Linux/Mac
./mvnw spring-boot:run
```

**Or using IDE:**
- Open the project in IntelliJ IDEA or Eclipse
- Run `CrimevaultApplication.java`

### 5. Access the Application

- **Login**: http://localhost:8080/login
- **Signup**: http://localhost:8080/signup
- **Dashboard**: http://localhost:8080/home

## 📁 Project Structure

```
crimevault/
├── src/main/java/com/crimevault/crimevault/
│   ├── controller/      # REST Controllers
│   ├── model/          # Entity Models
│   ├── repository/     # Data Repositories
│   ├── service/         # Business Logic
│   └── SecurityConfig.java
├── src/main/resources/
│   ├── templates/      # Thymeleaf Templates
│   ├── static/css/     # CSS Files
│   └── application.properties
└── pom.xml             # Maven Dependencies
```

## 🗄️ Database Schema

The system includes 6 main entities:

1. **Criminal** - Criminal records with personal details
2. **Victim** - Victim information
3. **PoliceOfficer** - Police officer details
4. **CrimeCase** - Crime case records
5. **CourtHearing** - Court hearing schedules
6. **Evidence** - Evidence records

**Relationships:**
- Many-to-Many: Criminal ↔ CrimeCase, Victim ↔ CrimeCase
- One-to-Many: PoliceOfficer → CrimeCase, CrimeCase → CourtHearing, CrimeCase → Evidence

## 🔐 Security

- Password encryption using BCrypt
- Spring Security for authentication
- Role-based access control (ROLE_USER)
- Secure session management

## 📝 Usage

1. **Sign Up**: Create a new account
2. **Login**: Access the dashboard
3. **Manage Entities**: Use the navbar to navigate to different modules
4. **CRUD Operations**: Add, view, edit, and delete records for all entities

## 🎯 Features in Detail

### Dashboard
- View statistics (total criminals, victims, cases, etc.)
- Quick access cards to all modules
- Pending and resolved case counts

### Case Management
- Link multiple criminals and victims to a case
- Assign police officers to cases
- Track case status (Open, Under Investigation, Evidence Collected, Resolved)

### Evidence Management
- Automatically updates case status to "Evidence Collected" when evidence is added
- Link evidence to specific cases

## 🤝 Contributing

This is a DBMS Mini Project for 4th Semester. Contributions and suggestions are welcome!

## 👤 Developer

**Prajwal**
- Semester: 4th Sem
- Project: DBMS Mini Project

## 📄 License

This project is created for educational purposes.

## 🙏 Acknowledgments

- Spring Boot Framework
- MySQL Database
- Thymeleaf Template Engine

---

**© 2025 CrimeVault. All Rights Reserved.**

