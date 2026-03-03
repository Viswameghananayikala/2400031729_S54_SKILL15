# 🔐 JWT Authentication & Role-Based Authorization — Spring Boot

A corporate portal backend implementing JWT-based secure login and role-based access control (RBAC).

---

## 📁 Project Structure

```
jwt-project/
└── src/main/java/com/jwt/app/
    ├── JwtAuthApplication.java       ← Main entry point
    ├── controller/
    │   ├── AuthController.java       ← /api/auth/register, /api/auth/login
    │   ├── AdminController.java      ← /admin/** (ADMIN only)
    │   └── EmployeeController.java   ← /employee/** (EMPLOYEE only)
    ├── model/
    │   ├── User.java                 ← User entity with role
    │   ├── Employee.java             ← Employee entity
    │   └── AuthDTO.java              ← Request/Response DTOs
    ├── repository/
    │   ├── UserRepository.java
    │   └── EmployeeRepository.java
    ├── service/
    │   └── AuthService.java          ← Register & Login logic
    ├── security/
    │   ├── JwtUtil.java              ← Token generate/validate
    │   ├── JwtAuthFilter.java        ← JWT filter for every request
    │   └── CustomUserDetailsService.java
    └── config/
        ├── SecurityConfig.java       ← Spring Security configuration
        └── DataInitializer.java      ← Seeds default users on startup
```

---

## 🚀 How to Run

### Option A — CMD / PowerShell
```bash
cd jwt-project
mvn spring-boot:run
```

### Option B — Eclipse
1. File → Import → Maven → Existing Maven Projects → select `jwt-project/`
2. Right-click `JwtAuthApplication.java` → Run As → Java Application

Server starts at: **http://localhost:8080**

---

## 👤 Default Users (Auto-created on startup)

| Role     | Username | Password  |
|----------|----------|-----------|
| ADMIN    | admin    | admin123  |
| EMPLOYEE | employee | emp123    |

---

## 🌐 API Endpoints

### Public (No Token Needed)
| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login → get JWT token |

### ADMIN Only (Requires ADMIN JWT token)
| Method | URL | Description |
|--------|-----|-------------|
| POST | `/admin/add` | Add new employee |
| DELETE | `/admin/delete/{id}` | Delete employee |
| GET | `/admin/all` | Get all employees |

### EMPLOYEE Only (Requires EMPLOYEE JWT token)
| Method | URL | Description |
|--------|-----|-------------|
| GET | `/employee/profile` | Get own profile |
| GET | `/employee/all` | View all employees |
| GET | `/employee/view/{id}` | View employee by ID |

---

## 🧪 Postman Testing Guide

### STEP 1 — Login as ADMIN
```
Method: POST
URL:    http://localhost:8080/api/auth/login
Body (JSON):
{
  "username": "admin",
  "password": "admin123"
}
```
**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "username": "admin",
  "role": "ADMIN",
  "message": "Login successful!"
}
```
📋 **Copy the token value**

---

### STEP 2 — Add Employee (ADMIN token required)
```
Method: POST
URL:    http://localhost:8080/admin/add
Headers:
  Key:   Authorization
  Value: Bearer eyJhbGciOiJIUzI1NiJ9...  ← paste your token
Body (JSON):
{
  "name": "Alice Johnson",
  "email": "alice@corp.com",
  "department": "Engineering",
  "designation": "Software Engineer"
}
```
**Expected:** 201 Created with employee data

---

### STEP 3 — Delete Employee (ADMIN token required)
```
Method: DELETE
URL:    http://localhost:8080/admin/delete/1
Headers:
  Authorization: Bearer <admin_token>
```
**Expected:** 200 OK — "Employee with ID 1 deleted successfully."

---

### STEP 4 — Login as EMPLOYEE
```
Method: POST
URL:    http://localhost:8080/api/auth/login
Body:
{
  "username": "employee",
  "password": "emp123"
}
```
Copy the employee token.

---

### STEP 5 — Get Employee Profile (EMPLOYEE token required)
```
Method: GET
URL:    http://localhost:8080/employee/profile
Headers:
  Authorization: Bearer <employee_token>
```
**Expected:**
```json
{
  "username": "employee",
  "role": "EMPLOYEE",
  "message": "Welcome, employee! You are logged in as EMPLOYEE."
}
```

---

### STEP 6 — Test Invalid Access (403 Forbidden)

#### Try accessing /admin with EMPLOYEE token:
```
Method: POST
URL:    http://localhost:8080/admin/add
Headers:
  Authorization: Bearer <employee_token>
```
**Expected:** 403 Forbidden ✅ (EMPLOYEE cannot access ADMIN endpoints)

#### Try accessing /employee with ADMIN token:
```
Method: GET
URL:    http://localhost:8080/employee/profile
Headers:
  Authorization: Bearer <admin_token>
```
**Expected:** 403 Forbidden ✅ (ADMIN cannot access EMPLOYEE endpoints)

#### Try without any token:
```
Method: GET
URL:    http://localhost:8080/employee/profile
(No Authorization header)
```
**Expected:** 401 Unauthorized ✅

#### Try with invalid/expired token:
```
Headers:
  Authorization: Bearer invalidtokenhere123
```
**Expected:** 401 Unauthorized ✅

---

## 📤 Push to GitHub

```bash
cd jwt-project
git init
git add .
git commit -m "Initial commit: JWT Auth with RBAC - Spring Boot"
git remote add origin https://github.com/YourUsername/jwt-auth-backend.git
git branch -M main
git push -u origin main
```

---

## ⚙️ How JWT Works in This Project

```
1. User sends POST /api/auth/login with credentials
2. Server validates credentials using Spring Security
3. Server generates JWT token containing username + role
4. Client stores the token
5. Client sends token in every request: Authorization: Bearer <token>
6. JwtAuthFilter intercepts every request
7. Filter extracts and validates the token
8. Spring Security grants/denies access based on role
```

---

## 🗄️ Database
- Default: H2 in-memory (no setup needed, resets on restart)
- H2 Console: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:jwtdb`
  - Username: `sa` | Password: *(empty)*
- To use MySQL: uncomment MySQL config in `application.properties`
