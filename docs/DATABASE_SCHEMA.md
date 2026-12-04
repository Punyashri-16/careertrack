# CareerTrack — Database Schema Document

## 1. Overview
CareerTrack uses a normalized relational schema managed via **Hibernate ORM / Spring Data JPA** with **MySQL** as the primary production database and **H2** (`MODE=MySQL`) supported for local evaluation and automated testing.

All persistent entities inherit surrogate primary keys (`id`) and automatic audit timestamps (`created_at`, `updated_at`) from [`BaseAuditEntity`](../src/main/java/com/careertrack/entity/BaseAuditEntity.java).

## 2. Entity-Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ JOB_APPLICATIONS : owns
    USERS ||--o{ SKILLS : tracks
    USERS ||--o{ USER_QUESTION_PROGRESS : records
    INTERVIEW_QUESTIONS ||--o{ USER_QUESTION_PROGRESS : referenced_by
    USERS ||--o{ QUIZ_ATTEMPTS : submits
    USERS ||--o{ RESUMES : uploads
    USERS ||--o{ ACTIVITY_LOGS : generates

    USERS {
        bigint id PK
        varchar full_name
        varchar email UK
        varchar password_hash
        varchar college
        varchar degree_branch
        int graduation_year
        varchar bio
        varchar role
        datetime created_at
        datetime updated_at
    }

    JOB_APPLICATIONS {
        bigint id PK
        bigint user_id FK
        varchar company_name
        varchar job_role
        text job_description
        date application_date
        date application_deadline
        varchar job_type
        varchar status
        date interview_date
        varchar job_url
        text notes
        datetime created_at
        datetime updated_at
    }

    SKILLS {
        bigint id PK
        bigint user_id FK
        varchar name
        varchar category
        varchar proficiency_level
        int progress_percentage
        varchar learning_status
        varchar target_proficiency
        text notes
        datetime created_at
        datetime updated_at
    }

    INTERVIEW_QUESTIONS {
        bigint id PK
        varchar question_text
        varchar category
        varchar difficulty
        text answer
        text explanation
        varchar tags
        datetime created_at
        datetime updated_at
    }

    USER_QUESTION_PROGRESS {
        bigint id PK
        bigint user_id FK
        bigint question_id FK
        boolean favorite
        boolean completed
        text personal_notes
        datetime created_at
        datetime updated_at
    }

    APTITUDE_QUESTIONS {
        bigint id PK
        text question_text
        varchar option_a
        varchar option_b
        varchar option_c
        varchar option_d
        char correct_option
        text explanation
        varchar category
        varchar difficulty
        datetime created_at
        datetime updated_at
    }

    QUIZ_ATTEMPTS {
        bigint id PK
        bigint user_id FK
        varchar category
        int total_questions
        int correct_answers
        double score_percentage
        int time_taken_seconds
        datetime completed_at
        text review_details_json
        datetime created_at
        datetime updated_at
    }

    RESUMES {
        bigint id PK
        bigint user_id FK
        varchar original_filename
        varchar stored_filename UK
        varchar label
        varchar content_type
        bigint file_size
        boolean primary_resume
        datetime uploaded_at
        datetime created_at
        datetime updated_at
    }

    ACTIVITY_LOGS {
        bigint id PK
        bigint user_id FK
        varchar module
        varchar action
        varchar description
        datetime created_at
        datetime updated_at
    }
```

## 3. Constraints, Indexes & Security Notes

- **`users.email`**: `UNIQUE` constraint; normalized to lowercase on persist/update. Passwords are stored strictly as BCrypt hashes (`password_hash`).
- **`user_question_progress`**: Composite unique constraint `uk_user_question (user_id, question_id)` prevents duplicate progress records per student/question pair.
- **`resumes.stored_filename`**: `UNIQUE` UUID-based server filename (`<uuid>.pdf`); physical files reside outside static web roots.
- **`job_applications`**: Indexed on `(user_id, status)` and `(user_id, application_date)` for fast search/filter/sort operations.
- **`skills`**: `progress_percentage` validated between `0` and `100` via Bean Validation and service clamping.
- **`aptitude_questions`**: `correct_option` constrained via pattern `^[ABCD]$`; never transmitted to client DTOs prior to quiz submission.
