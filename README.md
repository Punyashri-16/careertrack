# CareerTrack – Student Placement Preparation Platform

> **Your Journey. Your Skills. Your Career.**

## 1. Project Description
**CareerTrack** is a full-stack Java & Spring Boot web application designed for college students preparing for internships, campus placements, and technical interviews. It provides a private, authenticated workspace where each student can track job applications, monitor skill proficiency, revise curated technical/HR interview questions, practice timed aptitude assessments, and manage multiple versions of their PDF resumes.

## 2. Problem Statement
During placement season, students often scatter their preparation across disconnected spreadsheets, notes, browser bookmarks, PDF folders, and generic quiz sites. This fragmentation makes it difficult to monitor application pipelines, spot skill gaps early, track interview readiness, or retrieve the right tailored resume version on short notice.

## 3. Proposed Solution
CareerTrack unifies the entire placement preparation lifecycle into a single, secure SaaS-style student productivity dashboard backed by a relational MySQL database (with an H2 profile for rapid local evaluation and testing). Every metric on the dashboard—including the Placement Readiness Index and Chart.js visualizations—is computed dynamically from the student's verified database records.

## 4. Main Features
- **Authentication & Profile Management**: Student registration with Bean Validation, duplicate email protection, BCrypt password hashing, Spring Security session management, CSRF protection, and editable academic profile/bio.
- **Personalized Analytics Dashboard**: Live KPI counters, Chart.js visualizations (Job Status Doughnut, Skill Progress Bar, Aptitude Score Trend Line), Placement Readiness Index (0–100%), quick actions, and a recent activity log.
- **Job Application Tracker**: Full CRUD with status badges (`Interested`, `Applied`, `Assessment`, `Interview`, `Selected`, `Rejected`), company/role search, status filtering, date sorting, and pipeline statistics.
- **Skill Development Tracker**: Track skills across 7 categories (`Programming Languages`, `Frameworks`, `Databases`, `Core Computer Science`, `AI and Machine Learning`, `Soft Skills`, `Other`), 0–100% validated progress bars, proficiency levels, and category averages.
- **Interview Preparation Bank**: Database-seeded bank spanning 8 Technical (`Java`, `Python`, `C/C++`, `DSA`, `DBMS`, `OS`, `Computer Networks`, `OOP`) and 4 Non-Technical (`HR`, `Communication`, `Problem Solving`, `Behavioural`) categories with search, collapsible explanations, favorites, and completion tracking.
- **Aptitude Practice Arena**: 40 pre-seeded MCQs across `Quantitative Aptitude`, `Logical Reasoning`, `Verbal Ability`, and `Data Interpretation`, featuring a countdown timer, question navigation palette, backend-only answer grading (answers are never sent to the browser before submission), score history, and detailed explanation review.
- **Resume Manager**: Secure PDF-only uploads (extension, MIME, size, and `%PDF-` magic-byte checks), UUID server filenames stored outside `/static`, path-traversal prevention, multiple labeled versions (`General`, `Java Developer`, `AI/ML`, `Internship`), primary resume selection, and private download/delete.

## 5. Technology Stack
- **Backend**: Java 17, Spring Boot 3.4.3, Spring MVC, Spring Data JPA, Hibernate ORM, Spring Security 6, Bean Validation
- **Frontend**: Thymeleaf, Bootstrap 5.3, Bootstrap Icons, HTML5, CSS3, JavaScript (ES6), Chart.js 4.4
- **Database**: MySQL 8+ (Primary), H2 Database (Local Dev Profile & Automated Tests)
- **Testing & Build**: Maven, JUnit 5, Mockito, Spring Security Test (`MockMvc`)

## 6. System Architecture
CareerTrack follows a clean layered architecture (`Controller -> Service -> Repository -> Database`) with DTO projections and centralized `@ControllerAdvice` exception handling.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the full architecture diagram and package responsibilities.

## 7. Database Design & Entity Relationships
Core persistent entities:
- `User`, `JobApplication`, `Skill`, `InterviewQuestion`, `UserQuestionProgress`, `AptitudeQuestion`, `QuizAttempt`, `Resume`, `ActivityLog`

See [docs/DATABASE_SCHEMA.md](docs/DATABASE_SCHEMA.md) for the Mermaid ER diagram, constraints, and indexes, and [docs/REQUIREMENTS.md](docs/REQUIREMENTS.md) for the requirements matrix.

