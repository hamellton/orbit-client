#!/usr/bin/env python3
"""Item reference from a site recon (scripts/site-recon.sh → local/recon/<date>-<account>/) and the game's item texts
(reference/maps/item-names-en.json, the English descriptions from resource_items.xml on the CDN): docs/ITEMS.md — every shop tab with price, currency, limit and stats, the hourly
auction's lots, the new account's hangar, and docs/items/<group>.md, every item the game names, marked where it is sold.

The site pages are in the recon account's language; what goes into the docs is English: item names by their id,
stats from the game's English descriptions, the site's labels through reference/maps/site-labels-ru.json.

    python3 -I tools/items_doc.py <recon dir> [<repo root>] [resource_items.xml]
"""
import collections
import glob
import html
import json
import os
import re
import sys
import urllib.request

CDN = "https://darkorbit-22.bpsecure.com/spacemap/templates/en/resource_items.xml"
CYR = re.compile(r"[\u0400-\u04FF]")

TABS = [
    ("Ships", "Ships"), ("Laser", "Lasers and bundles"), ("Generator", "Generators"), ("Drones", "Drones"),
    ("Ammo", "Ammunition"), ("Booster", "Boosters"), ("PetGear", "Pet gear"), ("PetProtocols", "Pet protocols"),
    ("ShipModel", "Ship models"), ("Customization", "Designs and decorations"), ("Specials", "Special offers"),
]
# tabs whose descriptions are short stats worth keeping
DESCRIBED = {"Laser", "Generator", "Drones", "Ammo", "Booster", "PetGear", "PetProtocols"}
GROUPS = [
    ("equipment", "Equipment: lasers, generators, CPUs, rocket launchers, modules", ("equipment_",)),
    ("ships", "Ships and their designs", ("ship_",)),
    ("drones", "Drones, drone designs, formations", ("drone_",)),
    ("ammunition", "Ammunition: batteries, rockets, mines", ("ammunition_",)),
    ("resources", "Resources", ("resource_",)),
    ("boosters", "Boosters", ("booster_",)),
    ("pet", "Pet: gear, protocols, designs", ("pet_",)),
    ("recipes", "Recipes and blueprints", ("recipe_", "bpk_")),
    ("packages", "Bundles and offers", ("package_", "deal_", "event")),
    ("other", "Other", ()),
]
CURRENCY = {"virtual": "credits", "real": "uridium"}


def shop(recon):
    dec = json.JSONDecoder()
    out = collections.OrderedDict()
    for tab, _ in TABS:
        files = glob.glob(os.path.join(recon, "*internalDock" + tab + ".html"))
        if not files:
            continue
        s = open(files[0], encoding="utf-8").read()
        m = re.search(r"itemData\s*:\s*", s)
        if not m:
            continue
        data, _ = dec.raw_decode(s[m.end():])
        out[tab] = data
    return out


def text(s):
    s = re.sub(r"<script.*?</script>", " ", s or "", flags=re.S)
    s = html.unescape(re.sub(r"<[^>]+>", " ", s))
    return " ".join(s.split())


def stats(desc):
    """Only the figures of a shop text: the short clauses holding a number (damage, %, slots), at most four."""
    out = []
    for clause in re.split(r"\.\s+|[;!?,(]\s+|\)\s*", desc):
        clause = clause.strip(" .")
        if re.search(r"\d", clause) and not re.search(r"%[A-Z]", clause) and len(clause) <= 70:
            out.append(clause)
        if len(out) == 4:
            break
    if not out:
        m = re.search(r"\b(one|two|three|\d+)\s+slots?\b", desc)
        out = [m.group(0)] if m else []
    return "; ".join(out)


def ship_stats(desc, labels):
    rows = re.findall(r'<td class="label">([^<]+)</td>\s*<td class="firstColumn">\s*([^<]*?)\s*</td>', desc or "")
    return ", ".join("%s %s" % (labels.get(k.strip(), k.strip()), v.strip()) for k, v in rows if v.strip())


def game_texts(local=None):
    """items_<id>_<field> from the game's English resource_items.xml (a local copy, else the CDN)."""
    try:
        if local:
            s = open(local, encoding="utf-8").read()
        else:
            req = urllib.request.Request(CDN, headers={"User-Agent": "Mozilla/5.0"})
            s = urllib.request.urlopen(req, timeout=300).read().decode("utf-8")
    except OSError as e:
        print("no game texts (%s): stats left out" % e)
        return {}
    return {k: " ".join(v.split()) for k, v in
            re.findall(r'<item name="items_([^"]+)"><!\[CDATA\[(.*?)\]\]></item>', s, re.S)}


