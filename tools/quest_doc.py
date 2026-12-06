#!/usr/bin/env python3
"""The quest reference docs/QUESTS.md: every quest the client names (resource_quest.xml titles), from number 0 up, with
its type, level, tasks, rewards and where to do it; then the NPCs (where the bot saw them, who comes out of whom, what
drops) and the special cases.

What a quest asks comes from two places: the server's own details, which it sends only for a quest offered or taken
(local/quests-seen.json of each machine — exact, they win), and research from the wiki and the forum, kept by hand in
reference/quests/research-en.json. The NPC notes are reference/quests/npc-notes-en.json; what drops where comes from the
craft sources (reference/craft/sources-en.json). Entries an older build saved in Russian in quests-seen.json are put
into English by OLD_SEEN below.

    tools/quest_doc.py [extra quests-seen.json ...]
"""
import json
import os
import re
import sys
from collections import defaultdict

OUT = "docs/QUESTS.md"
SERIES_DIR = "docs/quests"
SERIES = [
    (0, 3000, "Quests 0–2 999: old system, tutorial, dailies"),
    (3000, 105000, "Quests 3 000–104 999"),
    (105000, 125000, "Missions 105 000–124 999 (Mission Control, by level)"),
    (125000, 500000, "Quests 125 000–499 999: daily, weekly and others"),
    (500000, 510000, "Events 500 000–509 999"),
    (510000, 700000, "Quests 510 000–699 999: later events and series"),
    (700000, 10 ** 9, "Season Pass and others 700 000+"),
]
CONF = {"high": "", "medium": "", "low": " (uncertain)", "none": ""}


def load(path, default=None):
    try:
        return json.load(open(path, encoding="utf-8"))
    except FileNotFoundError:
        return default if default is not None else {}


def plain(npc):
    """"-=[ Streuner ]=-", "..::{ Boss Lordakia }::.." → "Streuner", "Boss Lordakia"."""
    return re.sub(r"^[^A-Za-z0-9]+|[^A-Za-z0-9]+$", "", npc).strip()


OLD = {}


def english(text, old_names):
    """A quests-seen.json text an older build saved in Russian, in English (reference/quests/old-seen-ru.json for the
    fixed phrases, the item names through their Russian names); English text comes back unchanged."""
    if not re.search(r"[\u0400-\u04FF]", text or ""):
        return text
    if not OLD:
        OLD.update(load("reference/quests/old-seen-ru.json").get("phrases", {}))
        OLD.update({k: v for k, v in old_names.items() if k not in OLD})
        OLD["(re)"] = re.compile("|".join(r"(?<!\w)" + re.escape(k) + r"(?!\w)"
                                         for k in sorted((k for k in OLD if k != "(re)"), key=len, reverse=True)),
                                re.I)
    return OLD["(re)"].sub(lambda m: OLD.get(m.group(0)) or OLD.get(m.group(0).lower(), m.group(0)), text)


NAMES = {}


def cell(s):
    s = re.sub(r"\b(?:resource|currency|ammunition|equipment|ship|drone|booster|pet)_[\w\-]+",
               lambda m: NAMES.get(m.group(0), m.group(0)), s or "")
    return s.replace("|", "\\|").replace("\n", " ").strip()


def link(source):
    url = next((u.strip() for u in (source or "").replace(",", ";").split(";") if u.strip().startswith("http")), None)
    if url:
        return f"[wiki/forum]({url})"
    if source == "server":
        return "server"
    return cell(source)[:40] if source else ""


