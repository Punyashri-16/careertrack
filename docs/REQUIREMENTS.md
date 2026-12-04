# CareerTrack — Software Requirements Specification

## 1. Functional Requirements

| ID | Module | Requirement | Status |
|---|---|---|---|
| FR-01 | Authentication | Student registration with Bean Validation, password confirmation (`@PasswordMatches`), duplicate email prevention, and BCrypt hashing | Implemented |
| FR-02 | Authentication | Spring Security form login, session management, CSRF protection, and secure logout | Implemented |
| FR-03 | Profile Management | View and update student profile (full name, email, college, degree/branch, graduation year, bio) | Implemented |
| FR-04 | Dashboard | Real-time KPI summary cards, Chart.js visualizations (applications, skills, aptitude), dynamic readiness score, quick actions, and recent activity feed | Implemented |
| FR-05 | Job Tracker | Full CRUD for job applications with search by company/role, filter by status, sort by date, and status summary statistics | Implemented |
| FR-06 | Skill Tracker | Full CRUD for categorized skills, proficiency levels, 0–100% progress tracking, and category breakdown chart | Implemented |
| FR-07 | Interview Prep | Database-backed question bank across 8 technical + 4 non-technical categories with search, collapsible answers, favorites, and completion tracking | Implemented |
| FR-08 | Aptitude Practice | 4 categories (10+ questions each), timed quiz interface with question palette, backend-only answer grading, attempt history, and explanation review | Implemented |
| FR-09 | Resume Manager | PDF upload with MIME/extension/`%PDF-` magic-byte validation, multiple labeled versions, primary resume selection, download, and delete | Implemented |

## 2. Non-Functional Requirements

- **Data Isolation**: Every student-owned query enforces `user_id` ownership at the repository and service layers. Cross-user access fails with HTTP 404 (`ResourceNotFoundException`).
- **Secure File Storage**: Resumes are validated using `PdfFileValidator`, renamed using server-generated UUIDs, checked against path traversal (`Path.normalize().startsWith(root)`), and stored outside `/static`.
- **No Secret Leakage**: Database credentials are externalized via environment variables / `.env` and excluded via `.gitignore`.
- **Responsive Design**: Bootstrap 5 + custom CSS responsive shell supporting desktop, tablet, and mobile viewports.
- **Testability**: Automated JUnit 5 + Mockito unit tests and Spring Boot `MockMvc` integration tests.
