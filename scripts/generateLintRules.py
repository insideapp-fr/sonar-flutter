#!/usr/bin/env python3
"""generateLintRules.py - bring the lints of dartanalyzer/rules.json and analysis_options.yaml up to date with a Dart SDK.

Usage: python scripts/generateLintRules.py <SDK version, e.g. 3.13.7> [path to the linter's rules.json]

Reads pkg/linter/tool/machine/rules.json of the SDK tag (the linter's own list: name, state, categories, documentation;
downloaded with gh unless a path is given) and updates rules.json:
  * a lint that is new gets a rule (active when its state is stable; MAJOR for the errorProne and unintentional
    categories, MINOR otherwise; description from the linter's documentation);
  * a lint the SDK has removed stays defined (old issues keep their rule, so they close rather than vanish) but is no
    longer active in the built-in profile; a deprecated lint still fires, so it stays as it is;
  * everything else in rules.json is left as it is: names, severities and descriptions of existing lints, and the entries
    that are not lints (analyzer diagnostics an earlier scrape of dart.dev put here).
It then makes sure that every lint of the SDK that has a rule is listed in analysis_options.yaml, the file the plugin hands
to the analyzer (an active lint in the main list, any other in the legacy one): a lint that is not listed there is never
run. Lines already in the file are kept.
Idempotent: a second run with the same SDK changes nothing. Needs gh (or a path) and Python 3.
"""
import json
import subprocess
import sys
from pathlib import Path

from generateAnalyzerRules import snake, title, to_html

repo = Path(subprocess.check_output(["git", "-C", str(Path(__file__).parent), "rev-parse", "--show-toplevel"], text=True).strip())
resources = repo / "dart-lang/src/main/resources/dartanalyzer"
rules_file = resources / "rules.json"
options_file = resources / "analysis_options.yaml"
LEGACY_MARKER = "    # Legacy lints retained for Dart SDKs that still support them."
INACTIVE_STATES = {"removed"}   # a deprecated lint still fires, so it stays active
MAJOR_CATEGORIES = {"errorProne", "unintentional"}


def new_rule(lint):
    categories = set(lint.get("categories", []))
    major = bool(categories & MAJOR_CATEGORIES)
    return {
        "key": lint["name"],
        "name": title(lint["name"]),
        "severity": "MAJOR" if major else "MINOR",
        "description": to_html({"problemMessage": lint.get("description", ""), "documentation": lint.get("details", "")}),
        "type": "CODE_SMELL",
        "debt": "5min" if major else "1min",
        "active": lint.get("state") == "stable",
    }


def sync_analysis_options(lint_names, by_key):
    """Lists in analysis_options.yaml every lint of the SDK that has a rule; returns the lints added to the file."""
    lines = options_file.read_text(encoding="utf8").split("\n")
    marker = lines.index(LEGACY_MARKER) if LEGACY_MARKER in lines else len(lines)
    listed = lambda block: {line.strip()[2:] for line in block if line.startswith("    - ")}
    main_keys, legacy_keys = listed(lines[:marker]), listed(lines[marker:])
    added = []
    for name in sorted(lint_names):
        if name in main_keys or name in legacy_keys or name not in by_key:
            continue
        (main_keys if by_key[name]["active"] else legacy_keys).add(name)
        added.append(name)
    if added:
        head = lines[:lines.index("  rules:") + 1]
        text = head + ["    - " + k for k in sorted(main_keys)]
        if legacy_keys:
            text += ["", LEGACY_MARKER] + ["    - " + k for k in sorted(legacy_keys)]
        options_file.write_text("\n".join(text) + "\n", encoding="utf8", newline="\n")
    return added


def main():
    sdk = sys.argv[1]
    if len(sys.argv) > 2:
        text = Path(sys.argv[2]).read_text(encoding="utf8")
    else:
        text = subprocess.check_output(
            ["gh", "api", f"repos/dart-lang/sdk/contents/pkg/linter/tool/machine/rules.json?ref={sdk}",
             "-H", "Accept: application/vnd.github.raw"], text=True, encoding="utf8")
    lints = {lint["name"]: lint for lint in json.loads(text)}
    original = rules_file.read_text(encoding="utf8")
    rules = json.loads(original)
    by_key = {r["key"]: r for r in rules}

    added, deactivated = [], []
    for name, lint in sorted(lints.items()):
        key = name
        if key not in by_key:
            rule = new_rule(lint)
            rules.append(rule)
            by_key[key] = rule
            added.append(key)
        elif lint.get("state") in INACTIVE_STATES and by_key[key]["active"]:
            by_key[key]["active"] = False
            deactivated.append(key)

    # Same layout as the file: four spaces, non-ASCII characters kept, and its way of ending the last line.
    rules_file.write_text(json.dumps(rules, indent=4, ensure_ascii=False) + ("\n" if original.endswith("\n") else ""),
                          encoding="utf8", newline="\n")
    listed = sync_analysis_options(lints, by_key)
    print(f"Dart SDK {sdk}: {len(lints)} lints; {len(added)} rules added, {len(deactivated)} deactivated, {len(rules)} rules in total; "
          f"{len(listed)} lints added to analysis_options.yaml")
    if added:
        print("added:", ", ".join(added))
    if deactivated:
        print("deactivated:", ", ".join(deactivated))


if __name__ == "__main__":
    main()
