# 09: CI running the existing checks

**What to build:** A CI workflow that runs every check the repo already has on each push and pull request, so a regression is caught without anyone remembering to run them. Today `mvn test`, the frontend lint and the frontend build (which type-checks) exist but nothing runs them automatically.

**Blocked by:** None (can start immediately)

**Status:** ready-for-agent

**Not in scope:** new checks, the browser test (ticket 08), and any change to what the checks verify.

- [ ] A CI workflow runs on push and on pull requests
- [ ] Backend job: Java 21 and Maven, runs the full backend test suite (Testcontainers needs Docker, which the CI runner must provide)
- [ ] Frontend job: installs dependencies from the lockfile, runs lint, then the production build (which includes the type check)
- [ ] The two jobs run in parallel and either failing fails the workflow
- [ ] Dependency downloads are cached for both Maven and npm
- [ ] The README states which checks run in CI and how to run the same commands locally
- [ ] Verified by a real run on a branch: passes on the current code, and fails when a test is deliberately broken (then reverted)
