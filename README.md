# HRSynergy

**Modern workforce management for the high-performance enterprise.**  
HRSynergy centralizes workforce operations, real-time attendance punching, automated leave governance, and applicant pipeline tracking in one unified interface.

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-SSR-005F0F?style=for-the-badge&logo=thymeleaf&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0%2B-4479A1?style=for-the-badge&logo=mysql&logoColor=white)

---

## Key Features

### Portals & Role-Based Workflows
- **Public Careers & Company Portal**: Landing page, About Us, Contact/Enquiry form, live Job Board (`/jobspage`), and Candidate Registration (`/registration`).
- **Admin Command Center (`/adminlogin`)**:
  - Employee lifecycle management (add, edit, list employees)
  - Attendance monitoring & leave request governance
  - Job posting, editing, and applicant tracking (`AppliedJob` pipeline)
  - Company notices, enquiries, feedback, and complaint review
- **Employee Self-Service (`/login`)**:
  - Real-time attendance clock & daily punch-in / punch-out
  - Leave requests, status tracking, and company events/notices
  - Internal job board, applications, profile management, and feedback/complaints
- **Job Seeker Portal**: Candidate registration, job browsing, and application tracking.

### UI & UX Highlights
- **Light / Dark Mode Toggle**: Instant theme switching in the topbar with `localStorage` persistence and zero layout shift.
- **Keyboard Omni-Search (`⌘K` / `Ctrl+K`)**: Jump directly to modules from anywhere in the dashboard.
- **Live Table Filtering**: Client-side search filtering across employee and attendance tables.
- **Responsive Mobile Drawer**: Off-canvas navigation with backdrop blur for mobile viewports.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Backend** | Java 17+, Spring Boot `4.1.0` (Web MVC, Data JPA) |
| **Security** | `spring-security-crypto` (BCrypt password hashing) & HTTP-only session cookies |
| **Templating** | Thymeleaf (Server-Side Rendering) + modular fragments |
| **Frontend** | Custom CSS Design Tokens, Vanilla JS, Lucide Icons |
| **Database** | MySQL 8.0+ (`mysql-connector-j`) |
| **Build Tool** | Maven / Maven Wrapper (`./mvnw`) |

---

## Quick Start

### 1. Prerequisites
- **JDK 17 or 21+** (`java -version`)
- **MySQL 8.0+** running on port `3306`

### 2. Database Setup
```sql
CREATE DATABASE IF NOT EXISTS hrms_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'hrms_user'@'localhost' IDENTIFIED BY 'hrms@123';
GRANT ALL PRIVILEGES ON hrms_db.* TO 'hrms_user'@'localhost';
FLUSH PRIVILEGES;
```
> You can override the defaults via `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` environment variables.

### 3. Run the Application
```bash
chmod +x ./mvnw
./mvnw spring-boot:run
```
The server starts on **`http://localhost:8383`** by default (override with `SERVER_PORT=8080 ./mvnw spring-boot:run`).

---

## Access URLs & Demo Credentials

On first startup, `DataInitializer` seeds demo accounts and sample data.

| Portal | URL | Credentials |
| :--- | :--- | :--- |
| **Public Landing Page** | http://localhost:8383/ | — |
| **Careers & Job Board** | http://localhost:8383/jobspage | — |
| **Candidate Registration** | http://localhost:8383/registration | — |
| **Admin Command Center** | http://localhost:8383/adminlogin | `admin` / `admin123` |
| **Employee (Senior Dev)** | http://localhost:8383/login | `john.doe@hrsynergy.com` / `emp123` |
| **Employee (UI/UX Designer)** | http://localhost:8383/login | `sarah.connor@hrsynergy.com` / `emp123` |
| **HR Specialist** | http://localhost:8383/login | `hr@hrsynergy.com` / `hr123` |

---

## Project Structure

```text
hrsynergy/
├── src/main/java/com/example/hrms/
│   ├── config/         # DataInitializer (demo seed data)
│   ├── controller/     # MainController, AdminController, UserController, JobseekerController
│   ├── dto/            # Form & request DTOs
│   ├── model/          # JPA entities (User, AdminInfo, Attendance, LeaveRequest, JobInfo, AppliedJob, CompanyNotice, Enquiry, Response)
│   ├── repo/           # Spring Data JPA repositories
│   └── util/           # SecurityUtil
├── src/main/resources/
│   ├── static/         # Design-token CSS & Lucide/main JS
│   ├── templates/      # Thymeleaf pages & fragments (admin, user, jobseeker)
│   └── application.properties
├── HOW_TO_RUN.md
└── pom.xml
```

---

## License

This project is open for learning and portfolio use.
