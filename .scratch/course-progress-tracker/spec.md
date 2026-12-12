Status: ready-for-agent

# Course Progress Tracker: spec

## Problem Statement

A Student taking several Courses has no simple way to see how far through each one they are. They can't record which Lessons they have finished, and they can't see an at-a-glance percentage per Course. They want to enroll in a Course, tick off Lessons as they finish them, and see their Progress update straight away.

## Solution

A small web app. A Student (picked from a seeded list, no login) sees all available Courses, enrolls in any of them, opens an enrolled Course to see its Lessons in order, marks Lessons complete or incomplete, and sees their Progress for each enrolled Course as a whole-number percentage. Progress updates immediately after every change.

Delivered as one vertical slice: enroll → view lessons → complete a lesson → see updated progress.

## User Stories

1. As a Student, I want to choose who I am from a list of students, so that I can use the app without signing up or logging in
2. As a Student, I want to see all available Courses, so that I can decide what to take
3. As a Student, I want every Course to be open for me to enroll in, so that I don't need approval or prerequisites
4. As a Student, I want to enroll in a Course with one action, so that it becomes part of my learning
5. As a Student, I want enrolled Courses clearly marked in the Course list, so that I know what I've already joined
6. As a Student, I want the Enroll action hidden for Courses I'm already in, so that I can't enroll twice by accident
7. As a Student, I want a clear error if I somehow enroll twice, so that I understand nothing was duplicated
8. As a Student, I want my Progress shown next to each enrolled Course in the list, so that I can compare my Courses at a glance
9. As a Student, I want to open an enrolled Course and see its Lessons in order, so that I can follow the intended sequence
10. As a Student, I want to complete Lessons in any order, so that I'm not blocked from skipping ahead
11. As a Student, I want to mark a Lesson complete with one click, so that recording progress is effortless
12. As a Student, I want to mark a completed Lesson incomplete again, so that I can correct a mistake
13. As a Student, I want my Progress to update immediately after I mark a Lesson, so that I get instant feedback
14. As a Student, I want Progress shown as "completed of total Lessons" and a percentage, so that I understand what the number means
15. As a Student, I want Progress rounded down to a whole number, so that I only see 100% when every Lesson is truly done
16. As a Student, I want a Course with no Lessons to show 0%, so that I never see a nonsensical or broken value
17. As a Student, I want marking an already-complete Lesson complete to do nothing harmful, so that a double click doesn't break anything
18. As a Student, I want marking an already-incomplete Lesson incomplete to do nothing harmful, so that repeated actions are safe
19. As a Student, I want to be unable to complete Lessons in a Course I haven't enrolled in, so that my Progress only reflects Courses I joined
20. As a Student, I want to be unable to view the Lessons of a Course I haven't enrolled in, so that Lesson access matches my Enrollment
21. As a Student, I want my Progress kept separate from other Students' Progress, so that switching Students shows each one's own data
22. As a Student, I want my Progress to persist across page reloads, so that I don't lose work
23. As a Student, I want to see the server's error message when an action fails, so that I know why it didn't work
24. As a Student, I want the Lesson checkbox to stay as it was when a request fails, so that the screen never shows a state that wasn't saved
25. As a Student, I want a Course's Lessons and Progress to be consistent with each other, so that the percentage always matches the ticked boxes
26. As a developer, I want one Enrollment per Student per Course enforced by the database, so that concurrent requests can't create duplicates
27. As a developer, I want one Lesson Completion per Student per Lesson enforced by the database, so that concurrent requests can't create duplicates
28. As a developer, I want unknown Student, Course or Lesson IDs to return a clear not-found error, so that bad requests are easy to diagnose
29. As a developer, I want seeded Students, Courses and Lessons available on first start, so that the app is demoable immediately
30. As a developer, I want a seeded Course with no Lessons, so that the 0% case is visible in the real UI
31. As a developer, I want the Course list to compute all Progress in a fixed number of queries, so that load time doesn't grow with the number of Courses
32. As a developer, I want the whole stack runnable locally with one database container, so that setup is quick

## Implementation Decisions

**Modules**
- Backend: Spring Boot 3 / Java 21 app with a plain layering of controller → service → repositories. Spring Data JPA with plain entities for Student, Course, Lesson, Enrollment, Lesson Completion. Records as response/request DTOs. No mapper library, no DDD aggregates, no extra patterns.
- Frontend: React + TypeScript (Vite), no router, no state library. One typed API client module and three components: a student picker, a course list, a course detail view.
- Monorepo with separate backend and frontend folders. Docker Compose runs MySQL 8 only; backend and frontend run locally.

