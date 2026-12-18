# Coding Standards

> Applies to AutoJobs: Spring Boot (Java 21, Gradle Kotlin DSL), Thymeleaf, PostgreSQL + Flyway, Tailwind CSS v4.
> Items marked **CRITICAL** are rules that are easy to get wrong and expensive to fix later.

---

## Java

- Java 21 only. Use modern features where they make code clearer:
  - `record` for DTOs, form objects, API responses and value objects
  - `sealed` interfaces and pattern-matching `switch` for closed sets of variants (e.g. result types)
  - `var` only where the type is obvious from the right-hand side
  - Text blocks for multi-line SQL/JSON/prompts
- Compile with `-Xlint:all` and treat warnings as errors in CI
- **No raw types** and no unchecked casts without a comment explaining why they are safe
- **No `null` returns for collections**: return an empty collection. Use `Optional<T>` for "maybe one" return values from finders and services
- Never use `Optional` for fields, method parameters or entity attributes
- Prefer `final` fields and immutability; make classes final unless designed for inheritance
- Use `Instant` (UTC) for timestamps, `LocalDate` for date-only values (deadlines, follow-ups). Never `java.util.Date`, never `Calendar`
- Use `BigDecimal` (or integer minor units) for money. Never `double`/`float`
- Use enums for closed sets (`ApplicationStatus`, `JobType`); persist with `@Enumerated(EnumType.STRING)`, never ordinal
- Use `UUID` for primary keys exposed outside the service layer; no sequential IDs in URLs
- Do not use Lombok `@Data` on entities (it breaks `equals`/`hashCode` with JPA). If Lombok is adopted at all, limit it to `@Getter`/`@Setter`/`@RequiredArgsConstructor`

## Spring Boot

### General

- Use Spring Boot's auto-configuration where possible; add custom configuration only when there is a reason, and comment on it
- **Constructor injection only.** No `@Autowired` on fields; a single constructor needs no annotation
- Use stereotype annotations precisely: `@Controller`, `@RestController`, `@Service`, `@Repository`, `@Component` (last resort)
- Externalise configuration with type-safe `@ConfigurationProperties` records, not scattered `@Value` strings
- Profiles: `local`, `test`, `prod`. No environment-specific logic in code; use profile config files
- **Secrets never go in the repo.** DB passwords, LLM API keys and mail credentials come from environment variables or a secret manager

### Layering

```
Controller  →  Service  →  Repository
(HTTP, view)   (business   (persistence)
               logic, tx)
```

- Controllers: parse input, call **one** service method, choose the view/response. No business logic, no repositories
- Services: business rules and transaction boundaries. Operate on domain objects; do not know about `HttpServletRequest` or Thymeleaf `Model`
- Repositories: Spring Data interfaces; no business logic. Use derived queries for simple cases and `@Query` (JPQL) for anything non-trivial
- **Never expose JPA entities to views or JSON.** Map to records (view models/DTOs) in the service or a mapper. This avoids lazy-loading surprises and accidental exposure of fields like `passwordHash`

### Transactions

- Use `@Transactional` on **service** methods that need atomicity (write operations spanning multiple repositories/tables)
- Use `@Transactional(readOnly = true)` on read-only service methods
- Do not put `@Transactional` on controllers or repositories
- Do not call a `@Transactional` method from another method in the same class and expect it to apply (self-invocation bypasses the proxy)
- Do not make remote calls (LLM, portals, email) inside a database transaction. Fetch/compute first, then open a short transaction to save

### Validation

- Use `@Valid` (or `@Validated`) on controller form/request objects and Bean Validation annotations on the record components: `@NotBlank`, `@Email`, `@Size`, `@Min`/`@Max`
- Controllers take `BindingResult` immediately after the validated argument and re-render the form on errors
- Services validate **business** rules (e.g. "salary min ≤ max", "cannot apply twice") and throw domain exceptions
- Never trust client-side validation alone

### Security

