# Course Progress Tracker

Students enroll in courses, mark lessons complete, and see their completion percentage per course.
See `GLOSSARY.md` for the vocabulary and `.scratch/course-progress-tracker/spec.md` for the spec.

## Prerequisites

- Docker (for MySQL 8 and for the tests)
- JDK 21 or newer (the build targets Java 21 and fails fast on older JDKs). SDKMAN users: `sdk env` picks up `.sdkmanrc`
- Maven 3.9+
- Node 20.19+ or 22.12+ (frontend)

## Run the backend

```sh
# 1. Start MySQL 8 (port 3307 on the host)
docker compose up -d --wait

# 2. Start the backend on http://localhost:8080
cd backend
mvn spring-boot:run
```

Flyway creates the schema and seeds 3 students and 3 courses on first start.

Check it works:

```sh
curl http://localhost:8080/api/students
```

## Run the frontend

```sh
cd frontend
npm install
npm run dev   # http://localhost:5173, proxies /api to the backend on :8080
```

Start the database and backend first. Pick a student from the dropdown to see the course list.

Stop and wipe the database (re-seeds on next start):

```sh
docker compose down -v
```

## Run the tests

```sh
cd backend
mvn test
```

Tests start their own throw-away MySQL 8 container via Testcontainers, so Docker must be running. They do not use the
`docker compose` database.
