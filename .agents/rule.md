# Engineering Rules (16 Principles)

1. **Minimal Design x SOLID**: Prioritize KISS. One responsibility per function, strict I/O separation, dependency injection. Do not abstract until code is duplicated 3 times.
2. **No Stubs / Placeholders**: Empty functions, unresolved task markers, and dummy values are prohibited. Enforced mechanically via `tools/guard.sh`.
3. **No Texas Sharpshooter**: Lock verification commands and pass thresholds in `.agents/project.md` before implementation. Never relax criteria retroactively.
4. **No What-Comments**: Express intent through naming, types, and tests. Only single-line `WHY:` comments or `.agents/reference.md` entries are allowed.
5. **Immutable `AGENTS.md`**: Editing `AGENTS.md` is blocked by PreToolUse hook (`.claude/settings.json` + `tools/protect-agents-md.sh`) and file permissions (`chmod 444`).
6. **Subagents Use Git Worktree**: Isolate parallel work in dedicated worktree branches; merge and prune only after main-agent audit.
7. **Delegate Lightweight Tasks**: Route simple edits, checks, and docs to `kilocode Nemotron 3 Ultra high` with explicit I/O and verification; main agent audits the diff.
8. **Portability First**: No absolute paths or OS-specific assumptions. Use relative paths and environment variables. Enforced via `tools/guard.sh`.
9. **Centralize Tools in `tools/`**: Place every project script in `tools/` and append a one-line usage entry to `.agents/command.md`.
10. **Declare Incomplete Assumptions**: Every completion report must state at least one unverified scope or residual risk.
11. **Fast Feedback Loop**: Run the smallest affected unit test before running full test suites or APK builds.
12. **Enforce Objectivity**: No subjective praise or claims. Report only executed commands, exit codes, and measured outputs.
13. **Extensibility & Compatibility**: Keep public interfaces backward-compatible. Any breaking change must update every caller in the same logical commit.
14. **4-Way `.agents/` Split**: Maintain `rule.md`, `project.md`, `reference.md`, and `command.md`.
15. **Minimal Context Loading**: Route by task via `AGENTS.md` and read only the needed file lazily.
16. **One Verified Logical Change per Commit**: Commit only when `tools/guard.sh` and minimal unit tests pass. Never mix unrelated changes.
