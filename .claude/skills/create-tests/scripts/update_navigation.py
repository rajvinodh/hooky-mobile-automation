#!/usr/bin/env python3
"""Navigation map generator for the Hooky tests.

Run from the project root:
    python3 .claude/skills/create-tests/scripts/update_navigation.py --update
    python3 .claude/skills/create-tests/scripts/update_navigation.py --check
    python3 .claude/skills/create-tests/scripts/update_navigation.py --check src/main/java/schemas/SignIn.java

--update writes NAVIGATION.md next to the skill. --check fails when the map is out of date; with
files, only when links defined in those files changed.

A link is a public method that returns a generated screen (XxxScreen). Links are read from:
  - @Screen classes, including the @Container and @Lazy fields they contain
  - classes in flows, starting from the screen passed to their constructor
"""

import argparse
import re
import sys
from pathlib import Path

# The tree starts from these schemas (class names without "Screen").
START_SCREENS = ["Home"]

ROOT = Path(__file__).resolve().parents[4]
JAVA = ROOT / "src" / "main" / "java"
NAV_FILE = Path(__file__).resolve().parent.parent / "NAVIGATION.md"
COMMAND = "python3 .claude/skills/create-tests/scripts/update_navigation.py --update"

# Waits return the screen they are called on. They are not links.
NOT_LINKS = {"waitForSync", "waitForLoad"}
ANYWHERE = "(anywhere)"
PREVIOUS = "(previous screen)"

COMMENT_OR_STRING = re.compile(r'"(?:\\.|[^"\\\n])*"|//[^\n]*|/\*.*?\*/', re.S)
CLASS = re.compile(r"\b(?:class|interface)\s+(\w+)(?:\s+extends\s+([\w.]+))?(?:[^{]*?\bimplements\s+([^{]+))?")
METHOD = re.compile(r"\bpublic\s+((?:static\s+|final\s+)*)([\w.]+)\s+(\w+)\s*\(([^)]*)\)[^;{]*\{")
BACK = re.compile(r"<\s*(\w+)\s+extends\s+BaseScreen\s*>\s*\1\s+(\w+)\s*\(\s*Supplier\s*<[^>]*>\s*(\w+)\s*\)")
CONTAINER = re.compile(r"@Container\b.*?\bpublic\s+([\w.]+)\s+(\w+)\s*;", re.S)
LAZY = re.compile(r"@Lazy\b.*?\bpublic\s+LazyProxy\s*<\s*([\w.]+)\s*>\s+(\w+)\s*;", re.S)


def simple(name):
    return name.split(".")[-1]


def read(path):
    text = path.read_text(encoding="utf-8")
    return COMMENT_OR_STRING.sub(lambda m: '""' if m.group().startswith('"') else " ", text)


def load(folder):
    """Class name -> details, for every Java file in the folder."""
    classes = {}
    base = JAVA / folder
    for path in sorted(base.rglob("*.java")) if base.exists() else []:
        text = read(path)
        match = CLASS.search(text)
        if not match:
            continue
        name = match.group(1)
        if name in classes:
            sys.exit(f"[nav-map] Two classes in {folder} are named {name}. Rename one of them.")
        kinds = [k for k in ("Screen", "Component", "Item") if re.search(rf"@{k}\b", text)]
        classes[name] = {
            "text": text,
            "kind": kinds[0] if kinds else None,
            "implements": [simple(i.strip()) for i in (match.group(3) or "").split(",") if i.strip()],
        }
    return classes


def clean(params):
    return re.sub(r"\s+", " ", params).strip()


def methods(info):
    """Public methods that return a generated screen: (name, params, destination, static)."""
    for modifiers, returns, name, params in METHOD.findall(info["text"]):
        returns = simple(returns)
        if returns.endswith("Screen") and returns != "BaseScreen" and name not in NOT_LINKS:
            yield name, clean(params), returns, "static" in modifiers


def links_in(name, schemas, prefix="", seen=()):
    """Links of a class and of the containers and lists inside it."""
    if name not in schemas or name in seen:
        return
    info = schemas[name]
    for method, params, destination, _ in methods(info):
        yield f"{prefix}{method}({params})", destination, name
    for type_name, field in CONTAINER.findall(info["text"]):
        yield from links_in(simple(type_name), schemas, f"{prefix}{field}.", (*seen, name))
    for type_name, field in LAZY.findall(info["text"]):
        yield from links_in(simple(type_name), schemas, f"{prefix}{field}.<row>.", (*seen, name))


