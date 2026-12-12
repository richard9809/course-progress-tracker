# Course Progress Tracker: settled requirements

Source: grilling session. Vocabulary in `/GLOSSARY.md`. Input for `/to-spec`.

## Scope

One vertical slice: enroll → view lessons → complete a lesson → see updated progress.
~4 hours. No auth (student ID supplied). Out of scope: unenrolling, course create/edit, admin UI, registration.

Stack: Java 21 + Spring Boot 3, MySQL 8 (Docker), React + TypeScript (Vite).

## Behaviour

- Every Course is enrollable by every Student. No capacity, prerequisites or status.
- Lessons have a `position`; shown in order; completable in any order.
- Progress = `floor(completed * 100 / total)`; 0 when total is 0. Derived on read, never stored.
- Marking incomplete deletes the Lesson Completion row. No `completed` flag.
- Complete/incomplete are idempotent (200, no-op when already in that state).
- Duplicate enrollment → 409. Unique `(student_id, course_id)` is the real guard (covers races).
- Unique `(student_id, lesson_id)` on Lesson Completion.
- Not enrolled: complete/incomplete a lesson → 409; view course lessons → 409. Completion looks up the lesson's course and enforces enrollment.
- Unknown student/course/lesson ID → 404.

## API (all controllers under `/api`)

| Method | Path | Result |
| --- | --- | --- |
| GET | `/api/students` | list of students |
| GET | `/api/students/{sid}/courses` | all courses: `enrolled`, `progress` (null if not enrolled) |
| POST | `/api/students/{sid}/enrollments` body `{courseId}` | 201; 409 if duplicate |
| GET | `/api/students/{sid}/courses/{cid}` | course + lessons by position, each with `completed`, plus `progress`; 409 if not enrolled |
| PUT | `/api/students/{sid}/lessons/{lid}/completion` | `{lessonId, completed, courseId, progress}` |
| DELETE | `/api/students/{sid}/lessons/{lid}/completion` | same shape |

- `progress` shape: `{completed, total, percent}`.
- Errors: Spring `ProblemDetail` (RFC 9457).
- `GET .../courses` computes progress for all courses with one aggregate (GROUP BY) query. No per-course queries.

## Data and persistence

- Flyway owns schema: `V1__init.sql` (FKs + unique constraints), `V2__seed.sql`.
- Hibernate `ddl-auto=validate`.
- Seed: 3 students; 3 courses with 4, 5 and 0 lessons.
- Spring Data JPA, plain entities. Controller → service → repositories; records as DTOs. No mapper library, no DDD aggregates.

## Frontend

- Vite + React + TS. No router, no state library.
- `api.ts` typed fetch functions; components `StudentPicker`, `CourseList`, `CourseDetail`.
- Vite proxies `/api` to Spring (no CORS config, no rewrites).
- Selected student in component state only; refresh resets to first student.
- No optimistic updates. Checkbox click → PUT/DELETE → update progress from response.
- On a failed completion request: keep previous checkbox state, show the ProblemDetail `detail` in a banner.

## Layout and runtime

- Monorepo: `backend/` (Maven), `frontend/`.
- `docker-compose.yml` runs MySQL 8 only. Backend and frontend run locally.

## Tests

- Unit: progress calculation (0 lessons, rounding down, 100%).
- Integration: real HTTP against MySQL 8 via Testcontainers (no H2), same Flyway migrations. Cases: enroll, duplicate enroll → 409, complete, idempotent complete, un-complete, completing a lesson in an unenrolled course → 409, viewing an unenrolled course → 409.
- Optionally one test asserting the course-list endpoint uses a bounded number of queries.
- No frontend tests beyond an optional smoke test.
