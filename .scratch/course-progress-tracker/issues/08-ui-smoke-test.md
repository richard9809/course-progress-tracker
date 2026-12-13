# 08: Committed browser smoke test for the vertical slice

**What to build:** An automated browser test that walks the whole vertical slice (pick a student, enroll, open the course, tick and untick lessons, see progress update) and the failure paths, runs against the throwaway stack, and is committed to the repo. Today the UI is only verified by one-off scripts that disappear after each session, and the frontend has no automated check.

**Blocked by:** 07 (Verify-stack and hook)

**Status:** ready-for-agent

**Not in scope:** broad frontend unit tests or component tests; this is one end-to-end smoke test. It is a deliberate exception to the spec's "no frontend tests beyond an optional smoke test" only in being committed rather than optional.

- [ ] One command runs the browser test against a stack started by `scripts/verify-stack` (it never targets the default ports)
- [ ] Happy path: fresh student sees all courses with Enroll buttons; enrolling shows "0 of N lessons · 0%"; opening the course lists lessons in order; ticking lessons updates the summary to the percentages from the API (rounding down); unticking lowers it; going Back and reloading shows the same progress
- [ ] 0-lesson course shows 0% and an empty-lessons message
- [ ] Switching student shows that student's own enrollments and progress
- [ ] Failure paths: a failed completion request leaves the checkbox as it was and shows the server's message in the banner; opening a course the student is no longer enrolled in shows the server's 409 message and the list corrects itself
- [ ] Stale-response behaviour: a slow detail response never reopens a closed view or replaces a newer one; a slow response for a previous student never overwrites the current student's list
- [ ] The test sets up its own data through the UI or API and never writes to a database it did not create
- [ ] The README documents the command and what it covers
