## Agent skills

### Issue tracker

Issues live as local markdown under `.scratch/<feature>/`. See `docs/agents/issue-tracker.md`.

### Triage labels

Default five labels: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: root `GLOSSARY.md` + `docs/adr/`. See `docs/agents/domain.md`.

## Coding standards

Review against `CODING_STANDARDS.md`.

## Verification guardrails

- Before starting any server or container, check ports 8080, 5173 and 3307. If anything is running, don't stop it or reuse it; ask the user.
- Browser and manual verification always use a separate throwaway compose project with its own volume and non-default ports. Tear it down afterwards.
- Never insert, update or delete rows in the user's dev database.
