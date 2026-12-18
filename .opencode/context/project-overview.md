# AutoJobs — Project Overview

> **Status:** Planning / rough draft. Code, SQL and diagrams below are starting points, not final designs.
> Everything marked ⚠️ is an open question or something to verify before building.

**Tagline:** One platform to find, track and win jobs and internships.

---

## Table of Contents

1. [Problem](#1-problem)
2. [Target Users](#2-target-users)
3. [Features](#3-features)
4. [System Architecture](#4-system-architecture)
5. [Domain Model](#5-domain-model)
6. [Rough Draft: JPA / Hibernate Entities](#6-rough-draft-jpa--hibernate-entities)
7. [Rough Draft: Flyway Migration](#7-rough-draft-flyway-migration)
8. [Key Flows](#8-key-flows)
9. [Tech Stack](#9-tech-stack)
10. [AI Integration](#10-ai-integration)
11. [UI / UX](#11-ui--ux)
12. [Suggested Roadmap](#12-suggested-roadmap)
13. [Risks and Open Questions](#13-risks-and-open-questions)
14. [Useful Links](#14-useful-links)

---

## 1. Problem

Job seekers lose a lot of time on repetitive, low-value work:

- Visiting several job portals and searching on each one separately
- Re-applying the same filters (location, salary, skills) on every portal
- Tracking application deadlines and remembering to follow up
- Tailoring resumes and cover letters for each application
- Applying to roles that don't match their skills or interests
- Answering the same application questions again and again
- Getting no personalised recommendations based on their skills, experience and preferences

The result is wasted effort, frustration and missed opportunities.
**AutoJobs gives job seekers one platform for fast, efficient job search and application management.**

## 2. Target Users

| Persona | Description | Main need |
|---|---|---|
| 🔎 **Everyday job seekers** | People actively looking for employment or internships | Streamline search and tracking |
| 🎓 **Students and recent graduates** | First-time entrants looking for internships or entry-level roles | Discover relevant roles, build a strong resume |
| 🔄 **Career changers** | Professionals moving to a new field or industry | Skill-gap analysis, transferable-skills matching |

## 3. Features

| | Feature | Details | Suggested icon (Lucide) |
|---|---|---|---|
| A | **Search** | Aggregated search across multiple portals with filters (location, salary, skills, job type, experience) | `search` |
| B | **Authentication** | Secure sign-up, login, authorization, personalised experience | `shield-check` |
| C | **Application management** | Track deadlines and follow-ups; manage resumes and cover letters per application | `kanban` |
| D | **Personalised recommendations** | Ranked jobs based on skills, experience and preferences | `sparkles` |
| E | **Automated responses** | Reusable answers to repetitive application questions | `message-square-text` |
| F | **Notifications** | New postings, status updates, deadline reminders | `bell` |
| G | **Analytics** | Application success rates, popular job categories, user engagement | `chart-no-axes-combined` |
| H | **AI features** | Resume optimisation, interview prep, skill assessment, skill-gap analysis, career-path suggestions, job-market trends | `brain-circuit` |

### Feature breakdown by phase

```mermaid
mindmap
  root((AutoJobs))
    Search
      Multi-portal aggregation
      Filters
      Saved searches
    Auth
      Register / Login
      Sessions
      Roles
    Applications
      Pipeline board
      Deadlines
      Resume + cover letter versions
    Recommendations
      Match score
      Preference-based ranking
    Automation
      Answer library
      Autofill suggestions
    Notifications
      In-app
      Email
    Analytics
      Funnel
      Trends
    AI
      Resume optimiser
      Interview prep
      Skill gap
      Career paths
      Market trends
```

## 4. System Architecture

A **modular monolith** is a good fit: one deployable Spring Boot app with clear package boundaries, which can be split later if needed.

```mermaid
flowchart LR
    U[User Browser] -->|HTTPS| W[Spring MVC + Thymeleaf]
    W --> SEC[Spring Security]
    W --> APP[Application Services]

    subgraph Modules
        APP --> SRCH[Search / Aggregation]
        APP --> APPL[Application Tracking]
        APP --> REC[Recommendations]
        APP --> AUTO[Auto-Answers]
        APP --> NOTIF[Notifications]
        APP --> ANA[Analytics]
        APP --> AI[AI Service]
    end

    SRCH -->|APIs / feeds| PORTALS[(Job Portals)]
    AI -->|HTTP| LLM[OpenCode - Big Pickle]
    APP --> DB[(PostgreSQL)]
    APP -.->|cache / sessions - maybe| REDIS[(Redis)]
    NOTIF --> MAIL[SMTP / Email]
    SCHED[Scheduler] --> SRCH
    SCHED --> NOTIF
    FLY[Flyway] -->|migrations at startup| DB
```

### Suggested package layout

```
com.autojobs
├── common/          # config, exceptions, base entities
├── auth/            # users, security, registration
├── profile/         # preferences, skills, resumes, cover letters
├── jobs/            # job listings, portal connectors, search
├── applications/    # application pipeline, events, reminders
├── recommendations/ # matching / scoring
├── answers/         # saved answers / auto-responses
├── notifications/
├── analytics/
└── ai/              # LLM client, prompts, AI features
```

## 5. Domain Model

Your original outline had `USER` and `PREFERENCES`. This expands it to cover every feature above.

```mermaid
erDiagram
    USER ||--o| PREFERENCE : has
    USER ||--o{ RESUME : owns
    USER ||--o{ COVER_LETTER : owns
    USER ||--o{ APPLICATION : submits
    USER ||--o{ SAVED_ANSWER : stores
    USER ||--o{ NOTIFICATION : receives
    USER ||--o{ SAVED_SEARCH : saves
    JOB_LISTING ||--o{ APPLICATION : "applied via"
    APPLICATION ||--o{ APPLICATION_EVENT : logs
    APPLICATION }o--o| RESUME : uses
    APPLICATION }o--o| COVER_LETTER : uses

    USER {
        uuid id PK
        string name
        string email UK
        string password_hash
        timestamp created_at
    }
    PREFERENCE {
        uuid user_id PK_FK
        string location
        int salary_min
        int salary_max
        string_array skills
        string_array job_types
        string_array industries
        string experience_level
    }
    RESUME {
        uuid id PK
        uuid user_id FK
        string label
        text content
        boolean is_default
    }
    COVER_LETTER {
        uuid id PK
        uuid user_id FK
        string label
        text content
    }
    JOB_LISTING {
        uuid id PK
        string source
        string external_id
        string title
        string company
        string location
        string job_type
        string url
        timestamp posted_at
    }
    APPLICATION {
        uuid id PK
        uuid user_id FK
        uuid job_id FK
        string status
        date deadline
        date follow_up_on
    }
    APPLICATION_EVENT {
        uuid id PK
        uuid application_id FK
        string type
        text note
        timestamp occurred_at
    }
    SAVED_ANSWER {
        uuid id PK
        uuid user_id FK
        string question_pattern
        text answer
    }
    NOTIFICATION {
        uuid id PK
        uuid user_id FK
        string type
        string message
        boolean read
    }
    SAVED_SEARCH {
        uuid id PK
        uuid user_id FK
        string name
        jsonb filters
    }
```

### Application status pipeline

```mermaid
stateDiagram-v2
    [*] --> SAVED
    SAVED --> APPLIED
    APPLIED --> SCREENING
    SCREENING --> INTERVIEW
    INTERVIEW --> OFFER
    OFFER --> ACCEPTED
    APPLIED --> REJECTED
    SCREENING --> REJECTED
    INTERVIEW --> REJECTED
    SAVED --> WITHDRAWN
    APPLIED --> WITHDRAWN
    ACCEPTED --> [*]
    REJECTED --> [*]
    WITHDRAWN --> [*]
```

## 6. Rough Draft: JPA / Hibernate Entities

> **Rough draft.** Targets Spring Boot 4 / Hibernate 7 / Jakarta Persistence 3.2 on Java 21. Getters, setters, `equals`/`hashCode` and validation are omitted. Naming, nullability and relationships will change as the design firms up.

```java
// ---------- common ----------
@MappedSuperclass
public abstract class BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;
}

// ---------- auth ----------
@Entity
@Table(name = "users")
public class User extends BaseEntity {
    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;            // BCrypt/Argon2 hash, never the raw password

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Preference preference;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Resume> resumes = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CoverLetter> coverLetters = new ArrayList<>();
}

// ---------- profile ----------
public enum ExperienceLevel { ENTRY, MID, SENIOR }
public enum JobType { FULL_TIME, PART_TIME, INTERNSHIP, CONTRACT, FREELANCE }

@Entity
@Table(name = "preferences")
public class Preference {
    @Id
    private UUID userId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private String location;
    private Integer salaryMin;
    private Integer salaryMax;
    private String salaryCurrency;          // e.g. "INR"

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "text[]")
    private List<String> skills = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "text[]")
    private List<String> industries = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "text[]")
    private List<JobType> jobTypes = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private ExperienceLevel experienceLevel;
}

@Entity
@Table(name = "resumes")
public class Resume extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;

    private String label;                   // "General", "Backend-focused", ...

    @Column(columnDefinition = "text")
    private String content;                 // parsed text / markdown

    private String storagePath;             // original PDF/DOCX if stored (file store TBD)
    private boolean defaultResume;
}

@Entity
@Table(name = "cover_letters")
public class CoverLetter extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;
    private String label;
    @Column(columnDefinition = "text")
    private String content;
}

// ---------- jobs ----------
@Entity
@Table(name = "job_listings",
       uniqueConstraints = @UniqueConstraint(columnNames = {"source", "external_id"}))
public class JobListing extends BaseEntity {
    private String source;                  // portal identifier
    private String externalId;              // id on that portal (dedupe key)
    private String title;
    private String company;
    private String location;

    @Enumerated(EnumType.STRING)
    private JobType jobType;

    private Integer salaryMin;
    private Integer salaryMax;

    @Column(columnDefinition = "text")
    private String description;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "text[]")
    private List<String> requiredSkills = new ArrayList<>();

    private String url;
    private Instant postedAt;
}

// ---------- applications ----------
public enum ApplicationStatus {
    SAVED, APPLIED, SCREENING, INTERVIEW, OFFER, ACCEPTED, REJECTED, WITHDRAWN
}

@Entity
@Table(name = "applications",
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "job_id"}))
public class Application extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private JobListing job;

    @ManyToOne(fetch = FetchType.LAZY)
    private Resume resume;                  // which resume version was used

    @ManyToOne(fetch = FetchType.LAZY)
    private CoverLetter coverLetter;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status = ApplicationStatus.SAVED;

    private LocalDate deadline;
    private LocalDate followUpOn;
    private Instant appliedAt;

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("occurredAt DESC")
    private List<ApplicationEvent> events = new ArrayList<>();
}

@Entity
@Table(name = "application_events")
public class ApplicationEvent extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Application application;
    private String type;                    // STATUS_CHANGE, NOTE, EMAIL_SENT, INTERVIEW_SCHEDULED
    @Column(columnDefinition = "text")
    private String note;
    private Instant occurredAt;
}

// ---------- automation / notifications ----------
@Entity
@Table(name = "saved_answers")
public class SavedAnswer extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;
    private String questionPattern;         // e.g. "notice period", "work authorization"
    @Column(columnDefinition = "text")
    private String answer;
}

@Entity
@Table(name = "notifications")
public class Notification extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;
    private String type;                    // NEW_MATCH, DEADLINE, STATUS_UPDATE
    private String message;
    private boolean read;
}

@Entity
@Table(name = "saved_searches")
public class SavedSearch extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;
    private String name;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> filters;
}
```

## 7. Rough Draft: Flyway Migration

> **Rough draft.** `src/main/resources/db/migration/V1__init.sql`. Should stay in sync with the entities above; consider setting `spring.jpa.hibernate.ddl-auto=validate` so Hibernate checks the schema against Flyway rather than generating it.

```sql
-- V1__init.sql

CREATE TABLE users (
    id            UUID PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    email         VARCHAR(320) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE preferences (
    user_id          UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    location         VARCHAR(255),
    salary_min       INTEGER,
    salary_max       INTEGER,
    salary_currency  VARCHAR(3),
    skills           TEXT[]  NOT NULL DEFAULT '{}',
    industries       TEXT[]  NOT NULL DEFAULT '{}',
    job_types        TEXT[]  NOT NULL DEFAULT '{}',
    experience_level VARCHAR(20),
    CHECK (salary_min IS NULL OR salary_max IS NULL OR salary_min <= salary_max)
);

CREATE TABLE resumes (
    id             UUID PRIMARY KEY,
    user_id        UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    label          VARCHAR(100),
    content        TEXT,
    storage_path   VARCHAR(500),
    default_resume BOOLEAN NOT NULL DEFAULT FALSE,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_resumes_user ON resumes(user_id);

CREATE TABLE cover_letters (
    id         UUID PRIMARY KEY,
    user_id    UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    label      VARCHAR(100),
    content    TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_cover_letters_user ON cover_letters(user_id);

CREATE TABLE job_listings (
    id              UUID PRIMARY KEY,
    source          VARCHAR(50)  NOT NULL,
    external_id     VARCHAR(255) NOT NULL,
    title           VARCHAR(255) NOT NULL,
    company         VARCHAR(255) NOT NULL,
    location        VARCHAR(255),
    job_type        VARCHAR(20),
    salary_min      INTEGER,
    salary_max      INTEGER,
    description     TEXT,
    required_skills TEXT[] NOT NULL DEFAULT '{}',
    url             VARCHAR(1000),
    posted_at       TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (source, external_id)
);
CREATE INDEX idx_jobs_posted_at ON job_listings(posted_at DESC);
CREATE INDEX idx_jobs_skills    ON job_listings USING GIN (required_skills);

CREATE TABLE applications (
    id              UUID PRIMARY KEY,
    user_id         UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    job_id          UUID NOT NULL REFERENCES job_listings(id),
    resume_id       UUID REFERENCES resumes(id) ON DELETE SET NULL,
    cover_letter_id UUID REFERENCES cover_letters(id) ON DELETE SET NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'SAVED',
    deadline        DATE,
    follow_up_on    DATE,
    applied_at      TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (user_id, job_id)
);
CREATE INDEX idx_applications_user_status ON applications(user_id, status);
CREATE INDEX idx_applications_deadline    ON applications(deadline) WHERE deadline IS NOT NULL;

CREATE TABLE application_events (
    id             UUID PRIMARY KEY,
    application_id UUID NOT NULL REFERENCES applications(id) ON DELETE CASCADE,
    type           VARCHAR(50) NOT NULL,
    note           TEXT,
    occurred_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_app_events_app ON application_events(application_id);

CREATE TABLE saved_answers (
    id               UUID PRIMARY KEY,
    user_id          UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    question_pattern VARCHAR(255) NOT NULL,
    answer           TEXT NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE notifications (
    id         UUID PRIMARY KEY,
    user_id    UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type       VARCHAR(30) NOT NULL,
    message    VARCHAR(500) NOT NULL,
    read       BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_notifications_user_unread ON notifications(user_id) WHERE read = FALSE;

CREATE TABLE saved_searches (
    id         UUID PRIMARY KEY,
    user_id    UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name       VARCHAR(100) NOT NULL,
    filters    JSONB NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
```

### Gradle (Kotlin DSL) dependencies — sketch

```kotlin
plugins {
    java
    id("org.springframework.boot") version "4.2.0"       // ⚠️ verify latest version
    id("io.spring.dependency-management") version "1.1.7"
}

java { toolchain { languageVersion = JavaLanguageVersion.of(21) } }

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-flyway")  // Boot 4 uses a dedicated starter
    implementation("org.flywaydb:flyway-database-postgresql")
    implementation("org.thymeleaf.extras:thymeleaf-extras-springsecurity6")
    // implementation("org.springframework.boot:spring-boot-starter-data-redis")  // maybe
    runtimeOnly("org.postgresql:postgresql")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.testcontainers:postgresql")
}
```

## 8. Key Flows

### Search and save

```mermaid
sequenceDiagram
    actor U as User
    participant W as Web (Thymeleaf)
    participant S as SearchService
    participant C as Portal Connectors
    participant DB as PostgreSQL

    U->>W: Search with filters
    W->>S: search(filters)
    S->>DB: Query cached listings
    S->>C: Fetch fresh results (async)
    C-->>S: Normalised listings
    S->>DB: Upsert by (source, external_id)
    S-->>W: Ranked results
    W-->>U: Results page
    U->>W: Save job
    W->>DB: Create Application (SAVED)
```

### AI resume optimisation

```mermaid
sequenceDiagram
    actor U as User
    participant W as Web
    participant AI as AiService
    participant LLM as OpenCode Big Pickle
    participant DB as PostgreSQL

    U->>W: Optimise resume for job X
    W->>DB: Load resume + job description
    W->>AI: optimise(resume, job)
    AI->>LLM: Prompt (structured output)
    LLM-->>AI: Suggestions / tailored draft
    AI-->>W: Diff-style suggestions
    U->>W: Accept changes
    W->>DB: Save as new resume version
```

### Deadline and follow-up reminders

```mermaid
flowchart TD
    A[Scheduled job - daily] --> B{Deadlines or follow-ups due soon?}
    B -- Yes --> C[Create Notification]
    C --> D[Send email]
    B -- No --> E[Done]
    A --> F{New listings match saved search?}
    F -- Yes --> C
    F -- No --> E
```

## 9. Tech Stack

| Layer | Choice | Notes |
|---|---|---|
| Language / runtime | **Java 21** | Virtual threads are useful for I/O-heavy portal fetching |
| Framework | **Spring Boot 4.2.0** | ⚠️ Verify this exact version exists and check the Boot 4 migration notes |
| Build | **Gradle (Kotlin DSL)** | |
| Views | **Thymeleaf** (server-side rendering) | Consider **htmx** for drawers, inline updates and toasts without a SPA |
| Persistence | **Spring Data JPA / Hibernate** | |
| Database | **PostgreSQL** | `text[]`, `jsonb` and GIN indexes suit skills and filters |
| Migrations | **Flyway** | |
| Cache / sessions | **Redis** (maybe) | Not needed for MVP; Spring Session JDBC works with Postgres alone |
| Security | **Spring Security** | BCrypt/Argon2 password hashing, CSRF on by default |
| AI | **OpenCode — Big Pickle** | See section 10 |
| Testing | JUnit 5, **Testcontainers** (Postgres) | |
| Suggested extras | Spring Scheduler (or Quartz), Spring Mail, Micrometer | For reminders, email and metrics |

> The tech stack list in your notes had a trailing empty bullet. That slot could hold the front-end tooling (e.g. htmx + Tailwind CSS).

## 10. AI Integration

**Provider:** OpenCode — Big Pickle (via OpenCode Zen).

Suggested design:

- Wrap it in a single `LlmClient` interface so the model/provider can be swapped without touching feature code.
- One prompt template per feature, kept in versioned resource files.
- Ask for **structured JSON output** and validate it before showing the user.
- Rate-limit per user and log token usage so costs stay visible.
- ⚠️ Check the provider's terms for user-data retention and training. Resumes contain personal data.

| AI feature | Input | Output |
|---|---|---|
| Resume optimisation | Resume + target job description | Rewrite suggestions, missing keywords |
| Interview preparation | Job + resume | Likely questions, model answers, feedback on user answers |
| Skill assessment | Skill + level | Short quiz / scored evaluation |
| Skill-gap analysis | User skills vs. job/role requirements | Gap list + learning suggestions |
| Career-path suggestions | Profile + preferences | Ranked roles and next steps |
| Market trends | Aggregated listing data | Demand by skill, role, location |

## 11. UI / UX

### Principles

- Modern, minimal, developer-focused
- **Dark mode by default**, light mode optional
- Clean typography, generous whitespace, subtle borders and shadows
- References: [Notion](https://www.notion.com), [Linear](https://linear.app), [Raycast](https://www.raycast.com)

### Layout

- **Sidebar + main content**, sidebar collapsible
  - Sidebar: Dashboard, Search, Applications, Recommendations, Answers, AI Tools, Analytics, Settings
  - Sidebar becomes a **drawer** on mobile
- **Main area:** the application pipeline as a Kanban board (columns = status), plus a grid of job cards on Search and Recommendations
- **Job / application details open in a quick-access side drawer** rather than a new page
- Desktop-first, mobile usable

### Colours and icons

> ⚠️ The type/colour table in your original notes (Snippet, Prompt, Command, Note, File, Image, Link) belongs to a different product, so it has been replaced with a jobs-oriented set. The hex values are borrowed from your original palette and are easy to change.

**Application status colours**

| Status | Colour | Icon (Lucide) |
|---|---|---|
| Saved | `#6b7280` gray | `bookmark` |
| Applied | `#3b82f6` blue | `send` |
| Screening | `#8b5cf6` purple | `phone-call` |
| Interview | `#f97316` orange | `calendar-clock` |
| Offer | `#10b981` emerald | `badge-check` |
| Rejected | `#ef4444` red | `circle-x` |
| Withdrawn | `#fde047` yellow | `undo-2` |

**Other icons**

| Use | Icon |
|---|---|
| Job card | `briefcase` |
| Company | `building-2` |
| Location | `map-pin` |
| Salary | `banknote` |
| Deadline | `alarm-clock` |
| Resume | `file-text` |
| Cover letter | `mail` |
| AI actions | `sparkles` |
| Notifications | `bell` |

Icons: [Lucide](https://lucide.dev) — use the icon names above, which can be loaded via the [lucide static/CDN build](https://lucide.dev/guide/packages/lucide-static) for Thymeleaf templates.

### Micro-interactions

- Smooth transitions
- Hover states on cards
- Toast notifications for actions (saved, applied, error)
- Loading skeletons while search results load
- Syntax highlighting is only needed if code blocks appear (e.g. in AI interview prep for technical roles)

### Rough layout sketch

```
┌──────────┬────────────────────────────────────────────┬─────────────┐
│ ▣ Logo   │  Search jobs…                       🔔  👤 │             │
│          ├────────────────────────────────────────────┤  Job drawer │
│ Dashboard│  SAVED     APPLIED    INTERVIEW    OFFER   │  ─────────  │
│ Search   │  ┌──────┐  ┌──────┐   ┌──────┐   ┌──────┐  │  Title      │
│ Apps     │  │ card │  │ card │   │ card │   │ card │  │  Company    │
│ For You  │  └──────┘  └──────┘   └──────┘   └──────┘  │  Details    │
│ Answers  │  ┌──────┐  ┌──────┐                        │  Timeline   │
│ AI Tools │  │ card │  │ card │                        │  [Apply]    │
│ Analytics│  └──────┘  └──────┘                        │             │
└──────────┴────────────────────────────────────────────┴─────────────┘
```

## 12. Suggested Roadmap

```mermaid
gantt
    title AutoJobs — suggested phases
    dateFormat  YYYY-MM-DD
    axisFormat  %b
    section Foundation
    Project setup, Flyway, auth        :a1, 2027-01-04, 14d
    Profile, preferences, resumes      :a2, after a1, 14d
    section Core
    Job listings + 1-2 sources, search :b1, after a2, 21d
    Application tracking board         :b2, after b1, 14d
    section Value-add
    Notifications and reminders        :c1, after b2, 10d
    Recommendations (rule-based)       :c2, after c1, 10d
    section AI
    Resume optimiser + skill gap       :d1, after c2, 14d
    Interview prep, trends, analytics  :d2, after d1, 21d
```

**MVP suggestion:** Auth → Preferences → Search (one or two sources) → Application tracking → Deadline reminders. Everything else layers on top.

## 13. Risks and Open Questions

| Area | Question / risk |
|---|---|
| ⚖️ **Portal data access** | Scraping many job portals often violates their terms of service. Prefer official APIs, partner feeds or aggregator APIs; decide which sources are viable before designing connectors. |
| 🤖 **"Auto" apply** | The name implies automatic applications. Auto-submitting to third-party sites is fragile and often disallowed; "assist and autofill" is safer than "submit for me". |
| 🔐 **Security and privacy** | Resumes contain personal data. Plan hashing, encryption at rest for files, data-deletion, consent for AI processing, and GDPR/India DPDP compliance if relevant. |
| 📁 **File storage** | Where do uploaded resumes live (S3-compatible store vs. DB)? Not decided. |
| 🧮 **Recommendations** | Start rule-based (skill overlap + preference match score) before reaching for ML/embeddings (`pgvector` is an option later). |
| 🧱 **Redis** | Marked "maybe"; add only when there is a measured need. |
| 💰 **Business model** | It's a SaaS but pricing isn't defined (free tier limits, AI usage caps). |
| 🧩 **Version check** | Confirm Spring Boot 4.2.0 availability and the matching Flyway/Thymeleaf starters before pinning. |
| 📊 **Analytics** | Define which metrics matter (response rate, time-to-interview) and whether they are per-user or platform-wide. |

## 14. Useful Links

| Topic | Link |
|---|---|
| Spring Boot | https://spring.io/projects/spring-boot |
| Spring Boot reference docs | https://docs.spring.io/spring-boot/index.html |
| Spring Security | https://spring.io/projects/spring-security |
| Spring Data JPA | https://spring.io/projects/spring-data-jpa |
| Hibernate ORM | https://hibernate.org/orm/ |
| Thymeleaf | https://www.thymeleaf.org |
| htmx | https://htmx.org |
| PostgreSQL | https://www.postgresql.org/docs/ |
| Flyway | https://documentation.red-gate.com/flyway |
| Redis | https://redis.io/docs/ |
| Testcontainers | https://testcontainers.com |
| OpenCode | https://opencode.ai |
| Lucide icons | https://lucide.dev |
| Tailwind CSS | https://tailwindcss.com |
| Mermaid (diagrams) | https://mermaid.js.org |
