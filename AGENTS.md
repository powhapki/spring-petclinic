# Repository guide

## What this project is

Spring PetClinic is a Spring Boot 4.2 clinic sample with Spring MVC,
Thymeleaf, and Spring Data JPA. Use a full JDK 17 or newer; Gradle
configures a Java 17 toolchain. The default database is in-memory H2,
initialized from SQL scripts at startup.

## Commands

Run commands from the repository root. Prefer the Maven wrapper unless
requested otherwise; dependencies are resolved by the build tool.

- Run locally with H2: `./mvnw spring-boot:run`
- Focused controller tests: `./mvnw test -Dtest=OwnerControllerTests`
- Focused controller and persistence tests: `./mvnw test -Dtest=OwnerControllerTests,ClinicServiceTests`
- Default suite without Docker-backed tests: `./mvnw test -Dtest='*,!MySqlIntegrationTests,!PostgresIntegrationTests'`
- Full suite, including Docker-backed tests when available: `./mvnw test`
- Validate formatting and nohttp rules: `./mvnw validate`
- Apply Java formatting: `./mvnw spring-javaformat:apply`
- Package the application: `./mvnw package`
- Maven CI build and checks: `./mvnw -B verify`
- Regenerate CSS after SCSS changes: `./mvnw package -P css`
- Gradle alternatives: `./gradlew bootRun`, `./gradlew test`, `./gradlew build`

Maven runs Spring JavaFormat and nohttp validation in the validate phase.
Package and verify commands also run tests. Do not select mysql or
postgres profiles or start Docker unless the task requires them.
The two database-specific test classes manage their own profiles and
skip when Docker is unavailable; use the explicit exclusion above to
keep default verification independent of Docker availability.

## Project layout

Java packages are under `src/main/java/org/springframework/samples/petclinic/`:

- `PetClinicApplication.java`: Spring Boot entry point.
- `model/`: shared entity base classes.
- `owner/`: owners, pets, visits, repositories, validators, and controllers.
- `vet/`: veterinarians, specialties, repository, HTML listing, and GET /vets JSON.
- `system/`: welcome and crash endpoints, caching, and web configuration.

Other important locations:

- `src/main/resources/templates/`: Thymeleaf views.
- `src/main/resources/application*.properties`: application and database profiles.
- `src/main/resources/db/`: database-specific schema and seed scripts.
- `src/main/resources/messages/`: localized messages.
- `src/main/scss/`: CSS source files.
- `src/test/java/`: controller, entity, persistence, and integration tests.
- `src/checkstyle/`: nohttp validation rules.
- `.github/workflows/`: Maven verify, Gradle build, and Kubernetes deployment workflows.

## Conventions

- Match existing Spring MVC, JPA, and test patterns; keep changes scoped.
- For JSON endpoints, follow VetController's GET /vets @ResponseBody
  pattern and VetControllerTests' JSON content-type and jsonPath assertions.
- Preserve existing HTML controllers and templates for API-only tasks.
- Use existing @WebMvcTest, MockMvc, and @MockitoBean patterns for
  controller tests. Follow ClinicServiceTests for @DataJpaTest coverage.
- Add or update tests whenever behavior changes, including regressions.
- Do not add a dependency when the existing stack can do the work.
- Follow .editorconfig and Spring JavaFormat. Review formatter changes
  and keep unrelated files out of the diff.
- Database schemas are maintained in SQL; Hibernate ddl-auto is none.
  Update the relevant database scripts when changing persisted structure.
- Edit SCSS sources rather than generated petclinic.css; regenerate
  using `./mvnw package -P css`. Gradle has no CSS compilation profile.

## Verification

Before completing a code change:

1. Run the focused tests for the changed behavior.
2. Run `./mvnw test -Dtest='*,!MySqlIntegrationTests,!PostgresIntegrationTests'`
   with the default H2 configuration.
3. Fix test or format failures and rerun affected checks. If applying
   formatting, inspect the diff for unrelated edits.
4. For build configuration or packaging changes, also run the relevant
   CI build command. Keep database-backed testing opt-in for local work;
   if Docker must remain unused, pass the same Maven test exclusions to
   package or verify and report that difference from CI.
5. For UI changes, run the app and check the affected flow in a browser.
6. Report commands actually run, results, skipped database tests, and
   any unverified behavior. Never describe unexecuted checks as passing.

## Safety

- Do not commit secrets or credentials.
- Preserve existing user changes and untracked files.
- Do not run destructive Git commands without explicit approval.
- Do not open pull requests against spring-projects/spring-petclinic;
  use the user's personal fork and verify the target before creating a PR.
- If asked to commit, include the Signed-off-by trailer required by README.
- Do not edit generated build outputs in target/ or build/ by hand.
- Do not deploy Kubernetes resources or start database containers unless
  explicitly requested.
