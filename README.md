# 🏦 Monetra – Banking Management System

A web-based Banking Management System developed using Java, Spring Boot, Spring Security, JWT Authentication, MySQL, HTML, CSS, and JavaScript.

Monetra provides secure banking operations with separate access for Administrators and regular Users.

## 🚀 Features

### 👨‍💼 Admin Panel
- Admin login and authentication.
- View employee/user records.
- Add new users.
- Update user details.
- Delete user records.
- Manage user roles.

### 👤 User Panel
- Secure user registration and login.
- Check account balance.
- Deposit money.
- Withdraw money.
- Transfer money between accounts.
- View transaction history.
- Access only their own transaction records.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| Spring Boot | Backend framework |
| Spring Security | Application security |
| JWT | Token-based authentication |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| MySQL | Database |
| HTML | Frontend structure |
| CSS | Frontend styling |
| JavaScript | Frontend functionality |
| Maven | Dependency management |

## 🔐 Security

- JWT-based authentication.
- Role-based authorization (ADMIN and USER).
- Password encryption using BCrypt.
- Protected REST API endpoints.
- Users can access their own banking operations.
- Environment variables used for sensitive configuration.

## 📁 Project Structure

```text
springsecurity_application
│
├── src/main/java
│   └── spring_security.springsecurity_application
│       ├── Config
│       ├── Controller
│       ├── Dto
│       ├── Entity
│       ├── Exception
│       ├── Filters
│       ├── Mapper
│       ├── Repo
│       └── Service
│
├── src/main/resources
│   ├── application.properties
│   └── static
│       ├── css
│       ├── js
│       └── index.html
│
├── src/test
├── pom.xml
└── README.md
```

## ⚙️ Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/DipeshShirodkar/Monetra-Banking-System.git
```

### 2. Open the Project

Open the cloned project in IntelliJ IDEA.

### 3. Create MySQL Database

```sql
CREATE DATABASE student_db;
```

### 4. Configure Environment Variables

Configure the following environment variables before running the application:

```text
DB_URL=jdbc:mysql://localhost:3306/student_db
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_base64_encoded_secret
```

Use a strong, randomly generated Base64-encoded JWT secret. Do not commit real credentials or secrets to GitHub.

### 5. Run the Application

Using IntelliJ IDEA, run:

`SpringsecurityApplication.java`

Or use the Maven wrapper on Windows:

```bash
mvnw.cmd spring-boot:run
```

### 6. Open the Website

```text
http://localhost:8080/
```

## 📸 Screenshots

Screenshots of the Monetra banking website will be added here.

## 👨‍💻 Developer

**Dipesh Shirodkar**

GitHub: [DipeshShirodkar](https://github.com/DipeshShirodkar)

## ⭐ Support

If you find this project useful, consider giving the repository a star!

---

**Monetra – Secure Banking Made Simple.**
