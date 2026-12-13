# 02: Course list with progress (was 01b)

**What to build:** A Student picks who they are and sees every Course with whether they're enrolled and their Progress. This is the first end-to-end path through database, API and UI, and it establishes the single place Progress is computed.

**Blocked by:** 01 (Backend foundation, including the owner's DDL review)

**Status:** ready-for-agent (done)

**Spec:** `../spec.md` (Progress source of truth; API contract; Frontend behaviour)

- [ ] One Java Progress function computes the percentage (completed × 100 ÷ total, rounded down; 0 lessons → 0), with a unit test: 0 Lessons, 1 of 3 → 33, all done → 100, none done → 0
- [ ] A single counts-only aggregate (GROUP BY) query returns completed and total Lessons per Course; it never computes a percentage
- [ ] `GET /api/students/{sid}/courses` returns every Course with `enrolled` and `progress` (`{completed, total, percent}`, null when not enrolled), using the Progress function and no per-Course queries
- [ ] Unknown Student → 404 `ProblemDetail`; API tests cover the list (seeded data incl. the 0-Lesson Course) and the 404
- [ ] Vite + React + TypeScript app with typed API client, `/api` dev proxy (no CORS config), student picker (defaults to first Student, held in component state only) and course list
- [ ] Switching Student refreshes the list
