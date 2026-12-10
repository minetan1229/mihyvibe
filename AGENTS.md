# AGENTS.md — mihyvibe Entry Router

This file is read-only (Rule 5). Do not edit `AGENTS.md` during implementation tasks; update `.agents/` documents only when requirements or commands legitimately evolve.

## Lazy-Load Routing (Rule 14, Rule 15)

Load only the file required for your current task:

| Task | Load File |
|---|---|
| Engineering rules, review standards, commit discipline | `.agents/rule.md` |
| Product requirements, UI tokens, architecture, fixed DoD | `.agents/project.md` |
| Technical `WHY:` decisions (Android Vibrator API, Hallmark UI) | `.agents/reference.md` |
| Exact verification, build, and tool commands | `.agents/command.md` |

## Mandatory Pre-Commit Gate (Rule 2, Rule 3, Rule 16)

1. Run `bash tools/guard.sh` (must exit `0`).
2. Run the smallest affected unit test first (Rule 11).
3. Commit exactly one verified logical change.
4. Report only executed commands, exit codes, measured values, and at least one unverified scope / residual risk (Rule 10, Rule 12).