def scan():
    schemas, flows = load("schemas"), load("flows")
    # (source, call, destination, class that defines the link)
    entries = set()
    back = {}
    for name, info in {**flows, **schemas}.items():
        found = BACK.search(info["text"])
        if found:
            back[name] = f"{found.group(2)}(XxxScreen::new)"

    for name, info in schemas.items():
        if info["kind"] != "Screen":
            continue
        screen = name + "Screen"
        for call, destination, owner in links_in(name, schemas):
            entries.add((screen, call, destination, owner))
        for parent in info["implements"]:
            if parent in back:
                entries.add((screen, back[parent], PREVIOUS, name))

    for name, info in flows.items():
        constructor = re.search(rf"\bpublic\s+{name}\s*\(([^)]*)\)", info["text"])
        params = clean(constructor.group(1)) if constructor else ""
        start = re.search(r"\b(\w+Screen)\s+\w+", params)
        source = start.group(1) if start else ANYWHERE
        for method, arguments, destination, static in methods(info):
            owner = name if static else f"new {name}({params})"
            entries.add((ANYWHERE if static else source, f"{owner}.{method}({arguments})", destination, name))

    screens = {n + "Screen" for n, i in schemas.items() if i["kind"] == "Screen"}
    return sorted(entries), screens


def tree(entries, screens):
    links = {}
    for source, call, destination, _ in entries:
        links.setdefault(source, []).append((call, destination))
    lines, shown = ["## Navigation tree", ""], set()

    def render(source, depth):
        shown.add(source)
        for call, destination in links.get(source, []):
            line = f"{'  ' * depth}- `{call}` → `{destination}`"
            if destination == source:
                lines.append(line + " [same screen]")
            elif destination in shown:
                lines.append(line + " [shown above]")
            else:
                lines.append(line)
                if destination in screens:
                    render(destination, depth + 1)

    for start in START_SCREENS:
        screen = start + "Screen"
        lines.append(f"**`{screen}`** (start)")
        lines.append("")
        if screen not in screens:
            lines.append(f"- `{screen}` does not exist yet.")
        elif screen in links:
            render(screen, 0)
        else:
            shown.add(screen)
            lines.append("- No links yet.")
        lines.append("")

    others = [s for s in sorted(links) if s not in shown]
    if others:
        lines += ["**Not reachable from the start screen** (direct links only)", ""]
        for source in others:
            lines.append(f"- `{source}`")
            lines += [f"  - `{call}` → `{destination}`" for call, destination in links[source]]
        lines.append("")
    return lines


def render_markdown(entries, screens):
    lines = [
        "# Navigation map",
        "",
        "> Generated by `scripts/update_navigation.py`. Do not edit by hand.",
        f"> To update, run `{COMMAND}`.",
        "",
        "`<row>` stands for a list row, reached with `getItem(index)` or `findItem(predicate)`.",
        "",
        "## Navigation table",
        "",
        "| Source | Call | Destination | Defined in |",
        "|---|---|---|---|",
    ]
    lines += [f"| `{s}` | `{c}` | `{d}` | `{o}` |" for s, c, d, o in entries]
    return "\n".join([*lines, "", *tree(entries, screens)]).rstrip() + "\n"


def read_table(text):
    rows = set()
    for line in text.splitlines():
        cells = re.findall(r"`([^`]*)`", line) if line.startswith("| `") else []
        if len(cells) == 4:
            rows.add(tuple(cells))
    return rows


def show_changes(old, new):
    for mark, rows in (("+", new - old), ("-", old - new)):
        for source, call, destination, _ in sorted(rows):
            print(f"  {mark} {source}: {call} → {destination}")


def main():
    parser = argparse.ArgumentParser(description="Navigation map generator for the Hooky tests")
    mode = parser.add_mutually_exclusive_group(required=True)
    mode.add_argument("--update", action="store_true", help="write NAVIGATION.md")
    mode.add_argument("--check", action="store_true", help="fail if NAVIGATION.md is out of date")
    parser.add_argument("--force", action="store_true", help="let --update replace a map with an empty one")
    parser.add_argument("files", nargs="*", help="limit --check to links defined in these files")
    args = parser.parse_args()

    entries, screens = scan()
    content = render_markdown(entries, screens)
    existing = NAV_FILE.read_text(encoding="utf-8") if NAV_FILE.exists() else ""
    old, new = read_table(existing), set(entries)

    for source, call, destination, owner in entries:
        if destination not in screens and destination != PREVIOUS:
            print(f"[nav-map] Warning: {owner} links to {destination}, which has no @Screen class.")

    if args.check:
        if args.files:
            names = {Path(f).stem for f in args.files}
            old = {row for row in old if row[3] in names}
            new = {row for row in new if row[3] in names}
            stale = old != new
        else:
            stale = existing != content
        if stale:
            print("[nav-map] NAVIGATION.md is out of date.")
            show_changes(old, new)
            print(f"[nav-map] Run: {COMMAND}")
            sys.exit(1)
        print("[nav-map] NAVIGATION.md is up to date.")
        return

    if old and not new and not args.force:
        sys.exit("[nav-map] No links found, but the current map has some. Nothing was written. "
                 "Use --force if this is right.")
    show_changes(old, new)
    NAV_FILE.write_text(content, encoding="utf-8")
    print(f"[nav-map] Wrote {len(entries)} links to {NAV_FILE.relative_to(ROOT)}.")


if __name__ == "__main__":
    main()