def loot_of(key, v):
    """The item's id; a package keeps its own key (what it holds is {@code contents})."""
    loot = (v.get("imageVars") or {}).get("loot_id") or key
    return key if key.startswith("package_") else loot


def contents(key, v):
    loot = (v.get("imageVars") or {}).get("loot_id") or ""
    return loot if key.startswith("package_") and loot and loot != key else ""


def price(v):
    if v.get("isPaymentItem") or v.get("price") is None:
        return "real money" if v.get("isPaymentItem") else "—"
    p = "{:,}".format(int(v["price"])).replace(",", " ")
    return "%s %s" % (p, CURRENCY.get(v.get("currency"), v.get("currency") or ""))


def cell(s):
    return (s or "").replace("|", "/").strip()


def auction(recon):
    files = glob.glob(os.path.join(recon, "*internalAuction*.html"))
    if not files:
        return [], ""
    s = open(files[0], encoding="utf-8").read()
    rows = re.findall(
        r'itemKey="(item_\w+?_\d+)".*?auction_item_name_col">\s*(.*?)\s*</td>.*?auction_item_type">\s*(.*?)\s*</td>'
        r'.*?auction_item_highest"[^>]*>\s*(.*?)\s*</td>.*?auction_item_current">\s*(.*?)\s*</td>'
        r'.*?auction_item_instant">\s*([^<]*?)\s*<.*?_lootId" value="([^"]*)".*?_instantBuy" value="([^"]*)"', s, re.S)
    left = re.search(r"var counterHour\s*=\s*\{\s*second:\s*(\d+),\s*minute:\s*(\d+)", s)
    when = "%s:%s left in the hour" % (left.group(2), left.group(1).zfill(2)) if left else ""
    return rows, when


def hangar(recon):
    out = []
    for f in sorted(glob.glob(os.path.join(recon, "hangar-[0-9]*.json"))):
        h = json.load(open(f, encoding="utf-8"))
        d = h.get("data", {})
        ids = d.get("map", {}).get("lootIds", [])
        for i in d.get("ret", {}).get("items", []):
            loot = ids[i["L"]] if isinstance(i.get("L"), int) and i["L"] < len(ids) else "?"
            where = "on the ship" if i.get("EQH") else "in stock"
            out.append((loot, i.get("Q"), where))
    return out