- Follow the principle of least privilege: deny by default, open only what is needed
- **Always scope data by the authenticated user.** Every query that returns user-owned data (applications, resumes, answers) must filter by `userId`. A user guessing another user's UUID must get a 404
- Passwords: `DelegatingPasswordEncoder` (BCrypt or Argon2). Never log, return or store plaintext
- Keep CSRF protection enabled for all form posts (Thymeleaf adds the token automatically with `th:action`)
- Use method security (`@PreAuthorize`) for role-restricted service methods
- Rate-limit login, registration and AI endpoints
- Do not leak whether an email exists on login/reset failure
- Resumes and cover letters are personal data: never log their content

### Logging

- SLF4J (`private static final Logger log = LoggerFactory.getLogger(...)`)
- Use parameterised messages: `log.info("Saved application {}", id)`, not string concatenation
- Levels: `ERROR` for failures needing attention, `WARN` for recoverable anomalies, `INFO` for business events, `DEBUG` for diagnostics
- Never log passwords, tokens, API keys, resume text or full LLM prompts/responses at `INFO`

### Package structure

Organise **by feature**, then by layer inside the feature:

```
com.autojobs.applications
├── ApplicationController.java
├── ApplicationService.java
├── ApplicationRepository.java
├── Application.java               (entity)
├── ApplicationStatus.java         (enum)
├── dto/
│   ├── ApplicationForm.java       (record)
│   └── ApplicationView.java       (record)
└── ApplicationNotFoundException.java
```

## Thymeleaf

- Templates live in `src/main/resources/templates/`, mirroring the feature structure: `templates/applications/list.html`
- Use **layouts and fragments** (`th:fragment`, `th:replace`) for shared pieces: base layout, sidebar, toasts, form fields, cards. No copy-pasted markup
- Always use Thymeleaf URL syntax: `th:href="@{/applications/{id}(id=${app.id})}"`, never string-built URLs
- Escape by default. Use `th:text`. **`th:utext` is forbidden** unless the content is sanitised server-side and a comment explains why
- Forms: use `th:action` (adds the CSRF token), `th:object` + `th:field`, and show errors with `#fields.hasErrors` / `th:errors`
- Keep logic out of templates: no business rules, no complex expressions, no database-shaped data. Prepare view models in the controller/service
- No inline JavaScript or inline `style` attributes in templates. Use `.js` files in `static/js/` and Tailwind classes
- Pass data to scripts through `data-*` attributes, not by injecting values into `<script>` blocks
- Use `th:if` / `th:unless` for conditionals and `th:each` with status variables (`th:each="app, stat : ${apps}"`) when you need the index
- Use message bundles (`#{key}`) for user-visible strings that repeat, so wording is changed in one place
- Use `sec:authorize` (Thymeleaf Spring Security extras) for showing/hiding UI. This is cosmetic; real enforcement stays server-side
- Optional but encouraged: **htmx** for partial updates (drawers, inline edits, toasts). Return Thymeleaf fragments from dedicated endpoints; keep full-page and fragment endpoints clearly named

## Tailwind CSS v4

**CRITICAL**: We are using Tailwind CSS v4, which uses CSS-based configuration.

- **DO NOT** create `tailwind.config.js` or `tailwind.config.ts` files (those are for v3)
- All theme configuration is done in CSS using the `@theme` directive in the main stylesheet (`src/main/resources/static/css/app.css`)
- Use CSS custom properties for colours, spacing, fonts, etc.
- No JavaScript-based config allowed
- Build the stylesheet with the Tailwind CLI as part of the Gradle build (or a documented npm script); never commit the generated output if the build produces it

Example v4 configuration:

```css
@import "tailwindcss";

@theme {
  --color-primary: oklch(50% 0.2 250);

  /* Application status colours */
  --color-status-saved: #6b7280;
  --color-status-applied: #3b82f6;
  --color-status-screening: #8b5cf6;
  --color-status-interview: #f97316;
  --color-status-offer: #10b981;
  --color-status-rejected: #ef4444;
  --color-status-withdrawn: #fde047;
}
```

- Templates are not scanned automatically in every setup. If classes in `.html` files are missing from the build, check the content/source configuration (`@source`) for `src/main/resources/templates`
- **Dynamic class names are forbidden** (`th:class="'bg-' + ${color} + '-500'"` will not be detected). Map values to complete class strings, e.g. status → `bg-status-applied`, and keep those full strings visible in the source

## Styling

