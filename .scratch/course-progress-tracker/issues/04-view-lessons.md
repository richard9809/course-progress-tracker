# 04: View an enrolled course's lessons

**What to build:** A Student opens an enrolled Course and sees its Lessons in order, each with its completed state, plus a Progress summary such as "2 of 3 lessons · 66%". Opening a Course they haven't enrolled in is refused with a readable message.

**Blocked by:** 03 (Enroll in a course)

**Status:** ready-for-agent (done)

**Spec:** `../spec.md` (API contract; Enrollment rules; Frontend behaviour)

- [ ] `GET /api/students/{sid}/courses/{cid}` returns the Course with Lessons ordered by position, each with `completed`, plus `progress`
- [ ] Not enrolled → 409 with a readable `detail` (e.g. "Student 1 is not enrolled in course 2"); unknown Student or Course → 404
- [ ] API tests: ordering, `completed` flags, progress values, unenrolled 409, 404, the 0-Lesson Course shows 0% with no Lessons
- [ ] UI: course detail view reachable from an enrolled Course, showing Lessons in order and the Progress summary
- [ ] UI shows the server's `detail` in a banner when the request fails