def main(recon, root=".", local=None):
    names = json.load(open(os.path.join(root, "reference/maps/item-names-en.json"), encoding="utf-8"))
    labels = json.load(open(os.path.join(root, "reference/maps/site-labels-ru.json"), encoding="utf-8"))
    texts = game_texts(local)

    def name(loot, site=""):
        """The item's English name by its id; the site's own name only when it is not in Russian."""
        n = names.get(loot) or texts.get(loot + "_fullname", "")
        if n and not n.startswith("{"):
            return n
        return site if site and not CYR.search(site) else loot

    def label(s):
        return labels.get((s or "").strip(), s)

    def described(loot):
        d = texts.get(loot + "_description", "")
        return "" if d.startswith("{") else stats(text(d))
    tabs = shop(recon)
    lots, when = auction(recon)
    sold = {}
    for tab, data in tabs.items():
        for key, v in data.items():
            sold.setdefault(loot_of(key, v), "shop: " + price(v))
    for key, lot, typ, lead, cur, inst, loot, can in lots:
        sold.setdefault(loot, "auction")
        if sold[loot].startswith("shop"):
            sold[loot] += "; auction"
    # the recon folder is <date>-<account>: only the date goes into the doc (docs name no account)
    date = os.path.basename(os.path.normpath(recon))[:10]

    lines = ["# Items: shop, auction, hangar", "",
             "Generated by `scripts/update-items-doc.sh` from the site recon of `%s` (`scripts/site-recon.sh`, read only) and the"
             " game's texts (`reference/maps/item-names-en.json`, English descriptions from `resource_items.xml`). Prices are as"
             " one account's shop showed them; \"real money\" means an item sold for real money. The full catalogue of every"
             " game item is `docs/items/` (below)." % date, ""]
    lines += ["## Contents", ""]
    for tab, title in TABS:
        if tab in tabs:
            lines.append("- [%s](#%s) — %d" % (title, title.lower().replace(" ", "-"), len(tabs[tab])))
    lines += ["- [Auction, every hour](#auction-every-hour) — %d" % len(lots), "- [A new account's hangar](#a-new-accounts-hangar)",
              "- [Catalogue of every game item](#catalogue-of-every-game-item)", ""]
    for tab, title in TABS:
        if tab not in tabs:
            continue
        lines += ["## " + title, ""]
        if tab == "Ships":
            lines += ["| Ship | Id | Price | Stats |", "|---|---|---|---|"]
            for key, v in tabs[tab].items():
                lines.append("| %s | `%s` | %s | %s |" % (cell(name(loot_of(key, v), v.get("name"))), loot_of(key, v), price(v),
                                                         cell(ship_stats(v.get("description"), labels))))
        else:
            head = "| Item | Id | Price | Limit |" + (" Stats |" if tab in DESCRIBED else "")
            lines += [head, "|---|---|---|---|" + ("---|" if tab in DESCRIBED else "")]
            for key, v in tabs[tab].items():
                limit = v.get("maxAmount") or ""
                if v.get("dailyLimitMax"):
                    limit = "%s a day" % v["dailyLimitMax"]
                inside = contents(key, v)
                ident = "`%s`" % loot_of(key, v) + (" (holds `%s`)" % inside if inside else "")
                row = "| %s | %s | %s | %s |" % (cell(name(loot_of(key, v), v.get("name"))), ident, price(v), limit)
                if tab in DESCRIBED:
                    site = stats(text(v.get("description")))
                    row += " %s |" % cell(described(loot_of(key, v)) or described(inside) or ("" if CYR.search(site) else site))
                lines.append(row)
        lines.append("")
    lines += ["## Auction, every hour", "",
              "Bids are in credits; \"buy now\" is in uridium (the shop price). Page snapshot %s%s. How the auction works:"
              " `docs/recon/SHOP-AUCTION.md`." % (date, ", " + when if when else ""), "",
              "| Lot | Id | Section | Current bid | Buy now, uri |", "|---|---|---|---|---|"]
    for key, lot, typ, lead, cur, inst, loot, can in lots:
        lines.append("| %s | `%s` | %s | %s | %s |" % (cell(name(loot, lot)), loot, cell(label(typ)),
                                                     "none" if cur.strip() in ("0", "") else cur, inst if can == "1" else "no"))
    lines += ["", "## A new account's hangar", "", "What the account had on the recon day (`getHangar`).", "",
              "| Item | Id | Where | Amount |", "|---|---|---|---|"]
    for loot, q, where in hangar(recon):
        lines.append("| %s | `%s` | %s | %s |" % (cell(names.get(loot, "")), loot, where, q or 1))
    lines += ["", "## Catalogue of every game item", "",
              "Every item the game names (%d), by group; each with where it is sold according to this recon." % len(names), ""]
    grouped = collections.OrderedDict((g, []) for g, _, _ in GROUPS)
    for loot in sorted(names):
        for g, _, prefixes in GROUPS:
            if not prefixes or loot.startswith(prefixes):
                grouped[g].append(loot)
                break
    os.makedirs(os.path.join(root, "docs/items"), exist_ok=True)
    for g, title, _ in GROUPS:
        lines.append("- [%s](items/%s.md) — %d" % (title, g, len(grouped[g])))
        body = ["# " + title, "", "From `docs/ITEMS.md` (generated by `scripts/update-items-doc.sh`, recon %s)." % date, "",
                "| Name | Id | Where to get it |", "|---|---|---|"]
        for loot in grouped[g]:
            body.append("| %s | `%s` | %s |" % (cell(names[loot]), loot, sold.get(loot, "")))
        with open(os.path.join(root, "docs/items/%s.md" % g), "w", encoding="utf-8") as f:
            f.write("\n".join(body) + "\n")
    with open(os.path.join(root, "docs/ITEMS.md"), "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")
    print("docs/ITEMS.md: %d shop items, %d lots; docs/items: %d items" % (
        sum(len(d) for d in tabs.values()), len(lots), len(names)))


if __name__ == "__main__":
    main(*sys.argv[1:])
