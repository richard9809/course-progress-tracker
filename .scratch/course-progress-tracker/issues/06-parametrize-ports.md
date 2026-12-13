# 06: Parametrize ports so a throwaway stack can run beside the dev stack

**What to build:** A developer or agent can start a complete second copy of the app (database, backend, frontend) on different ports, in its own compose project with its own volume, while the normal dev stack keeps running untouched. With no configuration set, everything behaves exactly as it does today. This exists so the "Verification guardrails" in `CLAUDE.md` (check ports 8080/5173/3307, verify on a separate throwaway compose project with non-default ports, never touch the dev database) can actually be followed.

**Blocked by:** None (can start immediately)

**Status:** ready-for-agent

**Defaults to preserve:** MySQL host port 3307, backend 8080, Vite dev server 5173 with its `/api` proxy pointing at the backend on 8080.

**Not in scope:** changing any default, application behaviour, the schema, or the Testcontainers setup (tests already use their own random ports).

- [ ] `docker-compose.yml` takes the MySQL host port from an environment variable, defaulting to 3307
- [ ] The fixed `container_name` is removed from `docker-compose.yml`, so two compose projects (`docker compose -p <name>`) can run side by side without a name clash
- [ ] The database volume is project-scoped (the default for a named volume), so a second project gets its own empty, freshly seeded database and never shares the dev volume
- [ ] The backend's database connection (host port) and its server port are configurable by environment variable, with defaults 3307 and 8080; the existing Spring-style overrides keep working
- [ ] The Vite dev server port and the `/api` proxy target (backend port) are configurable by environment variable, with defaults 5173 and 8080, so no temporary config file is needed
- [ ] Defaults unchanged: following the existing README steps with nothing set behaves exactly as before
- [ ] Verified by actually running a second stack on non-default ports (for example database 3399, backend 8099, frontend 5199) in a separate compose project while checking the default ports first per the guardrails: the app loads, a student can enroll and complete a lesson, and the dev stack's ports and data are not touched
- [ ] The throwaway stack is torn down afterwards, including its volume, and the default ports are confirmed free
- [ ] README documents how to run a throwaway stack on other ports (the exact environment variables and commands)
- [ ] The "Verification guardrails" section in `CLAUDE.md` links to that README section (keep the existing three rules as they are)
- [ ] Existing backend suite still passes
