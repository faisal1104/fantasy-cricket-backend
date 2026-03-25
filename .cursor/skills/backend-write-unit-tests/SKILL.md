---
name: backend-write-unit-tests
description: Generates JUnit 5 unit tests with Mockito for the fantasy-cricket backend (Spring Boot + Gradle). Use when the user asks for `unit test`, `JUnit`, `Mockito`, or when writing/fixing service/validation logic tests without needing Spring context.
---

# Backend Write Unit Tests

## When to use this skill
Use this skill inside the `backend` module when the user:
- Requests `unit test` / `JUnit 5` / `Mockito`
- Mentions mocking dependencies, repositories, encoders, or validation agents
- Wants to test service/validation logic without booting Spring
- Wants help fixing failing unit tests (wrong assertions, wrong stubbing, wrong exception expectations)

## Unit test workflow (Mockito + JUnit 5)
1. Identify the system under test (SUT): service, validation agent, or similar.
2. Identify dependencies to mock:
   - Repositories (`UserRepository`, `PlayerRepository`, `SquadRepository`)
   - `PasswordEncoder`
   - Any collaborator classes passed into the SUT
3. Create the test class under `backend/src/test/java/...` in the same package.
4. Use:
   - `@ExtendWith(MockitoExtension.class)`
   - `@Mock` for dependencies
   - constructor or in-test creation of the SUT with mocks
5. Follow Arrange / Act / Assert:
   - Arrange DTO inputs and Mockito stubs (`when(...).thenReturn(...)`)
   - Act: call the SUT method
   - Assert: verify returned values or exception types/messages

## Assertions guidance for this backend
- `UserService` throws:
  - `DuplicateUsernameException` (conflict semantics, but unit tests assert the exception type/message)
  - `InvalidCredentialsException` for bad password or missing user
- `SquadValidationAgent` is deterministic; assert both:
  - `valid()` boolean outcome
  - the full `errors` list content when applicable
- `PlayerService` / `SquadService` throw not-found/invalid exceptions from your domain exceptions.

## Running unit tests (Gradle commands)
Include Gradle commands only for unit tests:
- `./gradlew test`
- `./gradlew test --tests "<package>.*<TestClass>"`

## Output format (what to generate)
When asked to write tests, the agent should respond with:
1. A brief test plan (classes + key happy/error cases).
2. Full Java test code for each new/modified test file.
3. Clear assertions tied to the expected behavior of the method under test (exceptions, return values, validation results).

## Examples

### Unit test (service logic + exception)
```java
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
  @Mock UserRepository userRepository;
  @Mock PasswordEncoder passwordEncoder;

  @Test
  void register_shouldThrowDuplicateUsername_whenUsernameExists() {
    when(userRepository.existsByUsernameIgnoreCase("virat")).thenReturn(true);

    UserRegistrationDto dto = new UserRegistrationDto("Virat", "secret");

    assertThatThrownBy(() -> new UserService(userRepository, passwordEncoder).register(dto))
        .isInstanceOf(DuplicateUsernameException.class)
        .hasMessageContaining("Username already taken");
  }
}
```