#!/usr/bin/env python3
"""Hard rules 1-4 of CLAUDE.md: no other bots' names, no account/machine/person words, English only outside
translations and parsed data. Prints every finding as file:line: [kind] text and exits 1 when there is one.

    tools/check_neutral.py              every tracked file
    tools/check_neutral.py --staged     the staged changes only (added lines)
    tools/check_neutral.py <paths...>   these tracked paths
"""
import re
import subprocess
import sys

# third-party bots, plugins, their authors and profile names (whole words, any case)
NAMES = re.compile(r"\b(darkbot|astrabot|astra ?bot|pikabot|pika ?manager|carnage|shared ?plugin|kekka|blcycle|behesolo|"
                   r"devskoo|orbit ?helper|leanon(00)?|optimoth|trainwreck|pvphelper|anygate|zetagate|dm ?plugin|donor ?plugin|"
                   r"behe ?farm|pika ?pika|ggspinner|carnage ?plugin\w*|kekka ?reloaded|manolo8)\b", re.I)
# the user quoted or named as the source of a decision
QUOTE = re.compile(r"\b(the )?user'?s? (choice|choices|wish|wishes|rule|rules|consent|decision|request|words?)\b|"
                   r"\b(выбор|желани[ея]|правило|согласи[ея]) пользователя|пользователь:|по желанию пользователя", re.I)
# the user's accounts, machines and people
PEOPLE = re.compile(r"\b(vps|oracle|st[1-5]|ste[1-5]|sta1|gb2|drstrange|pitbull)\b|\b(the|a|my|our|his|her) friend\b(?!s? list)|\bfriend's\b",
                    re.I)
CYR = re.compile(r"[Ѐ-ӿ]")
# Cyrillic is allowed only in translations and in data the code parses (game/site texts kept as data files)
CYR_OK = re.compile(r"^(world/src/main/resources/orbit/i18n/|reference/|docs/private/|tools/check_neutral\.py)")
# the rules themselves list what is banned; the game's own name lists (quest titles like «Cosmic Carnage», the «Friends»
# contacts); .gitignore keeps the ignore patterns of local-only folders working
SKIP = re.compile(r"^(tools/check_neutral\.py|scripts/check-neutral\.sh|CLAUDE\.md|\.gitignore|"
                  r"reference/maps/(quest-titles|item-names)-[a-z]+\.json|docs/quests/[^/]+\.md)$")
# a line that must keep a word (a key saved by older builds, the game's own term) says so with this marker and a reason
MARK = "neutral-ok"
CODE = (".java", ".kt", ".kts")
# in code, a comment line or a trailing // comment
COMMENT = re.compile(r"^\s*(\*|//|/\*)|//[^\"]*[Ѐ-ӿ]")
BINARY = (".png", ".jpg", ".jpeg", ".gif", ".bin", ".jar", ".zip", ".gz", ".swf", ".dorec", ".ico", ".ttf", ".otf")


def check(path, n, text, out):
    if MARK in text:
        return
    if not SKIP.match(path):
        if NAMES.search(text):
            out.append(f"{path}:{n}: [name] {text.strip()[:200]}")
        if PEOPLE.search(text):
            out.append(f"{path}:{n}: [people] {text.strip()[:200]}")
        if QUOTE.search(text):
            out.append(f"{path}:{n}: [quote] {text.strip()[:200]}")
    if not CYR_OK.match(path) and CYR.search(text):
        if path.endswith(CODE):
            if COMMENT.search(text):
                out.append(f"{path}:{n}: [cyrillic comment] {text.strip()[:200]}")
        else:
            out.append(f"{path}:{n}: [cyrillic] {text.strip()[:200]}")


def main(argv):
    out = []
    if argv and argv[0] == "--staged":
        diff = subprocess.run(["git", "diff", "--cached", "-U0", "--no-color"], capture_output=True, text=True,
                              errors="replace").stdout
        path, n = None, 0
        for line in diff.splitlines():
            if line.startswith("+++ "):
                path = line[6:] if line.startswith("+++ b/") else None
            elif line.startswith("@@"):
                m = re.match(r"@@ -\S+ \+(\d+)", line)
                n = int(m.group(1)) - 1 if m else 0
            elif line.startswith("+") and path and not path.lower().endswith(BINARY):
                n += 1
                check(path, n, line[1:], out)
    else:
        files = subprocess.run(["git", "ls-files", "--", *(argv or ["."])], capture_output=True, text=True).stdout.split()
        for path in files:
            if path.lower().endswith(BINARY):
                continue
            try:
                with open(path, encoding="utf-8") as f:
                    for n, text in enumerate(f, 1):
                        check(path, n, text, out)
            except (UnicodeDecodeError, FileNotFoundError, IsADirectoryError):
                continue
    for line in out:
        print(line)
    return 1 if out else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
