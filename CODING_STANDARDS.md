# Coding standards

Read during review. Judgement calls only: mechanical rules belong in lint, tests or CI.

## Frontend

### Async responses

Apply an async response only after confirming it still matches the current request. Each handler captures the student and a request token when it starts, and compares both with the latest values when the response lands. Responses that no longer match are dropped. This covers fetches in effects and in event handlers alike.

Why: a slow response for a previous student or a closed view overwrote the current one three times (course list on student switch, enroll after a switch, course detail reopened after Back). The pattern in `App.tsx` (`studentIdRef`, `detailRequestRef`) is the reference.
