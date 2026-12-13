# 05: Complete and un-complete lessons; progress updates

**What to build:** A Student ticks and unticks Lessons and sees Progress update immediately, in the Course detail and in the Course list. This completes the vertical slice: enroll → view lessons → complete a lesson → see updated progress.

**Blocked by:** 04 (View an enrolled course's lessons)

**Status:** ready-for-agent (done)

**Spec:** `../spec.md` (Domain rules; Enrollment rules; API contract; Frontend behaviour; Testing Decisions)

- [ ] `PUT /api/students/{sid}/lessons/{lid}/completion` always returns `completed: true`; `DELETE` always returns `completed: false`; both return `{lessonId, completed, courseId, progress}` with fresh Progress
- [ ] Both are idempotent: repeating either returns success and changes nothing; the unique constraint on Student + Lesson prevents duplicates
- [ ] The service looks up the Lesson's Course and enforces Enrollment: completing or un-completing a Lesson in an unenrolled Course → 409 with a readable `detail`; unknown Student or Lesson → 404
- [ ] Integration test: completing a Lesson in an unenrolled Course returns 409
- [ ] API tests: complete, repeat complete, un-complete, repeat un-complete, Progress after each change (rounding down, 100% only when all done), Students' Progress independent
- [ ] UI: checkbox click sends PUT/DELETE, then updates Progress from the response (no optimistic update); Course list Progress reflects the change
- [ ] On a failed request the checkbox keeps its previous state and the `ProblemDetail` `detail` is shown in a banner
- [ ] Optional: a test that the Course list endpoint uses a fixed number of queries regardless of Course count
