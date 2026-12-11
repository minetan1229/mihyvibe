#!/usr/bin/env bash
set -euo pipefail

# WHY: Resolve repository root via relative git lookup so script stays portable (Rule 8).
REPO_ROOT="$(git rev-parse --show-toplevel 2>/dev/null || pwd)"
cd "$REPO_ROOT"

VIOLATIONS=0

report_violation() {
  printf '[GUARD FAIL] %s\n' "$1" >&2
  VIOLATIONS=$((VIOLATIONS + 1))
}

# 1. Verify shell scripts syntax in tools/
for script in tools/*.sh; do
  [ -e "$script" ] || continue
  if ! bash -n "$script"; then
    report_violation "Shell syntax error in $script"
  fi
done

# Collect tracked and untracked project source files (excluding .git, build outputs, and guard itself)
mapfile -t SOURCE_FILES < <(
  find . \
    -path './.git' -prune -o \
    -path './.gradle' -prune -o \
    -path '*/build' -prune -o \
    -path './tools/guard.sh' -prune -o \
    -type f \( -name '*.kt' -o -name '*.kts' -o -name '*.java' -o -name '*.xml' -o -name '*.sh' -o -name '*.yml' -o -name '*.yaml' \) \
    -print | sort
)

if [ "${#SOURCE_FILES[@]}" -gt 0 ]; then
  # 2. Detect unresolved task markers and stub throwers (Rule 2)
  MARKER_PATTERN='T[O]DO|F[I]XME|X[X]X|NotImplementedError|TODO\('
  for file in "${SOURCE_FILES[@]}"; do
    if grep -nE "$MARKER_PATTERN" "$file" >/dev/null 2>&1; then
      while IFS= read -r match; do
        report_violation "Placeholder/marker in $file:$match"
      done < <(grep -nE "$MARKER_PATTERN" "$file")
    fi
  done

  # 3. Detect empty Kotlin functions: fun foo(...) {} (Rule 2)
  for file in "${SOURCE_FILES[@]}"; do
    case "$file" in
      *.kt)
        if grep -nE 'fun[[:space:]]+[A-Za-z0-9_]+\([^)]*\)[[:space:]]*\{[[:space:]]*\}' "$file" >/dev/null 2>&1; then
          while IFS= read -r match; do
            report_violation "Empty function in $file:$match"
          done < <(grep -nE 'fun[[:space:]]+[A-Za-z0-9_]+\([^)]*\)[[:space:]]*\{[[:space:]]*\}' "$file")
        fi
        ;;
    esac
  done

  # 4. Detect hardcoded absolute user/OS paths (Rule 8)
  ABS_PATH_PATTERN='(/Users/|/home/|/working_dir/|C:\\\\)'
  for file in "${SOURCE_FILES[@]}"; do
    if grep -nE "$ABS_PATH_PATTERN" "$file" >/dev/null 2>&1; then
      while IFS= read -r match; do
        report_violation "Hardcoded absolute path in $file:$match"
      done < <(grep -nE "$ABS_PATH_PATTERN" "$file")
    fi
  done

  # 5a. Enforce Hallmark Gate 7a: no pure white/black in DesignTokens.kt
  for file in "${SOURCE_FILES[@]}"; do
    case "$file" in
      *DesignTokens.kt)
        if grep -niE 'Color\(0xFF(FFFFFF|000000)\)' "$file" >/dev/null 2>&1; then
          while IFS= read -r match; do
            report_violation "Pure white/black color forbidden in DesignTokens.kt (Gate 7a) in $file:$match"
          done < <(grep -niE 'Color\(0xFF(FFFFFF|000000)\)' "$file")
        fi
        ;;
    esac
  done

  # 5b. Enforce Hallmark Gate 48: no literal Color(0x...) or fontSize = outside DesignTokens.kt
  for file in "${SOURCE_FILES[@]}"; do
    case "$file" in
      *DesignTokens.kt) continue ;;
      *.kt)
        if grep -nE 'Color\(0x[0-9A-Fa-f]{6,8}' "$file" >/dev/null 2>&1; then
          while IFS= read -r match; do
            report_violation "Literal Color outside DesignTokens.kt (Gate 48) in $file:$match"
          done < <(grep -nE 'Color\(0x[0-9A-Fa-f]{6,8}' "$file")
        fi
        if grep -nE 'fontSize[[:space:]]*=' "$file" >/dev/null 2>&1; then
          while IFS= read -r match; do
            report_violation "Literal fontSize outside DesignTokens.kt (Gate 48) in $file:$match"
          done < <(grep -nE 'fontSize[[:space:]]*=' "$file")
        fi
        ;;
    esac
  done
fi

# 6. Verify required .agents/ 4-split files exist (Rule 14)
for doc in AGENTS.md .agents/rule.md .agents/project.md .agents/reference.md .agents/command.md; do
  if [ ! -f "$doc" ]; then
    report_violation "Missing required governance file: $doc"
  fi
done

if [ "$VIOLATIONS" -ne 0 ]; then
  printf '[GUARD] Failed with %d violation(s).\n' "$VIOLATIONS" >&2
  exit 1
fi

printf '[GUARD] Passed (0 violations, %d files scanned).\n' "${#SOURCE_FILES[@]}"
