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
| POST | `/api/v1/register` | Register new user |
| POST | `/api/v1/login` | Authenticate user |
| GET | `/api/v1/players` | Get available players |
| POST | `/api/v1/squad` | Save selected squad |
| GET | `/api/v1/squad/{userId}` | Get user's squad |
| DELETE | `/api/v1/squad/{userId}` | Delete user's squad |

## Squad Rules (Server-side Validation)
- Squad size: **4 to 5 players**
- Must include **at least 1 player from each category**:
  - Batter (`BATSMAN`)
  - Wicket Keeper (`WICKET_KEEPER`)
  - All-rounder (`ALL_ROUNDER`)
  - Bowler (`BOWLER`)
- Wicket Keeper (WK): **max 1**
- `captainId` must be one of the selected `playerIds`

## H2 Console

Access the H2 database console at: `http://localhost:8080/h2-console`

- JDBC URL: `jdbc:h2:mem:fantasydb`
- Username: `sa`
- Password: (empty)

## Running Tests

```bash
./gradlew test
```

## Running E2E (Playwright)
The Playwright configuration can start the backend automatically.

To run from the parent repo:
```bash
cd frontend
npm run e2e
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
