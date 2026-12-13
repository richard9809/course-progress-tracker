# 07: One-command safe verification stack, plus a hook that protects the dev database

**What to build:** A single script that brings up a complete throwaway copy of the app (database, backend, frontend) safely, and a project hook that stops an agent from touching the dev database. Together they turn the "Verification guardrails" prose in `CLAUDE.md` into checks that cannot be forgotten. Motivation: during ticket 04 an agent verified the UI against an already-running dev backend and wrote test rows into the owner's dev database.

**Blocked by:** 06 (Parametrize ports)

**Status:** ready-for-agent

**Not in scope:** the browser test itself (ticket 08) and CI (ticket 09).

- [ ] A `verify-stack` script under `scripts/` starts a throwaway stack: its own compose project name, its own empty volume, non-default ports for database, backend and frontend, using the environment variables from ticket 06
- [ ] Before starting anything it checks that the throwaway ports are free and that the default ports (8080, 5173, 3307) are what they were; it never stops, reuses or reconfigures anything already running, and exits with a clear message naming what is in the way
- [ ] It prints the URLs and connection details of the throwaway stack, and tears down containers and volume on exit (including Ctrl+C and failure), then confirms its own ports are free
- [ ] A project-level `PreToolUse` hook (in the repo's `.claude/settings.json`) blocks Bash commands that run SQL or `docker exec` against the dev database container or the default compose project, and tells the agent to use the throwaway stack instead; commands aimed at a throwaway project are allowed
- [ ] The hook has a quick self-test or documented manual check showing a blocked command and an allowed one
- [ ] `CLAUDE.md`'s "Verification guardrails" section shrinks to a short pointer to the script and the hook, stating the target behaviour in positive form ("verify through `scripts/verify-stack`")
- [ ] Verified by running the script with the default ports occupied by a stand-in process (it must still work on its own ports and leave the stand-in alone) and again with a throwaway port occupied (it must refuse with a clear message)
- [ ] Existing backend suite still passes
