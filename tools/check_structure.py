"""Structural checks for src/main/java.

Rules live in the local docs/structure.md (not published); recorded per-file limits live in
tools/structure-baseline.json. Exit code 1 on a violation.

    python tools/check_structure.py
"""

from __future__ import annotations

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / "src" / "main" / "java"
BASELINE = ROOT / "tools" / "structure-baseline.json"
MAX_LINES = 600
GENERATED_DIR = "generated"


def read_text(path: Path) -> str:
    return path.read_bytes().decode("utf-8").replace("\r\n", "\n")


def load_baseline() -> dict:
    if not BASELINE.exists():
        return {"large_files": {}}
    return json.loads(BASELINE.read_text(encoding="utf-8"))


def main(argv: list[str]) -> int:
    baseline = load_baseline()
    limits = baseline.get("large_files", {})
    problems: list[str] = []
    notes: list[str] = []
    package_counts: dict[str, int] = {}
    generated_count = 0

    for path in sorted(SRC.rglob("*.java")):
        rel = path.relative_to(ROOT).as_posix()
        text = read_text(path)

        if path.parent.name == GENERATED_DIR:
            generated_count += 1
        else:
            lines = len(text.splitlines())
            limit = limits.get(rel)
            if limit is None:
                if lines > MAX_LINES:
                    problems.append(
                        f"{rel}: {lines} lines, over the {MAX_LINES}-line limit; split it or record a limit"
                    )
            elif lines > limit:
                problems.append(f"{rel}: grew to {lines} lines, baseline is {limit}; split instead of growing")
            elif lines < limit:
                notes.append(f"{rel}: {lines} lines, baseline {limit} can be lowered")

        expected_package = path.parent.relative_to(SRC).as_posix().replace("/", ".")
        package_line = next((line for line in text.splitlines() if line.startswith("package ")), None)
        if package_line is None:
            problems.append(f"{rel}: no package declaration")
        else:
            actual = package_line[len("package "):].rstrip(";").strip()
            if actual != expected_package:
                problems.append(f"{rel}: package {actual}, expected {expected_package}")
            package_counts[actual] = package_counts.get(actual, 0) + 1

    for rel in sorted(limits):
        if not (ROOT / rel).exists():
            problems.append(f"{rel}: recorded in the baseline but does not exist; drop the entry")

    print("structure check")
    print(f"  files: {sum(package_counts.values())} ({generated_count} generated)")
    for package, count in sorted(package_counts.items()):
        print(f"  package {package}: {count} classes")
    for rel, limit in sorted(limits.items()):
        print(f"  baseline {rel}: {limit} lines")
    for note in notes:
        print(f"  note: {note}")
    for problem in problems:
        print(f"  FAIL: {problem}")
    print("  OK" if not problems else f"  FAILED ({len(problems)})")
    return 0 if not problems else 1


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
