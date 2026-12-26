# TalentBridge — Job Portal & Recruitment Platform

**Project ID:** JV-BN-003  
**Student Code:** DAS-BN-003  
**Stack:** Java 21, Spring Boot 3.4.2, Spring Security, Spring Data JPA / Hibernate, MySQL 8, Thymeleaf, Bootstrap 5, jQuery

---

## 1. Overview

TalentBridge is a full-stack recruitment platform supporting three distinct roles (**Job Seeker**, **Employer**, and **Admin**) with role-specific dashboards, backend-enforced authorization, resume & logo uploads, job search and filters, application status tracking, job alerts, and email notifications.

---

## 2. Project Structure

```text
Job-Portal-Platform/
├── database.sql                                # Exact MySQL 8 InnoDB schema (7 tables)
├── pom.xml                                     # Maven dependencies & Spring Boot 3.4.2 parent
├── README.md                                   # Documentation & setup guide
└── src/
    ├── main/
    │   ├── java/com/jobportal/
    │   │   ├── JobPortalApplication.java
    │   │   ├── config/                         # SecurityConfig, AsyncAndSchedulingConfig, DataInitializer, ScheduledTasks
    │   │   ├── controller/                     # HomeAndAuthController, PublicJobController, JobSeekerController, EmployerController, AdminController, FileController
    │   │   ├── dto/                            # Validated form & filter DTOs
    │   │   ├── entity/                         # 7 JPA entities + 6 enums
    │   │   ├── exception/                      # Custom exceptions + GlobalExceptionHandler
    │   │   ├── repository/                     # 7 Spring Data JPA repositories
    │   │   ├── security/                       # CustomUserDetails, CustomUserDetailsService, RoleBasedAuthenticationSuccessHandler, SecurityUtils
    │   │   ├── service/                        # Service interfaces
    │   │   ├── service/impl/                   # Service implementations
    │   │   └── util/                           # FileUploadUtil
    │   └── resources/
    │       ├── application.properties
    │       ├── static/css/style.css
    │       ├── static/js/app.js
    │       └── templates/                      # fragments/, auth/, jobs/, seeker/, employer/, admin/, error/
    └── test/java/com/jobportal/                # Unit & Spring Security MockMvc tests
```

---

## 3. Database Schema

The database `jobportal_db` uses MySQL 8 (InnoDB) with these 7 tables defined in [database.sql](database.sql):
1. `users`
2. `job_seeker_profiles`
3. `employer_profiles`
4. `jobs`
5. `applications` (with `UNIQUE (job_id, job_seeker_id)`)
6. `job_alerts`
7. `saved_jobs` (with `UNIQUE (user_id, job_id)`)

---

## 4. Environment Variables & Setup

Configure the required environment variables before starting the application:

| Variable | Description | Default |
|---|---|---|
| `DB_USERNAME` | MySQL 8 username | *(required)* |
| `DB_PASSWORD` | MySQL 8 password | *(required)* |
| `DB_URL` | JDBC URL | `jdbc:mysql://localhost:3306/jobportal_db?...` |
| `SERVER_PORT` | HTTP server port | `8080` |
| `UPLOAD_DIR` | Directory for resumes/logos | `uploads` |
| `ADMIN_USERNAME` | Initial admin username | `admin` |
| `ADMIN_EMAIL` | Initial admin email | `admin@jobportal.com` |
| `ADMIN_PASSWORD` | Initial admin password | `Admin@123` |
| `MAIL_USERNAME` | Optional SMTP username | *(empty = logs emails)* |
| `MAIL_PASSWORD` | Optional SMTP password | *(empty)* |

### Running Locally

1. Create/verify the database schema:
   ```sql
   SOURCE database.sql;
   ```
2. Set environment variables (`DB_USERNAME`, `DB_PASSWORD`, and optionally `ADMIN_PASSWORD`).
3. Run the application:
   ```bash
   mvn spring-boot:run
   ```
4. Open `http://localhost:8080` in your browser.

---

## 5. Role Capabilities & Security

- **Public Registration (`/register`)**: Allows registering as `JOB_SEEKER` or `EMPLOYER` only. Public `ADMIN` registration is blocked on the backend.
- **Job Seeker (`/seeker/**`)**: Profile & resume upload (PDF/DOC/DOCX <= 5MB), job search/save/apply, application status tracking, and daily/weekly job alerts.
- **Employer (`/employer/**`)**: Company profile & logo upload, post/edit/close/delete own jobs, review applicants, update status (`PENDING`, `REVIEWED`, `SHORTLISTED`, `REJECTED`, `HIRED`), search candidates, and view company analytics.
- **Admin (`/admin/**`)**: Initialized securely via `DataInitializer` if no admin exists. Manage users (activate/deactivate), verify employers, moderate/remove jobs, monitor applications, and view platform analytics.
