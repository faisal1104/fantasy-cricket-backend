# Fantasy League Backend

Spring Boot backend for the Mini Fantasy League Application.

## Technology Stack

- Java 25
- Spring Boot 3.5
- Spring Data JPA
- H2 Database (in-memory)
- Gradle

## Prerequisites

- JDK 25
- Gradle 8.x (or use wrapper)

## Running the Application

```bash
./gradlew bootRun
```

The application will start on `http://localhost:8080`

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/register` | Register new user |
| POST | `/api/login` | Authenticate user |
| GET | `/api/players` | Get available players |
| POST | `/api/squad` | Save selected squad |
| GET | `/api/squad/{userId}` | Get user's squad |

## H2 Console

Access the H2 database console at: `http://localhost:8080/h2-console`

- JDBC URL: `jdbc:h2:mem:fantasydb`
- Username: `sa`
- Password: (empty)

## Running Tests

```bash
./gradlew test
```

## Project Structure

```
src/main/java/com/fantasy/league/
├── FantasyLeagueApplication.java
├── controller/
├── service/
├── model/
├── repository/
├── dto/
├── exception/
└── config/
```
