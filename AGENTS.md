# Repository guide

## What this project is

Spring PetClinic is a Spring Boot 4.2 sample clinic app with a Thymeleaf UI and JPA. Packages are model, owner, system, and vet. Java 17 is required.

## Commands

- Run locally (H2): ./mvnw spring-boot:run
- Run all tests (Maven): ./mvnw test
- Run all tests (Gradle): ./gradlew test
- Focused tests: ./mvnw test -Dtest=OwnerControllerTests
- Format checking runs on the Maven validate phase via spring-javaformat.

Prefer Maven unless the task says otherwise. Do not use the mysql or postgres profiles unless the task requires them; those need Docker.

## Project layout

- src/main/java/.../owner/ — owners, pets, visits, validators, MVC controllers
- src/main/java/.../vet/ — veterinarians; GET /vets is the existing JSON endpoint
- src/main/java/.../system/ — welcome, cache, crash endpoint
- src/main/resources/templates/ — Thymeleaf views
- src/main/resources/db/h2|mysql|postgres/ — schema and seed data
- Tests live under src/test/java as *Tests.java

## Conventions

- Match existing Spring MVC, JPA, and test style.
- When adding JSON APIs, copy VetController and VetControllerTests.
- Do not add a dependency if the current stack can do the work.
- Keep HTML controllers working if the task is API-only.
- Add or update tests when changing behavior.

## Verification

Before calling work finished:

1. Run the focused test class for the files you changed.
2. Run ./mvnw test.
3. If format validation fails, follow the existing Spring JavaFormat style and rerun.

## Safety

- Do not commit secrets or credentials.
- Do not open a pull request against spring-projects/spring-petclinic. Use the personal fork.
- Do not run destructive git commands without explicit approval.