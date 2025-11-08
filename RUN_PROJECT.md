# 🚀 CrimeVault - Project Run Guide

## ✅ Project Status: **READY TO RUN**

All issues have been fixed:

- ✅ Compilation errors fixed
- ✅ All dependencies configured
- ✅ Database configuration ready
- ✅ All templates created
- ✅ Security configuration working

---

## 📋 Prerequisites

### 1. **Java 21** (Required)

- Check if installed: `java -version`
- If not installed, download from: https://www.oracle.com/java/technologies/downloads/#java21

### 2. **MySQL Database** (Required)

- MySQL Server must be running
- Create database: `crimevault`
- Default configuration in `application.properties`:
  - Host: `localhost:3306`
  - Database: `crimevault`
  - Username: `root`
  - Password: `pradal@1514MySQL`

### 3. **Maven Wrapper** (Included)

- Project includes Maven wrapper (`mvnw.cmd` for Windows)
- No need to install Maven separately

---

## 🗄️ Database Setup

### Step 1: Start MySQL Server

Make sure MySQL is running on your system.

### Step 2: Create Database

Open MySQL Command Line or MySQL Workbench and run:

```sql
CREATE DATABASE IF NOT EXISTS crimevault;
```

**Note:** The application will automatically create all tables on first run (thanks to `spring.jpa.hibernate.ddl-auto=update`)

---

## 🏃 How to Run the Project

### **Method 1: Using Maven Wrapper (Recommended)**

#### For Windows:

```bash
./mvnw.cmd spring-boot:run
```

#### For Linux/Mac:

```bash
./mvnw spring-boot:run
```

### **Method 2: Using IDE (IntelliJ IDEA / Eclipse)**

1. **Open Project** in your IDE
2. **Wait for Maven dependencies** to download (first time only)
3. **Locate** `CrimevaultApplication.java` in:
   ```
   src/main/java/com/crimevault/crimevault/CrimevaultApplication.java
   ```
4. **Right-click** → **Run 'CrimevaultApplication'**

### **Method 3: Build JAR and Run**

```bash
# Build the project
./mvnw.cmd clean package

# Run the JAR
java -jar target/crimevault-0.0.1-SNAPSHOT.jar
```

---

## 🌐 Access the Application

Once the application starts, you'll see:

```
Started CrimevaultApplication in X.XXX seconds
```

**Access URLs:**

- **Home/Dashboard:** http://localhost:8080/home
- **Login:** http://localhost:8080/login
- **Signup:** http://localhost:8080/signup

---

## 👤 First Time Setup

### 1. Create Your Account

1. Go to: http://localhost:8080/signup
2. Fill in:
   - Name
   - Email
   - Password
3. Click **Signup**

### 2. Login

1. Go to: http://localhost:8080/login
2. Enter your **email** and **password**
3. Click **Login**

### 3. Start Using

- You'll be redirected to the **Dashboard**
- Explore all 6 entities:
  - **Criminals**
  - **Victims**
  - **Police Officers**
  - **Crime Cases**
  - **Courts**
  - **Evidence**

---

## 🔧 Troubleshooting

### Issue 1: Port 8080 Already in Use

**Solution:** Change port in `application.properties`:

```properties
server.port=8081
```

### Issue 2: Database Connection Error

**Solution:**

1. Check MySQL is running
2. Verify database `crimevault` exists
3. Check username/password in `application.properties`

### Issue 3: Maven Wrapper Not Executable (Linux/Mac)

**Solution:**

```bash
chmod +x mvnw
```

### Issue 4: Java Version Error

**Solution:** Ensure Java 21 is installed and set as JAVA_HOME

---

## 📦 Project Structure

```
crimevault/
├── src/main/java/com/crimevault/crimevault/
│   ├── model/          # Entity classes
│   ├── repository/     # Data repositories
│   ├── service/        # Business logic
│   ├── controller/     # Web controllers
│   └── SecurityConfig.java
├── src/main/resources/
│   ├── templates/      # Thymeleaf templates
│   ├── static/css/     # CSS files
│   └── application.properties
└── pom.xml            # Maven dependencies
```

---

## ✅ Verification Checklist

Before running, ensure:

- [x] Java 21 installed
- [x] MySQL Server running
- [x] Database `crimevault` created
- [x] All files compiled successfully
- [x] No compilation errors

---

## 🎯 Quick Start Commands

```bash
# 1. Navigate to project directory
cd C:\Users\prajw\OneDrive\Desktop\crimevault

# 2. Run the application
./mvnw.cmd spring-boot:run

# 3. Open browser
# Go to: http://localhost:8080/login
```

---

## 📝 Notes

- **First Run:** Tables will be created automatically
- **Data Persistence:** All data is stored in MySQL database
- **Security:** Login required for all pages except signup/login
- **Logout:** Click "Logout" button in navbar

---

## 🆘 Need Help?

If you encounter any issues:

1. Check MySQL is running
2. Verify database exists
3. Check application logs in console
4. Ensure Java 21 is installed

---

**Project is ready to run! 🚀**

