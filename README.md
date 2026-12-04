# AlumniConnect — Java-Based Alumni and Student Networking Platform

AlumniConnect is a full-stack Java desktop networking platform connecting university students, alumni, and administrators. It features a programmatic **JavaFX** desktop client communicating over **REST APIs** with a **Spring Boot** backend backed by **MySQL** via **Spring Data JPA / Hibernate**, secured with **Spring Security**, **BCrypt** password hashing, and **JWT** authentication.

---

## 1. Architecture & Modules

```
JavaFX Desktop Application (alumniconnect-client)
        │
        │  REST APIs (JSON + Bearer JWT via java.net.http.HttpClient)
        ▼
Spring Boot Backend (alumniconnect-server)
        │
        │  Spring Data JPA / Hibernate ORM
        ▼
MySQL 8 Database (alumniconnect_db)
```

### Multi-Module Structure

```
alumniconnect/
├── pom.xml                       # Parent Maven POM (Java 21, Spring Boot 3.3.5, JavaFX 21.0.5)
├── .env.example                  # Sample environment variables (never commit real secrets)
├── database/
│   └── schema.sql                # Complete MySQL DDL script for alumniconnect_db (15 tables)
├── alumniconnect-server/         # Spring Boot REST API backend
│   └── src/main/java/com/alumniconnect/
│       ├── config/               # SecurityConfig, DataInitializer
│       ├── controller/           # REST endpoints (Auth, Profile, Networking, Jobs, Posts, Messages, Discussions, Notifications, Reports, Admin, Files, Health)
│       ├── dto/                  # Request/Response DTOs with Bean Validation
│       ├── entity/               # JPA entities & enums mapped to MySQL tables
│       ├── exception/            # GlobalExceptionHandler & custom HTTP exceptions
│       ├── repository/           # Spring Data JPA repositories & JPQL queries
│       ├── security/             # JWT provider, filter, UserPrincipal, TokenRevocationService
│       ├── service/              # Transactional business logic
│       └── validation/           # Custom Bean Validation (@PasswordMatches)
└── alumniconnect-client/         # JavaFX programmatic desktop UI (no FXML)
    └── src/main/java/com/alumniconnect/client/
        ├── app/                  # Launcher, AlumniConnectApp, AppSession, AppShellView, ScreenManager
        ├── component/            # AvatarView, BadgeFactory, NavigationSidebar, ProfileModal, ReportDialog, StatCard
        ├── controller/           # Client-side auth controller
        ├── model/                # Client DTOs
        ├── service/              # ApiClient & domain REST API services
        ├── util/                 # AsyncRunner, AlertUtils, ApiException
        └── view/                 # All 15 JavaFX screens (Welcome, Login, Register, Dashboards, Profile, Directory, Connections, Jobs, Feed, Messaging, Forum, Notifications, Admin Management)
```

---

## 2. Technology Stack

- **Language:** Java 21
- **Desktop UI:** JavaFX 21.0.5 (programmatic Java classes + CSS styling)
- **Backend Framework:** Spring Boot 3.3.5 (Web, Data JPA, Security, Validation)
- **ORM & Driver:** Hibernate + MySQL Connector/J (`com.mysql:mysql-connector-j`)
- **Security:** Spring Security, BCrypt (`BCryptPasswordEncoder`), stateless JWT (`jjwt 0.12.6`) with token revocation on logout
- **Database:** MySQL 8.0 (`alumniconnect_db`)
- **Build Tool:** Apache Maven 3.9+
- **Testing:** JUnit 5, Spring Boot Test (`MockMvc`), Spring Security Test, H2 (for isolated test profile)

---

## 3. MySQL Database Setup

1. Ensure **MySQL Server 8.0** is running on `localhost:3306`.
2. Initialize the database schema using [database/schema.sql](database/schema.sql):

```powershell
mysql -u root -p < database/schema.sql
```

