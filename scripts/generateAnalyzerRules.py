#!/usr/bin/env python3
"""generateAnalyzerRules.py - write dart-lang/src/main/resources/dartanalyzer/analyzer-rules.json from the Dart SDK.

Usage: python scripts/generateAnalyzerRules.py <SDK version, e.g. 3.13.7> [path to messages.yaml]

The analyzer's warnings and hints (dead_code, unused_import, deprecated_member_use ...) are not lints, so rules.json
(the lint list) has no entry for them and SonarQube drops those findings. This reads pkg/analyzer/messages.yaml of the
given SDK tag (downloaded with gh unless a path is given) and writes one rule per diagnostic of WarningCode, HintCode
and StaticWarningCode. Lints that rules.json already defines are left out. Errors (CompileTimeErrorCode, ParserErrorCode ...)
are not listed one by one. Needs PyYAML (and gh, unless a path to messages.yaml is given).
"""
import html
import json
import re
import subprocess
import sys
from pathlib import Path

CLASSES = ("WarningCode", "HintCode", "StaticWarningCode")
# Diagnostics that mean the code will throw or can never match, so they are bugs rather than code smells.
BUGS = {"castFromNullAlwaysFails", "castFromNullableAlwaysFails", "constantPatternNeverMatchesValueType",
        "nullArgumentToNonNullType"}
SEVERITY = {"WarningCode": "MAJOR", "StaticWarningCode": "MAJOR", "HintCode": "MINOR"}

repo = Path(subprocess.check_output(["git", "-C", str(Path(__file__).parent), "rev-parse", "--show-toplevel"], text=True).strip())
resources = repo / "dart-lang/src/main/resources/dartanalyzer"


def snake(name):
    return re.sub(r"(?<=[a-z0-9])(?=[A-Z])", "_", name).lower()


def title(name):
    words = snake(name).replace("_", " ")
    return words[:1].upper() + words[1:]


def esc(text):
    return html.escape(text, quote=False)


def clean_markup(text, code=False):
    """Removes the SDK's own documentation markup, which means nothing to a SonarQube user.

    [! !] marks the highlighted part of an example (everywhere). Outside examples, a reference link
    [text][ref], inline link [text](url) or bare [text] (an unresolved reference such as [IEEE 754], outside a
    `code span`) keeps only its text, and a template placeholder such as '#name' reads '<name>'.
    """
    text = text.replace("[!", "").replace("!]", "")
    if not code:
        text = re.sub(r"\[([^\]]+)\]\[[^\]]*\]", r"\1", text)
        text = re.sub(r"\[([^\]]+)\]\([^)]*\)", r"\1", text)
        pieces = text.split("`")
        for i in range(0, len(pieces), 2):
            pieces[i] = re.sub(r"\[([^\]]+)\]", r"\1", pieces[i])
        text = "`".join(pieces)
        text = re.sub(r"(?:(?<![\w&])|(?<=\\u))#([A-Za-z_]\w*)", r"<\1>", text)
    return text


def to_html(entry):
    parts = ["<p>" + esc(clean_markup(entry.get("problemMessage", "").strip())) + "</p>"]
    if entry.get("correctionMessage"):
        parts.append("<p>" + esc(clean_markup(entry["correctionMessage"].strip())) + "</p>")
    doc = entry.get("documentation") or ""
    in_code = False
    para = []

    def flush():
        if para:
            text = esc(clean_markup(" ".join(para)))
            text = re.sub(r"`([^`]+)`", r"<code>\1</code>", text)
            text = re.sub(r"[*][*]([^*]+)[*][*]", r"<strong>\1</strong>", text)
            parts.append("<p>" + text + "</p>")
            para.clear()

    for line in doc.splitlines():
        if line.strip().startswith("```"):
            flush()
            parts.append("</pre>" if in_code else "<pre>")
            in_code = not in_code
        elif in_code:
            parts.append(esc(clean_markup(line, code=True)))
        elif line.startswith("#"):
            flush()
            parts.append("<h3>" + esc(clean_markup(line.lstrip("# ").strip())) + "</h3>")
        elif not line.strip():
            flush()
        else:
            para.append(line.strip())
    flush()
    if in_code:
        parts.append("</pre>")
    return "\n".join(parts)


def main():
    import yaml
    sdk = sys.argv[1]
    if len(sys.argv) > 2:
        text = Path(sys.argv[2]).read_text(encoding="utf8")
    else:
        text = subprocess.check_output(
            ["gh", "api", f"repos/dart-lang/sdk/contents/pkg/analyzer/messages.yaml?ref={sdk}",
             "-H", "Accept: application/vnd.github.raw"], text=True, encoding="utf8")
    data = yaml.safe_load(text)
    lints = {r["key"] for r in json.loads((resources / "rules.json").read_text(encoding="utf8"))}

    rules = {}
    for cls in CLASSES:
        for key, entry in data[cls].items():
            code = entry.get("sharedName") or key
            rule_key = snake(code)
            if rule_key in lints or rule_key in rules:
                continue
            shared = data[cls].get(code, entry)
            rules[rule_key] = {
                "key": rule_key,
                "name": title(code),
                "severity": SEVERITY[cls],
                "description": to_html(shared),
                "type": "BUG" if code in BUGS else "CODE_SMELL",
                "debt": "5min",
                "active": True,
            }
    ordered = [rules[k] for k in sorted(rules)]
    out = resources / "analyzer-rules.json"
    out.write_text(json.dumps(ordered, indent=2, ensure_ascii=False) + "\n", encoding="utf8", newline="\n")
    print(f"{len(ordered)} rules from Dart SDK {sdk} written to {out}")


if __name__ == "__main__":
    main()