**Domain rules** (vocabulary per `GLOSSARY.md`)
- Every Course is enrollable by every Student. No capacity, prerequisites or status.
- Lessons have a position that fixes display order; they may be completed in any order.
- Progress = completed Lessons × 100 ÷ total Lessons, rounded down; 0 when the Course has no Lessons. Derived on read, never stored.
- A Lesson Completion exists only while the Lesson is complete; marking incomplete removes it. No completed flag, no history shown.
- Complete and incomplete are idempotent: repeating either returns success and changes nothing.
- Enrollment is permanent (no unenrolling).

**Enrollment rules**
- Duplicate Enrollment → 409. The unique constraint on Student + Course is the real guard, so a concurrent duplicate also ends in 409.
- Completing/un-completing a Lesson looks up the Lesson's Course and requires the Student to be enrolled in it; otherwise 409.
- Viewing a Course's Lessons requires Enrollment; otherwise 409.
- Unknown Student, Course or Lesson ID → 404.

**API contract** (all controllers under `/api`; errors use Spring `ProblemDetail`)
- `GET /api/students`: list of Students.
- `GET /api/students/{sid}/courses`: every Course with `enrolled` and `progress` (null when not enrolled).
- `POST /api/students/{sid}/enrollments` with body `{courseId}`: 201; 409 on duplicate.
- `GET /api/students/{sid}/courses/{cid}`: Course with Lessons ordered by position, each with `completed`, plus `progress`; 409 if not enrolled.
- `PUT /api/students/{sid}/lessons/{lid}/completion`: always returns `completed: true`. Body `{lessonId, completed, courseId, progress}`.
- `DELETE /api/students/{sid}/lessons/{lid}/completion`: always returns `completed: false`. Same body shape.
- `progress` is `{completed, total, percent}`.
- Complete/incomplete responses carry fresh Progress so the UI needs no second fetch.
- `detail` in every ProblemDetail is a readable sentence the frontend shows as-is in its banner.
- Example 409 (Student 1 completing a Lesson in Course 2 without Enrollment):

```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "Student 1 is not enrolled in course 2",
  "instance": "/api/students/1/lessons/7/completion"
}
```

**Performance and Progress source of truth**
- The Course list gets counts for all Courses with a single aggregate (GROUP BY) query, not one query per Course. The query returns counts only: completed and total Lessons per Course. It never computes a percentage.
- The percentage is always computed by the one Java Progress function (the Seam 2 unit-tested function). No percentage logic in SQL or anywhere else, so there is a single source of truth.

**Schema and seeding**
- Flyway owns the schema: one initial migration (tables, foreign keys, unique constraints on Student + Course and Student + Lesson) and a second seed migration. Hibernate only validates.
- Seed: 3 Students; 3 Courses with 4, 5 and 0 Lessons.

**Frontend behaviour**
- Vite dev server proxies `/api` to the backend; no CORS configuration.
- Selected Student held in component state only; a refresh resets to the first Student.
- No optimistic updates: a checkbox click sends the request, then updates Progress from the response.
- On a failed completion request, the checkbox keeps its previous state and the ProblemDetail message is shown in a banner.

## Testing Decisions

- A good test exercises external behavior only: HTTP in, status code and JSON out, or a pure function's input and output. It never asserts on entities, repositories or internal calls, so internals can be refactored without breaking tests.
- **Seam 1 (primary): the backend HTTP API.** Full-application tests over real HTTP against real MySQL 8 via Testcontainers, running the same Flyway migrations and seed as production. No H2, so MySQL constraint behavior is real. Cases: enroll; duplicate enroll → 409; view lessons; complete; repeat complete is idempotent; un-complete; repeat un-complete is idempotent; completing a Lesson in an unenrolled Course → 409; viewing an unenrolled Course → 409; unknown Student/Course/Lesson → 404; Progress values after each change; the 0-Lesson Course shows 0%; Students' Progress is independent.
- **Seam 2 (small): the Progress calculation** (the single Java function every endpoint uses) as a pure unit test: 0 Lessons, rounding down (1 of 3 → 33), all done → 100, none done → 0.
- Optional: one test that the Course list endpoint uses a fixed number of queries regardless of Course count.
- No frontend tests beyond an optional single smoke test.
- Prior art: none; the repo is empty.

## Out of Scope

- Unenrolling.
- Course or Lesson creation and editing; admin UI.
- Student registration, authentication, authorization.
- Lesson ordering enforcement (sequential gating), prerequisites, capacity, Course status.
- Completion history, timestamps in the UI, certificates, notifications.
- Optimistic UI updates, client-side routing, global state management.
- Frontend test suite, CORS configuration, production deployment, containerizing the apps.

## Further Notes

- Not-enrolled uses 409 rather than 403: with no auth, 403 would be misleading.
- `GET /api/students` returns every Student unfiltered; acceptable for the seeded demo.
- No ADRs recorded: none of the decisions were both hard to reverse and surprising. Testcontainers over H2 is the nearest candidate.
- Settled requirement notes from the grilling session are in `requirements.md` next to this file.