> **Note:** Spring Boot is also configured with `createDatabaseIfNotExist=true` and `spring.jpa.hibernate.ddl-auto=update`, so running `schema.sql` establishes the full normalized schema, indexes, foreign keys, and unique constraints up front.

### Database Tables (`alumniconnect_db`)

| # | Table | Purpose |
|---|-------|---------|
| 1 | `users` | Accounts, roles (`STUDENT`, `ALUMNI`, `ADMIN`), BCrypt `password_hash`, `account_status`, `alumni_verification_status` |
| 2 | `student_profiles` | Student-specific profile fields (academic year, course, technical & career interests, bio, skills, avatar) |
| 3 | `alumni_profiles` | Alumni employment, company, designation, industry, LinkedIn URL, mentorship availability & topics |
| 4 | `connection_requests` | Pending/accepted/rejected networking requests between members |
| 5 | `connections` | Accepted connections using canonical pair ordering (`user_one_id < user_two_id`) to prevent duplicates |
| 6 | `job_postings` | Job & internship postings with status (`ACTIVE`, `CLOSED`, `EXPIRED`), deadline, skills, contact info |
| 7 | `job_applications` | Student expressions of interest (`uk_job_applicant` prevents duplicate applications) |
| 8 | `posts` | Professional updates feed (`JOB_ANNOUNCEMENT`, `CAREER_ACHIEVEMENT`, `MENTORSHIP`, etc.) |
| 9 | `post_likes` | Post likes with unique `(post_id, user_id)` constraint |
| 10 | `post_comments` | Comments on professional updates |
| 11 | `messages` | Persistent private messages with read status & timestamps |
| 12 | `discussions` | Community discussion topics across 6 categories |
| 13 | `discussion_replies` | Threaded replies to discussion topics |
| 14 | `notifications` | User alerts for connection requests, messages, job applications, likes, comments, replies, verification, moderation |
| 15 | `reports` | Content and account moderation reports reviewed by admins |

---

## 4. Environment Configuration

Copy `.env.example` or set environment variables in your terminal / IDE run configuration before starting the backend (passwords are never hardcoded in source files):

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/alumniconnect_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "<your-mysql-password>"
$env:JWT_SECRET = "<at-least-32-character-random-secret>"
$env:SERVER_PORT = "8080"

# Optional: seed initial demo accounts when the users table is empty
$env:APP_SEED_ENABLED = "true"
$env:SEED_DEFAULT_PASSWORD = "<choose-a-demo-password>"
```

---

## 5. Building & Running

### Build & Run All Tests

```powershell
mvn clean test
```

### Start the Spring Boot Backend (`alumniconnect-server`)

```powershell
mvn -pl alumniconnect-server spring-boot:run
```

Verify the server is running:
```
GET http://localhost:8080/api/health  ->  {"status":"UP","service":"alumniconnect-server"}
```

### Start the JavaFX Desktop Client (`alumniconnect-client`)

Open a second terminal (while the server is running) and run:

```powershell
mvn -pl alumniconnect-client javafx:run
```

> **IDE Support (IntelliJ IDEA / Eclipse):** Import the root `pom.xml` as a Maven project using **Java 21**. Run `com.alumniconnect.AlumniConnectServerApplication` for the backend and `com.alumniconnect.client.app.Launcher` (or `javafx:run`) for the desktop client.

---

## 6. Sample Test Accounts (Optional Seeding)

When `APP_SEED_ENABLED=true` and `SEED_DEFAULT_PASSWORD` is set on an empty database, `DataInitializer` creates these sample accounts (each using your configured `SEED_DEFAULT_PASSWORD` hashed with BCrypt):

| Role | Email | Verification Status |
|------|-------|---------------------|
| **ADMIN** | `admin@alumniconnect.edu` | `NOT_APPLICABLE` |
| **ALUMNI** | `ananya.verma@alumni.edu` | `VERIFIED` |
| **ALUMNI** | `vikram.nair@alumni.edu` | `PENDING` |
| **STUDENT** | `aarav.patel@student.edu` | `NOT_APPLICABLE` |
