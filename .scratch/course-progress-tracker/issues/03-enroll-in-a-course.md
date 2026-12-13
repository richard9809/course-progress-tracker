# 03: Enroll in a course

**What to build:** A Student can enroll in any available Course with one action. The Course then shows as enrolled with 0% Progress, and the Enroll action disappears. Enrolling twice is rejected clearly.

**Blocked by:** 02 (Course list with progress)

**Status:** ready-for-agent (done)

**Spec:** `../spec.md` (Enrollment rules; API contract)

- [ ] `POST /api/students/{sid}/enrollments` with `{courseId}` returns 201
- [ ] Duplicate Enrollment returns 409 with a readable `detail`; the unique constraint is the real guard
- [ ] Unknown Student or Course → 404
- [ ] API tests: enroll, duplicate enroll → 409, unknown IDs → 404, course list shows `enrolled` and 0% after enrolling, other Students unaffected
- [ ] UI: Enroll button on unenrolled Courses; after enrolling, the Course shows as enrolled with its Progress and the button is hidden
- [ ] A failed enroll shows the `ProblemDetail` `detail` in a banner