## 8. Java Concepts Demonstrated
- **Encapsulation**: Private entity/DTO fields with validated state transitions and domain helpers.
- **Inheritance**: `BaseAuditEntity` (`@MappedSuperclass`) inherited by all 9 entities; `BaseUserOwnedService` shared across services; `CareerTrackException` base runtime exception hierarchy.
- **Abstraction & Interfaces**: Dedicated service interfaces (`JobApplicationService`, `SkillService`, `InterviewService`, `AptitudeService`, `ResumeService`, `UserService`, `DashboardService`, `ActivityLogService`) and JPA repository interfaces.
- **Polymorphism**: `@ControllerAdvice` handling `CareerTrackException` subclasses polymorphically via `HttpStatus`; Spring Security `UserDetails` & `UserDetailsService`.
- **Collections & Streams**: `List`, `ArrayList`, `Map`, `HashMap`, `EnumMap`, `LinkedHashMap`, and Stream aggregations for dashboard metrics and category analytics.
- **Exception Handling & Validation**: `@ControllerAdvice` (`GlobalExceptionHandler`), custom domain exceptions, Jakarta Bean Validation, custom `@PasswordMatches` validator, and `PdfFileValidator`.
- **File I/O & NIO Security**: `java.nio.file.Files` / `Path` normalization, `%PDF-` header verification, and `UrlResource` streaming.

## 9. Installation Instructions
### Prerequisites
- **Java Development Kit (JDK) 17** or newer
- **Apache Maven 3.9+**
- **MySQL Server 8.0+** (or use the included `h2` profile for quick local evaluation)

### Clone the Repository
```bash
git clone <your-github-repository-url>
cd career-track
```

## 10. MySQL Setup
1. Create the MySQL database (or let Hibernate create it automatically via `createDatabaseIfNotExist=true`):
   ```sql
   CREATE DATABASE IF NOT EXISTS careertrack CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. Copy `.env.example` to `.env` in the project root and set your local MySQL credentials:
   ```properties
   DB_URL=jdbc:mysql://localhost:3306/careertrack?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   DB_USERNAME=your_mysql_username
   DB_PASSWORD=your_mysql_password
   ```
   > **Security Note**: `.env` is excluded in `.gitignore`. Never commit real database credentials.

## 11. Application Startup Commands
### Run with MySQL (Primary Configuration)
```bash
mvn spring-boot:run
```
### Run with H2 Local File Database (Zero-Setup Dev Mode)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```
Once started, open `http://localhost:8080`.
> **Demonstration Account Instructions**: No user passwords are hardcoded in source code. On the login page, click **Create a student account** (`/register`) to register a student account and immediately explore all modules with pre-seeded interview and aptitude banks.

## 12. Project Folder Structure
```text
├── docs/
│   ├── ARCHITECTURE.md
│   ├── DATABASE_SCHEMA.md
│   └── REQUIREMENTS.md
├── src/
│   ├── main/
│   │   ├── java/com/careertrack/
│   │   │   ├── config/          # SecurityConfig, StorageProperties, DataSeeder
│   │   │   ├── controller/      # MVC controllers for all 9 pages
│   │   │   ├── dto/             # Validated DTOs & view projections
│   │   │   ├── entity/          # JPA entities & enums extending BaseAuditEntity
│   │   │   ├── exception/       # Custom exceptions & GlobalExceptionHandler
│   │   │   ├── repository/      # Spring Data JPA repositories
│   │   │   ├── security/        # CustomUserDetails, UserDetailsService, SecurityUtils
│   │   │   ├── service/         # Service interfaces & service/impl implementations
│   │   │   └── validation/      # @PasswordMatches & PdfFileValidator
│   │   └── resources/
│   │       ├── static/css/      # careertrack.css
│   │       ├── static/js/       # careertrack.js, aptitude-quiz.js
│   │       └── templates/       # Thymeleaf views (auth, dashboard, jobs, skills, interview, aptitude, resumes, profile, error)
│   └── test/
│       └── java/com/careertrack/
│           ├── integration/     # SpringBootTest + MockMvc end-to-end tests
│           ├── service/         # JUnit 5 + Mockito unit tests
│           └── validation/      # File validation tests
├── .env.example
├── .gitignore
├── pom.xml
└── README.md
```

## 13. Testing Instructions
Run the complete JUnit 5 & Mockito automated test suite (uses an isolated in-memory H2 test database):
```bash
mvn test
```

## 14. Screenshots
> Add screenshots after running the application locally:
> - `docs/screenshots/login.png` — Student Login & Registration
> - `docs/screenshots/dashboard.png` — Personalized Placement Dashboard & Charts
> - `docs/screenshots/job-tracker.png` — Job Application Tracker
> - `docs/screenshots/aptitude-quiz.png` — Timed Aptitude Quiz & Results Review

## 15. Future Enhancements
- Email/calendar reminders for upcoming application deadlines and scheduled interviews.
- Exportable placement readiness & application summary PDF reports.
- Custom user-authored interview flashcards and mock coding timer.
- Admin/placement-cell portal for publishing campus drive announcements.

## 16. Team Contributions
| Member | Role | Key Contributions |
|---|---|---|
| **Member 1 (Update Name)** | Backend & Security Lead | Spring Boot architecture, Spring Security + BCrypt authentication, JPA schema, Resume security |
| **Member 2 (Update Name)** | Core Modules & Testing | Job Tracker, Skill Tracker, Aptitude grading engine, JUnit 5 & Mockito test suite |
| **Member 3 (Update Name)** | Frontend & Documentation | Thymeleaf templates, Bootstrap 5 responsive UI, Chart.js visualizations, README & docs |
