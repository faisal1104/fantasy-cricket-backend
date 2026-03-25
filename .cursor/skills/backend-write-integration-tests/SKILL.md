---
name: backend-write-integration-tests
description: Generates Spring Boot integration tests using JUnit 5 and MockMvc for the fantasy-cricket backend (H2 + seeded data). Use when the user asks for `integration test`, `MockMvc`, or `@SpringBootTest`, or when validating REST endpoint behavior and JSON responses end-to-end.
---

# Backend Write Integration Tests

## When to use this skill
Use this skill inside the `backend` module when the user:
- Requests `integration test` or end-to-end verification
- Mentions `@SpringBootTest`, `@AutoConfigureMockMvc`, `MockMvc`, `MockMvcRequestBuilders`, or `jsonPath`
- Wants to validate REST endpoints and error handling end-to-end
- Wants help fixing failing integration tests (status codes, JSON shape, request validation)

## Integration test workflow (Spring Boot + MockMvc)
1. Use the controller endpoints as the source of truth:
   - Controllers return `ApiResponse<T>` (JSON has top-level `data`)
   - Errors are formatted by `GlobalExceptionHandler` into `AppError`
2. Recommended setup:
   - `@SpringBootTest`
   - `@AutoConfigureMockMvc`
   - `@Autowired MockMvc mockMvc`
3. Assertions to match your `GlobalExceptionHandler`:
   - Validation (`MethodArgumentNotValidException`) -> HTTP `400`
   - `DuplicateUsernameException` -> HTTP `409`
   - `InvalidCredentialsException` -> HTTP `401`
   - `PlayerNotFoundException` -> HTTP `404`
   - `SquadInvalidException` -> HTTP `400`
   - `SquadNotFoundException` -> HTTP `404`
4. For validation errors:
   - `AppError.code` must match HTTP status
   - `AppError.message` is constructed from field errors joined with `"; "`
5. Seeded data:
   - Your H2 config is in `backend/src/main/resources/application.yml`
   - `DataInitializer` seeds players on startup; avoid brittle assumptions about list ordering

## Running integration tests (commands)
This skill does not include run commands. Integration tests still run under Gradle test execution.

## Output format (what to generate)
When asked to write tests, the agent should respond with:
1. A brief test plan (endpoints + happy path + key error paths).
2. Full Java test code for each new/modified test file (correct package + imports).
3. JSON assertions using `jsonPath` aligned with:
   - `ApiResponse.data`
   - `AppError.code` / `AppError.message` / `AppError.path`

## Examples

### Integration test (controller + status + JSON error)
```java
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerIntegrationTest {
  @Autowired private MockMvc mockMvc;

  @Test
  void register_shouldReturn400_whenUsernameMissing() throws Exception {
    // Missing @NotBlank username -> MethodArgumentNotValidException -> GlobalExceptionHandler -> 400
    mockMvc.perform(
            post("/api/v1/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"password\":\"secret\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value(400))
        .andExpect(jsonPath("$.message", containsString("username")));
  }
}
```

