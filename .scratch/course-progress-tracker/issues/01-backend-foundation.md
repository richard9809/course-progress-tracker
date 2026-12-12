# 01: Backend foundation (was 01a)

**What to build:** A backend that boots against a real MySQL 8 with the schema and seed data in place, and one working endpoint proving the full stack: the list of Students. A developer can follow the README and have it running locally. The schema is reviewed by the owner before anything builds on it.

**Blocked by:** None (can start immediately)

**Status:** ready-for-human (DDL approved; built and tests passing)

**Spec:** `../spec.md` (Implementation Decisions: schema and seeding, API contract; Testing Decisions: Seam 1)

- [ ] Docker Compose runs MySQL 8 only; backend runs locally against it
- [ ] Spring Boot 3 / Java 21 app boots; Hibernate only validates the schema
- [ ] Flyway V1 creates the tables for Student, Course, Lesson, Enrollment, Lesson Completion with foreign keys and unique constraints on Student + Course (Enrollment) and Student + Lesson (Lesson Completion)
- [ ] Flyway V2 seeds 3 Students and 3 Courses with 4, 5 and 0 Lessons (Lessons have positions)
- [ ] Testcontainers harness runs API tests against real MySQL 8 using the same migrations (no H2)
- [ ] `GET /api/students` returns the seeded Students, with one API test over real HTTP
- [ ] Errors are returned as `ProblemDetail` with a readable `detail` (one handler in place, ready for 404/409 use)
- [ ] README documents how to start the database, run the backend, and run the tests
- [ ] **Human gate:** owner reviews the V1 DDL (FKs, unique constraints) and approves before ticket 02 starts
