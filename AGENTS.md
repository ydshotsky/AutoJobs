# AutoJobs
AN AI-assisted platform for jobseekers and employers, providing a platform to connect, search, and apply for jobs efficiently.

## Context Files

Read these for full project context:

- `.opencode/context/project-overview.md`: Features, data models, tech stack, UI/UX
- `.opencode/context/coding-standards.md`: Code conventions and patterns
- `.opencode/context/ai-interaction.md`: Workflow and communication guidelines
- `.opencode/context/current-feature.md`: What we are currently working on

These files are loaded automatically as OpenCode instructions via `opencode.json`.
Use literal paths like `.opencode/context/project-overview.md` when asking for them;
`@` file search does not include hidden directories such as `.opencode`.

## Project
- Spring Boot 4.2.0 single-module app (Gradle Kotlin DSL, Java 21), group `com`, root package `com.autojobs`.
- Entrypoint: `src/main/java/com/autojobs/AutoJobsApplication.java`.
- Tests: `src/test/java/com/autojobs/` (JUnit Platform). Current baseline test is `@SpringBootTest` context-load (`AutoJobsApplicationTests`).
- Runtime config: `src/main/resources/application.properties`.

## Commands (Windows)
Use the Gradle wrapper (`gradlew.bat`; wrapper pinned to Gradle 9.9.4 in `gradle/wrapper/gradle-wrapper.properties`).

- Run app: `.\gradlew.bat bootRun`
- Run all tests: `.\gradlew.bat test`
- Run one test class: `.\gradlew.bat test --tests "com.autojobs.AutoJobsApplicationTests"`
- Run one test method: `.\gradlew.bat test --tests "com.autojobs.AutoJobsApplicationTests.contextLoads"`
- Full build (includes tests): `.\gradlew.bat build`

## Notes / gotchas
- Java toolchain is fixed to 21 in `build.gradle.kts`; prefer the wrapper over a system Gradle.
- This is Boot 4.x and uses `spring-boot-starter-webmvc` / `spring-boot-starter-webmvc-test` (not the Boot 3 `spring-boot-starter-web` artifact naming). Follow existing dependencies/APIs.
- Lombok is enabled (compileOnly + annotationProcessor, including test scope).
- No lint/formatter/static-analysis tasks are configured; use `test`/`build` for verification unless you add tooling explicitly.
- `project-overview.md`, `coding-standards.md`, `ai-interactions.md`, and `current-feature.md` are empty placeholders; `HELP.md` is stock Spring Initializr text. Treat `build.gradle.kts`/source as the source of truth.
