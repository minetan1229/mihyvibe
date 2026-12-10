#!/usr/bin/env bash
set -euo pipefail

# WHY: Block automated tool edits to AGENTS.md (Rule 5).
TARGET_PATH="${1:-}"
if [ -z "$TARGET_PATH" ] && [ ! -t 0 ]; then
  INPUT="$(cat)"
  if printf '%s' "$INPUT" | grep -qE '(^|[/\\"])AGENTS\.md([\\"]|$)'; then
    printf '[PROTECT] Editing AGENTS.md is prohibited by Rule 5.\n' >&2
    exit 2
  fi
  exit 0
fi

case "$TARGET_PATH" in
  AGENTS.md|*/AGENTS.md)
    printf '[PROTECT] Editing AGENTS.md is prohibited by Rule 5.\n' >&2
    exit 2
    ;;
esac
