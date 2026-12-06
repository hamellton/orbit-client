#!/usr/bin/env python3
"""The craft reference docs/CRAFT.md: every Assembly recipe the client knows (its ItemDataProvider.as, decompiled),
what it gives, what one build costs, how long it takes and how often it may be built; then every ingredient with where
it comes from. Names and short effects come from the game's texts (resource_items.xml on the CDN); where an ingredient
comes from is kept by hand in reference/craft/sources-en.json (the game's texts mostly do not say).

    tools/craft_doc.py [ItemDataProvider.as] [lang] [resource_items.xml]
"""
import glob
import json
import re
import sys
import urllib.request
from collections import defaultdict

CDN = "https://darkorbit-22.bpsecure.com/spacemap/templates/%s/resource_items.xml"
SOURCES = "reference/craft/sources-en.json"
OUT = "docs/CRAFT.md"

USING = {
    "ALWAYS_USABLE": "",
    "USABLE_ONCE": "once",
    "USABLE_ONCE_PER_SCHEDULE": "once per event",
    "USABLE_LIMIT_PER_SCHEDULE": "up to {n} times per event",
}
VISIBLE = {
    "ALWAYS_VISIBLE": "always",
    "ON_SCHEDULE": "during an event",
    "ONLY_WHEN_OWNED": "when the blueprint is owned",
}

# sections by the first result's loot id, the first match wins
SECTIONS = [
    ("Ships", lambda i: i.startswith("ship_") and "_design_" not in i),
    ("Ship designs", lambda i: i.startswith("ship_")),
    ("Drones and their designs", lambda i: i.startswith("drone_")),
    ("Lasers", lambda i: i.startswith("equipment_weapon_laser")),
    ("Rocket launchers", lambda i: i.startswith("equipment_weapon_rocketlauncher")),
    ("Generators", lambda i: i.startswith("equipment_generator")),
    ("Ship upgrade modules", lambda i: i.startswith("equipment_shipupgrade")),
    ("CPUs and extras", lambda i: i.startswith("equipment_extra")),
    ("Other equipment", lambda i: i.startswith("equipment_")),
    ("Laser ammunition", lambda i: i.startswith("ammunition_laser")),
    ("Rockets, mines and other ammunition", lambda i: i.startswith("ammunition_")),
    ("Item upgrades (levels)", lambda i: i.startswith("upgrade_")),
    ("Resources and ores", lambda i: i.startswith("resource_")),
    ("Pet", lambda i: i.startswith("pet_") or "pet" in i.split("_")[0]),
    ("Boosters", lambda i: i.startswith("booster")),
    ("Other", lambda i: True),
]


def parse_recipes(path):
    """The recipes in the client's ItemDataProvider: a RecipeAttributes object filled line by line up to its
    items["<id>"] = …; parts (BuildPart) go to its result or to a cost level (RecipeCosts)."""
    objs = {}
    recipes = {}
    rec = None
    rvar = None
    for line in open(path, encoding="utf-8"):
        line = line.strip()
        m = re.match(r'(\w+) = new (RecipeAttributes|BuildPart|RecipeCosts)\(\);', line)
        if m:
            var, kind = m.groups()
            if kind == "RecipeAttributes":
                rvar = var
                rec = {"result": [], "costs": [], "targets": []}
                objs[var] = rec
            elif kind == "BuildPart":
                objs[var] = {"item": None, "amount": 0}
            else:
                objs[var] = {"level": 0, "time": 0, "parts": []}
            continue
        if rec is None:
            continue
        m = re.match(r'(\w+)\.(\w+) = (.+);$', line)
        if m:
            var, field, value = m.groups()
            o = objs.get(var)
            if o is None:
                continue
            v = value.strip('"')
            if field == "lootID":
                o["item"] = v
            elif field == "ammount":
                o["amount"] = float(v)
            elif field == "level" and "parts" in o:
                o["level"] = int(float(v))
            elif field == "buildTimeSec":
                o["time"] = int(float(v))
            elif o is rec and field in ("usingStrategy", "visibility", "lootId"):
                rec[field] = v
            elif o is rec and field in ("maxUses", "costScalingFactor"):
                rec[field] = float(v)
            continue
        m = re.match(r'(\w+)\.(result|parts|costs|targets)\.push\((.+)\);$', line)
        if m:
            var, field, arg = m.groups()
            o = objs.get(var)
            if field == "targets" and o is rec:
                rec["targets"].append(arg.strip('"'))
            elif o is not None and arg in objs:
                o[field].append(objs[arg])
            continue
        m = re.match(r'items\["([^"]+)"\] = ', line)
        if m and rec is not None and objs.get(rvar) is rec:
            rid = m.group(1)
            if rec.get("lootId") == rid and rid.startswith(("recipe_", "upgrade_upgrade")):
                recipes[rid] = rec
            rec = None
    return recipes


