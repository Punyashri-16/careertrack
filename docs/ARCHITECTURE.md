# CareerTrack — System Architecture

## 1. Layered Architecture

CareerTrack adheres to a strict **4-layer Spring Boot MVC architecture** separating presentation, security, business logic, and persistence:

```mermaid
flowchart TB
    Browser["Student Browser (Bootstrap 5 + Thymeleaf + Chart.js)"]
    SecFilter["Spring Security Filter Chain (BCrypt + Session + CSRF)"]
    Controllers["Web Controllers (Auth, Dashboard, Job, Skill, Interview, Aptitude, Resume, Profile)"]
    Advice["GlobalExceptionHandler (@ControllerAdvice)"]
    Services["Service Interfaces & Implementations (Business Logic + Ownership Checks)"]
    Validators["Validation Layer (@PasswordMatches, PdfFileValidator)"]
    Repos["Spring Data JPA Repositories"]
    DB[("MySQL Primary DB / H2 Dev & Test DB")]
    Disk[("Local File Storage (./uploads/resumes)")]

    Browser -->|HTTP + CSRF| SecFilter
    SecFilter --> Controllers
    Controllers --> Validators
    Controllers --> Services
    Controllers -.->|Domain Exceptions| Advice
    Services --> Repos
    Services --> Disk
    Repos --> DB
```

## 2. Package Organization

- `com.careertrack.config`: `SecurityConfig`, `StorageProperties`, `DataSeeder`
- `com.careertrack.controller`: MVC controllers handling HTTP binding, validation errors, and view routing
- `com.careertrack.service` / `com.careertrack.service.impl`: Service interfaces, `BaseUserOwnedService`, and transactional business logic
- `com.careertrack.repository`: Spring Data JPA interfaces with ownership-scoped queries
- `com.careertrack.entity`: `BaseAuditEntity` (`@MappedSuperclass`), domain entities, and enums
- `com.careertrack.dto`: Request/response projections (e.g., `AptitudeQuestionViewDto` omitting answers before submission)
- `com.careertrack.exception`: `CareerTrackException` hierarchy + `GlobalExceptionHandler`
- `com.careertrack.security`: `CustomUserDetails`, `CustomUserDetailsService`, `SecurityUtils`
- `com.careertrack.validation`: Custom Bean Validation constraints and PDF binary signature validator