def main(*extra):
    ru = {k: v for k, v in load("reference/maps/quest-titles-ru.json").items()}
    en = load("reference/maps/quest-titles-en.json")
    seen = {}
    for path in ("local/quests-seen.json",) + extra:
        for k, v in load(path).items():
            if k.isdigit():
                seen.setdefault(k, v)
    research = load("reference/quests/research-en.json")
    NAMES.update(load("reference/maps/item-names-en.json"))
    NAMES.update({"currency_eventprogresspoints": "event points", "currency_credits": "credits",
                  "currency_uridium": "uridium"})
    old_names = {v.lower(): NAMES[k] for k, v in load("reference/maps/item-names-ru.json").items() if k in NAMES}
    for k, v in seen.items():
        for f in ("type", "conditions", "rewards"):
            if isinstance(v.get(f), str):
                v[f] = english(v[f], old_names)
    notes = load("reference/quests/npc-notes-en.json")
    sources = load("reference/craft/sources-en.json")
    maps = {m["id"]: m["name"] for m in load("reference/maps/maps.json").get("maps", [])}
    npc_maps = load("reference/maps/npc-maps.json")

    def title(i, d):
        return d.get(i) or d.get(next((k for k in d if k.split("_")[0] == i), ""), "")

    ids = sorted({int(k.split("_")[0]) for k in list(ru) + list(en) if k.split("_")[0].isdigit()}
                 | {int(k) for k in seen} | {int(k) for k in research if k.isdigit()})

    rows = defaultdict(list)
    stats = defaultdict(int)
    for i in ids:
        k = str(i)
        s = seen.get(k, {})
        r = research.get(k, {})
        name = title(k, en) or title(k, ru)
        if r.get("type") == "internal" or re.search(r"placeholder|\btest\b|\bTBD\b", title(k, en) or "", re.I):
            stats["internal"] += 1
            continue
        tasks = s.get("conditions", "")
        if not tasks or "condition " in tasks:  # the server's bare codes: the research's words are better
            tasks = r.get("tasks") or tasks
        rewards = s.get("rewards") or r.get("rewards", "")
        level = s.get("minLevel") or r.get("level") or ""
        typ = s.get("type") or r.get("type", "")
        where = r.get("where", "")
        if r.get("event"):
            where = (f"**{r['event']}.** " + where).strip()
        if s:
            src, stats["server"] = "server", stats["server"] + 1
        elif r.get("confidence") in ("high", "medium", "low") and (r.get("tasks") or r.get("rewards")):
            src = link(r.get("source")) + CONF[r["confidence"]]
            stats["wiki/forum"] += 1
        else:
            src = "no data"
            stats["no data"] += 1
        sec = next(t for a, b, t in SERIES if a <= i < b)
        label = cell(name)
        rows[sec].append((i, label, typ, str(level or ""), tasks or "—", rewards or "—", where or "—", src))

    # NPCs: where the bot saw them, who they come out of, what drops from them
    seen_on = defaultdict(set)
    for mid, names in npc_maps.items():
        if not mid.isdigit():
            continue
        for n in names:
            seen_on[plain(n)].add(maps.get(int(mid), mid))
    npc_notes = notes.get("npcs", {})

    def note_of(n):
        """The note for an NPC: by its name, else by a note's name it starts with ("Attend IX" → "Attend")."""
        base = n.replace("Boss ", "")
        return npc_notes.get(n) or npc_notes.get(base) or next(
            (v for k, v in npc_notes.items() if base.startswith(k + " ") or base.lower().startswith(k.lower())), {})

    # a note's NPC the bot never saw gets its own row; one it saw under a longer name joins that row
    all_npcs = sorted(set(seen_on) | {k for k in npc_notes if not any(
        x.replace("Boss ", "").lower().startswith(k.lower()) for x in seen_on)}, key=str.lower)

    def drops(npc):
        base = re.sub(r"^(Boss |Uber ?)", "", npc).strip()  # the bot writes "UberKristallin", the sources "Uber Kristallin"
        out = []
        for rid, src in sources.items():
            text = src.get("where", "")
            for m in re.finditer(r"\b" + re.escape(base) + r"\b", text):
                before = re.search(r"([A-Z][a-z]+) $", text[:m.start()])
                # "Chaos Protegit" is not Protegit; "Boss …", "Uber …" are named as such in the NPC list
                after = re.match(r" [A-Z][a-z]+", text[m.end():])  # "Protegit Pandemonium" is an event
                kind = "Boss" if npc.startswith("Boss ") else "Uber" if npc.startswith("Uber") else None
                if (before.group(1) == kind if before else kind is None) and not after:
                    out.append(rid)
                    break
        return out

    names = NAMES
    w = []
    a = w.append
    a("# Quests: requirements, rewards, where to do them")
    a("")
    a("Generated by `tools/quest_doc.py` (`scripts/update-quest-doc.sh`). The list holds every quest the client names")
    a("(`resource_quest.xml`), by number from 0. What a quest requires, the game sends only for a quest offered or taken:")
    a("such data is marked \"server\" (exact, from `local/quests-seen.json`). The rest comes from the wiki and the forum")
    a("(`reference/quests/research-en.json`, kept by hand; \"uncertain\" means a weak source), else \"no data\": it is filled")
    a("in once the bot sees the quest. Make changes in the generator and the data files, not here.")
    a("")
    a(f"Quests in the list: {sum(len(v) for v in rows.values())}: from the server {stats['server']}, from the wiki/forum "
      f"{stats['wiki/forum']}, no data {stats['no data']}; internal ones (placeholders, tests) not shown: "
      f"{stats['internal']}.")
    a("")
    a("How to read: **Lvl**: from which level the quest giver offers it; **Tasks**: what to do (separated by \";\", \"in")
    a("order\" means one after another); **Where and how**: maps, where the NPCs and resources come from, special cases")
    a("(in detail in the sections below). Assembly resources and where to get them: `docs/CRAFT.md`.")
    a("")
    a("## Sections")
    a("")
    for lo, hi, t in SERIES:
        if rows.get(t):
            a(f"- [{t}](quests/{slug(lo, hi)}.md) — {len(rows[t])}")
    a(f"- [Special cases](#{anchor('Special cases')})")
    a(f"- [NPCs: where they live, where they come from, what drops](#{anchor('NPCs: where they live, where they come from, what drops')})")
    a("")
    os.makedirs(SERIES_DIR, exist_ok=True)
    for lo, hi, t in SERIES:
        if not rows.get(t):
            continue
        f = [f"# {t}", "", "Part of the [quest](../QUESTS.md) reference (how to read, special cases and NPCs are there). "
             "Generated by `tools/quest_doc.py`; do not edit here.", ""]
        if t.startswith("Quests 0–2 999"):
            f += ["Most conditions here come from the old quest system (fan wiki, 2011–2012): the game does not give many "
                  "of them now; only \"server\" ones are exact.", ""]
        f += ["| No. | Title | Type | Lvl | Tasks | Reward | Where and how | Data from |",
              "|---|---|---|---|---|---|---|---|"]
        for row in rows[t]:
            f.append("| " + " | ".join([str(row[0])] + [cell(x) if j != 0 else x for j, x in enumerate(row[1:])]) + " |")
        f.append("")
        open(os.path.join(SERIES_DIR, slug(lo, hi) + ".md"), "w", encoding="utf-8").write("\n".join(f))
    a("## Special cases")
    a("")
    for c in notes.get("cases", []):
        a(f"**{c['title']}.** {c['text']}" + (f" <sub>({c['source']})</sub>" if c.get("source") else ""))
        a("")
    a("## NPCs: where they live, where they come from, what drops")
    a("")
    a("\"Seen by the bot\": maps where the bot met the NPC (`reference/maps/npc-maps.json`); \"Drops\": Assembly resources")
    a("for which this NPC is named as a source (`docs/CRAFT.md`).")
    a("")
    a("| NPC | Seen by the bot | Where it comes from | Drops | Note |")
    a("|---|---|---|---|---|")
    for n in all_npcs:
        note = note_of(n)
        where = ", ".join(sorted(seen_on.get(n, set()), key=map_order)) or note.get("maps", "") or "—"
        if seen_on.get(n) and note.get("maps"):
            where += "; " + note["maps"]
        d = [names.get(x, x) for x in drops(n)]
        if note.get("drops"):
            d.insert(0, note["drops"])
        a("| " + " | ".join(cell(x) for x in (n, where, note.get("spawn", "own spawn on the map"), "; ".join(d) or "—",
                                               note.get("source", ""))) + " |")
    a("")
    open(OUT, "w", encoding="utf-8").write("\n".join(w))
    print(f"{sum(len(v) for v in rows.values())} quests ({dict(stats)}), {len(all_npcs)} NPCs → {OUT}")


def slug(lo, hi):
    return f"{lo}-plus" if hi >= 10 ** 9 else f"{lo}-{hi - 1}"


def map_order(name):
    m = re.match(r"(\d+)-(\d+)", name)
    return (int(m.group(1)), int(m.group(2)), name) if m else (99, 0, name)


def anchor(s):
    s = s.lower()
    s = re.sub(r"[^\w\- ]", "", s)
    return s.replace(" ", "-")


if __name__ == "__main__":
    main(*sys.argv[1:])