def texts(lang, local=None):
    if local:  # a copy downloaded before (the CDN is slow now and then)
        text = open(local, encoding="utf-8").read()
    else:
        req = urllib.request.Request(CDN % lang, headers={"User-Agent": "Mozilla/5.0"})
        text = urllib.request.urlopen(req, timeout=300).read().decode("utf-8")
    out = {}
    for key, value in re.findall(r'<item name="items_([^"]+)"><!\[CDATA\[(.*?)\]\]></item>', text, re.S):
        out[key] = " ".join(value.split())
    return out


def num(x):
    x = int(x) if float(x).is_integer() else x
    return f"{x:,}".replace(",", " ") if isinstance(x, int) else str(x)


def clock(sec):
    if sec < 60:
        return f"{sec} s"
    if sec < 3600:
        return f"{sec // 60} min" + (f" {sec % 60} s" if sec % 60 else "")
    h, m = divmod(sec // 60, 60)
    return f"{h} h" + (f" {m} min" if m else "")


def cell(s):
    return s.replace("|", "\\|").replace("\n", " ")


def main(provider=None, lang="en", local=None):
    provider = provider or sorted(glob.glob("reference/decompiled/*/main/scripts/net/bigpoint/darkorbit/items/"
                                            "ItemDataProvider.as"))[-1]
    build = provider.split("/")[2]
    recipes = {k: v for k, v in parse_recipes(provider).items() if "recipe-test" not in k}
    t = texts(lang, local)
    try:
        sources = json.load(open(SOURCES, encoding="utf-8"))
    except FileNotFoundError:
        sources = {}

    def name(i):
        n = t.get(f"{i}_fullname")
        if n and not n.startswith("{"):
            return n
        if i == "currency_credits":
            return "credits"
        if i == "currency_uridium":
            return "uridium"
        return i

    def short(i):
        s = t.get(f"{i}_short", "")
        return "" if s.startswith("{") else s

    makers = defaultdict(list)  # item → recipes that give it
    users = defaultdict(list)  # item → recipes that take it
    for rid, r in recipes.items():
        for p in r["result"]:
            makers[p["item"]].append(rid)
        for c in r["costs"][:1]:
            for p in c["parts"]:
                users[p["item"]].append(rid)

    def gives(r):
        parts = defaultdict(float)
        for p in r["result"]:
            parts[p["item"]] += p["amount"]
        return parts

    def price(c):
        return ", ".join(f"{name(p['item'])} ×{num(p['amount'])}" for p in c["parts"]) or "—"

    def rules(r):
        use = USING.get(r.get("usingStrategy", ""), r.get("usingStrategy", ""))
        use = use.format(n=num(r.get("maxUses", 0)))
        vis = VISIBLE.get(r.get("visibility", ""), r.get("visibility", ""))
        return ", ".join(x for x in (vis, use) if x)

    def title(rid, r):
        g = gives(r)
        items = list(g)
        if r["targets"]:  # an upgrade of the listed items
            return "Upgrade: " + ", ".join(name(x) for x in r["targets"][:4]) + (
                " …" if len(r["targets"]) > 4 else "")
        if len(items) == 1:
            n = g[items[0]]
            return name(items[0]) + (f" ×{num(n)}" if n != 1 else "")
        return name(rid)

    by = defaultdict(list)
    for rid, r in recipes.items():
        first = r["result"][0]["item"] if r["result"] else rid
        sec = next(s for s, f in SECTIONS if f(first))
        by[sec].append((rid, r))

    out = []
    w = out.append
    w("# Assembly (crafting): every recipe and where to get the resources")
    w("")
    w(f"Generated by `tools/craft_doc.py` from client {build} (`ItemDataProvider.as`: recipes, prices, times) and the game's texts")
    w("(`resource_items.xml`: names and short effects); where to get resources: `reference/craft/sources-en.json` (kept")
    w("by hand). Update: `scripts/update-craft-doc.sh` (after decompiling a new client). Make changes in the generator and")
    w("in the sources file, not here.")
    w("")
    w("How to read:")
    w("- **Price**: for one build. For recipes with levels (item upgrades): the first level's price and the number of levels.")
    w("- **When**: \"always\": the recipe is always in the Assembly; \"during an event\": only while an event or its schedule runs;")
    w("  \"when the blueprint is owned\": shown once the blueprint is owned. \"Once\", \"once per event\", \"up to N times\": how")
    w("  often it may be built.")
    w("- The client also knows past events' recipes: \"during an event\" means it may not be in the Assembly right now.")
    w("- What an account owns and what is available now, the game sends at login (`AssemblyRecipeContentModule`).")
    w("")
    w("## Sections")
    w("")
    order = [s for s, _ in SECTIONS if by.get(s)]
    for s in order:
        w(f"- [{s}](#{anchor(s)}) — {len(by[s])}")
    w(f"- [Resources: where to get them](#{anchor('Resources: where to get them')})")
    w("")
    for s in order:
        w(f"## {s}")
        w("")
        w("| You get | Effect | Price | Time | When |")
        w("|---|---|---|---|---|")
        rows = []
        for rid, r in by[s]:
            g = list(gives(r))
            eff = short(g[0]) if len(g) == 1 and not r["targets"] else ""
            costs = sorted(r["costs"], key=lambda c: c["level"])
            if not costs:
                continue
            c0 = costs[0]
            p = price(c0)
            if len(costs) > 1:
                p = f"lvl {c0['level']}: {p}; … lvl {costs[-1]['level']}: {price(costs[-1])} ({len(costs)} levels)"
            rows.append((title(rid, r), eff, p, clock(c0["time"]) if c0["time"] else "—", rules(r), rid))
        for row in sorted(rows, key=lambda x: x[0].lower()):
            w("| " + " | ".join(cell(x) for x in (row[0] + f" <sub>`{row[5]}`</sub>",) + row[1:5]) + " |")
        w("")

    w("## Resources: where to get them")
    w("")
    w("Every resource that goes into recipes: where to get it, how many recipes need it and whether it can be built itself.")
    w("\"Not confirmed\": no reliable source was found; the best lead is given.")
    w("")
    w("| Resource | Where to get it | Used in recipes | Built by recipe |")
    w("|---|---|---|---|")
    for i in sorted(users, key=lambda i: (i.split("_")[0] != "resource", name(i).lower())):
        if not i.startswith(("resource_", "currency_")):
            continue
        src = sources.get(i, {})
        where = src.get("where", "") or "not confirmed"
        if src.get("event"):
            where = f"**{src['event']}.** " + where
        if src.get("confidence") == "low":
            where += " (uncertain)"
        url = next((u.strip() for u in src.get("source", "").split(";") if u.strip().startswith("http")), None)
        if url:
            where += f" <sub>[source]({url})</sub>"
        made = ", ".join(sorted({name(x) for x in makers.get(i, [])}))[:120]
        w("| " + " | ".join(cell(x) for x in (f"{name(i)} <sub>`{i}`</sub>", where, str(len(users[i])),
                                               made or "—")) + " |")
    w("")
    w("### Items in prices that are bought or built themselves")
    w("")
    w("Ships, equipment and ammunition spent in recipes (upgrades, building something stronger).")
    w("")
    w("| Item | Built by recipe | Used in recipes |")
    w("|---|---|---|")
    for i in sorted(users, key=lambda i: name(i).lower()):
        if i.startswith(("resource_", "currency_")):
            continue
        made = ", ".join(sorted({name(x) for x in makers.get(i, [])})) or "shop, rewards"
        w("| " + " | ".join(cell(x) for x in (f"{name(i)} <sub>`{i}`</sub>", made, str(len(users[i])))) + " |")
    w("")
    open(OUT, "w", encoding="utf-8").write("\n".join(out))
    print(f"{len(recipes)} recipes, {len(users)} ingredients → {OUT}")


def anchor(s):
    s = s.lower()
    s = re.sub(r"[^\w\- ]", "", s)
    return s.replace(" ", "-")


if __name__ == "__main__":
    main(*sys.argv[1:])