- Tailwind CSS for all styling
- No inline styles
- **Dark mode first**, light mode as an option (toggle persisted per user/browser)
- Design references: Notion, Linear, Raycast: minimal, generous whitespace, subtle borders and shadows
- Icons: [Lucide](https://lucide.dev), one icon set only
- Use semantic design tokens (`--color-surface`, `--color-border`) instead of hard-coded hex values in templates
- Responsive: desktop-first but mobile usable; the sidebar becomes a drawer on small screens
- Accessibility: semantic HTML, labels on every input, visible focus states, sufficient colour contrast, `aria-*` for drawers, dialogs and toasts

## Database

- **PostgreSQL** is the only supported database (including for tests, via Testcontainers; no H2)
- **Flyway owns the schema.** Never rely on Hibernate to create or update tables
  - `spring.jpa.hibernate.ddl-auto=validate` in all environments except throwaway local experiments
- Migrations live in `src/main/resources/db/migration` and are named `V{n}__{snake_case_description}.sql`
- **CRITICAL: never edit a migration that has been applied or merged.** Add a new one. Flyway checksums will fail otherwise
- One logical change per migration; keep them small and reviewable
- Migrations must be backward-compatible with the previous app version where possible (add column → deploy → backfill → add constraint), so deployments can roll back
- Check migration state before committing (`./gradlew flywayInfo`, or confirm the app starts cleanly against a fresh database)
- Production deployments run migrations before the new app version serves traffic
- Naming: tables `snake_case` plural (`job_listings`), columns `snake_case`, FKs `{entity}_id`, indexes `idx_{table}_{columns}`
- Every table has `id`, `created_at`, `updated_at`
- Add constraints in the database (NOT NULL, UNIQUE, CHECK, FK), not only in Java
- Add indexes for foreign keys and for every column used in frequent `WHERE`/`ORDER BY` clauses; use GIN indexes for `text[]`/`jsonb` search

### JPA / Hibernate

- Entities: no-arg constructor (protected), identity-based `equals`/`hashCode` (by id or business key), no Lombok `@Data`
- **All associations are `LAZY`** (`@ManyToOne(fetch = FetchType.LAZY)`); fetch what you need explicitly with `JOIN FETCH` or `@EntityGraph`
- Watch for **N+1 queries**: check the SQL for list pages; enable SQL logging in `local`/`test`
- Use `orphanRemoval`/`cascade` only on true parent-child ownership (Application → ApplicationEvent), never on shared references
- Use pagination (`Pageable`) for any list that can grow: job search, notifications, events
- Prefer projections (records/interfaces) for read-only list queries instead of loading full entities
- Do not use `FetchType.EAGER` as a "fix" for `LazyInitializationException`; fix the query or the mapping instead
- Never enable `spring.jpa.open-in-view`; load what the view needs in the service and pass view models to templates

## Data Fetching and Integrations

- Server-side rendering: controllers call services, services call repositories. Templates only render what they are given
- External calls (job portals, LLM, email) go through **their own client interfaces** (`PortalConnector`, `LlmClient`, `MailSender`), never directly from controllers
- Every external call has: **timeout, retry policy (bounded), and error handling**. Never block a request thread on an unbounded call
- Portal fetching and LLM calls run asynchronously (virtual threads or a task executor) when they can exceed a normal request time
- Respect each portal's terms, rate limits and robots rules. Do not add a connector for a source without confirming how data may be accessed
- Deduplicate imported listings on `(source, external_id)`
- Cache only where measured: introduce Redis for a specific hot path, not by default

## AI Integration

- All LLM access goes through the `LlmClient` interface; no HTTP calls to the provider outside it
- Prompts live in versioned resource files (`src/main/resources/prompts/*.txt`), not as string literals in service code
- Ask for structured output (JSON) and **validate it** against a Java record before using it. Treat model output as untrusted input
- Never put secrets or other users' data in prompts
- Treat resume and job-description text as untrusted: assume it can contain prompt-injection attempts, and never let model output trigger actions (sending, deleting, applying) without explicit user confirmation
- Enforce per-user rate limits and record token usage for cost visibility
- AI features must degrade gracefully: if the provider is down, show a friendly message and keep the rest of the app working

## Error Handling

- Use domain exceptions (`ApplicationNotFoundException`, `DuplicateApplicationException`, `ExternalServiceException`), not generic `RuntimeException`
- Handle exceptions centrally with `@ControllerAdvice` / `@ExceptionHandler`; map them to the right status and view
- Never swallow exceptions (`catch (Exception e) {}`) and never `printStackTrace()`. Log once at the boundary with context, and rethrow or translate
- Never expose stack traces or internal messages to users
- For form flows: return to the form with field errors via `BindingResult`
- For actions (save, delete, change status): redirect (Post/Redirect/Get) with a **flash attribute**, and display it as a toast
- For htmx/JSON endpoints, return a consistent shape:

```java
public record ApiResult<T>(boolean success, T data, String error) {
    public static <T> ApiResult<T> ok(T data)       { return new ApiResult<>(true, data, null); }
    public static <T> ApiResult<T> fail(String msg) { return new ApiResult<>(false, null, msg); }
}
```

- Display user-friendly error messages through toast notifications; keep technical details in logs

## File Organization

```
src/main/java/com/autojobs/
├── AutoJobsApplication.java
├── common/                      config, exceptions, base entity, ControllerAdvice
├── auth/                        users, security config, registration
├── profile/                     preferences, skills, resumes, cover letters
├── jobs/                        listings, search, portal connectors
├── applications/                pipeline, events, reminders
├── recommendations/
├── answers/                     saved answers / auto-responses
├── notifications/
├── analytics/
└── ai/                          LlmClient, prompt loading, AI services

src/main/resources/
├── application.yml
├── application-{local,test,prod}.yml
├── db/migration/                Flyway SQL
├── prompts/                     versioned LLM prompt templates
├── templates/
│   ├── layout/                  base layout, sidebar
│   ├── fragments/               cards, toasts, form fields, drawer
│   └── {feature}/               one folder per feature
└── static/
    ├── css/app.css              Tailwind v4 entry (@import + @theme)
    ├── js/                      small, feature-specific scripts
    └── icons/

src/test/java/                   mirrors main package structure
```

## Naming

- Packages: lowercase, no underscores (`com.autojobs.applications`)
- Classes/records/enums/interfaces: `PascalCase`; no `I` prefix and no `Impl` suffix unless there are multiple implementations
- Methods and variables: `camelCase`; booleans read as questions (`isDefault`, `hasDeadline`)
- Constants: `SCREAMING_SNAKE_CASE`
- Suffix by role: `...Controller`, `...Service`, `...Repository`, `...Form` (input), `...View` (output), `...Properties` (config), `...Exception`
- Test classes: `ClassNameTest` (unit), `ClassNameIT` (integration)
- Thymeleaf templates and fragments: `kebab-case.html`
- URLs: lowercase, plural nouns, kebab-case (`/applications`, `/saved-searches`)
- Database: `snake_case` (see Database)

## Testing

- JUnit 5 + AssertJ + Mockito
- Unit-test services and pure logic (matching/scoring, status transitions, parsing) without Spring
- Integration-test repositories and migrations against **real PostgreSQL via Testcontainers**
- Use `@WebMvcTest` for controllers (with Spring Security test support), `@DataJpaTest` for repositories
- Every migration must be exercised by at least one integration test run (the app starts cleanly against an empty database)
- Test authorisation: a user must not be able to read or change another user's data
- Mock external services (portals, LLM, mail); never call real third-party APIs in tests
- Test names describe behaviour: `rejectsDuplicateApplicationForSameJob()`
- A bug fix comes with a test that fails before the fix

## Git and Review

- Small, focused commits and PRs; one concern each
- Conventional-style commit messages (`feat:`, `fix:`, `refactor:`, `docs:`, `test:`, `chore:`)
- CI must pass before merge: build, tests, formatting/lint checks
- Never commit secrets, `.env` files, local IDE settings or build output

## Code Quality

- No commented-out code unless specified
- No unused imports, variables or methods
- Keep methods under 50 lines when possible; keep classes focused on one responsibility
- Write clear, concise comments for **why**, not what; document complex logic and non-obvious decisions
- Public service methods get Javadoc when behaviour or side effects are not obvious from the name
- Format with a single enforced formatter (Spotless with google-java-format or equivalent) and run it in CI
- No magic numbers or strings: use named constants or configuration
- Prefer clarity over cleverness; if it needs a long comment to explain, simplify it
