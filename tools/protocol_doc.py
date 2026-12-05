#!/usr/bin/env python3
"""Generates the game protocol reference in docs/api/protocol/ from reference/protocol/ (newest meta wins).

Usage: python3 tools/protocol_doc.py [seen.tsv | session-report.txt]

Inputs:
  reference/protocol/meta-*.json, packets-*.json   - the client's packets (newest build), older builds for old ids
  */src/main/java (not the generated classes)      - where the bot uses each packet
  seen.tsv (optional)                              - packets seen live: «name<TAB>c2s<TAB>s2c» per type, every
                                                     recording decoded by its own client build (see docs/api/protocol/README.md);
                                                     or the older `session-report` output (less exact: old ids)
Outputs (overwritten):
  docs/api/protocol/index.md      - every packet: id, kind, direction, parent, fields, used by the bot, seen live
  docs/api/protocol/requests.md   - *Request types (client -> server), full detail
  docs/api/protocol/commands.md   - *Command types (server -> client), full detail
  docs/api/protocol/modules.md    - *Module types (nested data), full detail
  docs/api/protocol/other.md      - the rest, full detail
  docs/api/protocol/constants.md  - every constant (enum values) by packet
  docs/api/protocol/schema.json   - the same, machine readable
The hand-written overview (encoding, framing, login) is docs/api/protocol/README.md (not generated).
"""
import collections
import glob
import json
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
REF = os.path.join(ROOT, "reference", "protocol")
OUT = os.path.join(ROOT, "docs", "api", "protocol")

PRIM_WIDTH = {"int": 32, "short": 16, "byte": 8}
WIRE = {
    "int": "int32 BE (4 байта)",
    "short": "int16 BE (2 байта)",
    "byte": "int8 (1 байт)",
    "boolean": "bool (1 байт: 0/1)",
    "double": "float64 BE (8 байт)",
    "float": "float32 BE (4 байта)",
    "utf": "строка: u16 длина + UTF-8",
}
LEN = {"Byte": "u8", "Short": "int16", "Int": "int32"}


def newest_meta():
    metas = sorted(glob.glob(os.path.join(REF, "meta-*.json")))
    return json.load(open(metas[-1], encoding="utf-8")), metas


def load_packets(name):
    return json.load(open(os.path.join(REF, name), encoding="utf-8"))


def kind_of(name):
    for k in ("Request", "Command", "Module"):
        if name.endswith(k):
            return k
    return "other"


def rotation(w, prim):
    s = w.get("shiftOperationFromClientToServer")
    if not s:
        return 0
    width = PRIM_WIDTH.get(prim)
    if not width:
        return None
    n = s["amount"] % width
    return n if s["direction"] == "left" else (width - n) % width


def scan_usage(names):
    """name -> {"files": set, "new": bool, "handled": bool} from the bot's own sources."""
    use = {}
    word = re.compile(r"\b[A-Z][A-Za-z0-9_]*\b")
    wanted = set(names)
    for path in glob.glob(os.path.join(ROOT, "*", "src", "main", "java", "**", "*.java"), recursive=True):
        rel = os.path.relpath(path, ROOT)
        if rel.startswith("protocol-gen") or "/build/" in rel:
            continue
        text = open(path, encoding="utf-8", errors="replace").read()
        found = wanted.intersection(word.findall(text))
        for n in found:
            u = use.setdefault(n, {"files": set(), "new": False, "handled": False})
            u["files"].add(os.path.basename(path)[:-5])
            if re.search(r"new\s+(?:orbit\.protocol\.gen\.)?" + n + r"\s*\(", text):
                u["new"] = True
            if re.search(r"(instanceof|case)\s+(?:orbit\.protocol\.gen\.)?" + n + r"\b", text):
                u["handled"] = True
    return use


def observed_counts(report, id_to_name_old):
    """name -> {"c2s": n, "s2c": n} from a session-report output; unknown ids named by older builds."""
    if not report or not os.path.exists(report):
        return {}, None
    lines = open(report, encoding="utf-8", errors="replace").read().splitlines()
    if any("\t" in ln for ln in lines[1:3]):
        # «name<TAB>client→server<TAB>server→client» — every recording decoded by its own build (exact)
        out, total = {}, (lines[0] if lines and lines[0].startswith("==") else None)
        for ln in lines:
            parts = ln.split("\t")
            if len(parts) == 3 and parts[1].isdigit():
                out[parts[0]] = {"c2s": int(parts[1]), "s2c": int(parts[2])}
        return out, total
    total = None
    allc, c2s = collections.Counter(), collections.Counter()
    section = None
    row = re.compile(r"^\s+(\d+)\s+(\S+)\s*$")
    for ln in lines:
        if ln.startswith("== Total:"):
            section = "all"
            total = ln
            continue
        if ln.startswith("Client → server"):
            section = "c2s"
            continue
        if ln.startswith("Server → client"):
            section = None
            continue
        m = row.match(ln)
        if m and section:
            n, name = int(m.group(1)), m.group(2)
            if name.startswith("?"):
                try:
                    name = id_to_name_old.get(int(name[1:]), name)
                except ValueError:
                    pass
            (allc if section == "all" else c2s)[name] += n
    out = {}
    for name, n in allc.items():
        out[name] = {"c2s": c2s.get(name, 0), "s2c": max(0, n - c2s.get(name, 0))}
    for name, n in c2s.items():
        out.setdefault(name, {"c2s": n, "s2c": 0})
    return out, total


def direction(name, kind, seen):
    s = seen.get(name)
    if s and s["c2s"] and s["s2c"]:
        return "оба направления (наблюдалось)"
    if s and s["c2s"]:
        return "клиент → сервер (наблюдалось)"
    if s and s["s2c"]:
        return "сервер → клиент (наблюдалось)"
    return {
        "Request": "клиент → сервер (по имени)",
        "Command": "сервер → клиент (по имени)",
        "Module": "вложенный модуль (внутри других пакетов)",
    }.get(kind, "не определено (нет в записях, имя не говорит)")


def anchor(name):
    return name.lower()


def file_of(kind):
    return {"Request": "requests.md", "Command": "commands.md", "Module": "modules.md"}.get(kind, "other.md")


def main():
    meta, metas = newest_meta()
    packets = load_packets(meta["packets"])
    by_name = {p["name"]: p for p in packets}
    lower = {p["name"].lower(): p["name"] for p in packets}
    # older builds: their ids, to name packets seen in older recordings
    id_to_name_old = {}
    for f in sorted(glob.glob(os.path.join(REF, "packets-*.json"))):
        for p in json.load(open(f, encoding="utf-8")):
            id_to_name_old.setdefault(p["id"], p["name"])
    for p in packets:
        id_to_name_old[p["id"]] = p["name"]
    seen, total = observed_counts(sys.argv[1] if len(sys.argv) > 1 else None, id_to_name_old)
    use = scan_usage(by_name.keys())

    def ref_type(t):
        """A declared AS3 type -> (shown text, packet name or None)."""
        if t is None:
            return "?", None
        if t.startswith("vector.<") and t.endswith(">"):
            inner = t[8:-1]
            n = lower.get(inner)
            return ("Vector.<" + (n or inner) + ">"), n
        n = lower.get(t)
        return (n or t), n

    # who contains whom
    contained_in = collections.defaultdict(set)
    children = collections.defaultdict(list)
    for p in packets:
        if p["base"] != "IModule":
            children[p["base"]].append(p["name"])
        for f in p["fields"]:
            _, n = ref_type(f["type"])
            if n:
                contained_in[n].add(p["name"])

    def link(n):
        k = kind_of(n)
        return "[{0}]({1}#{2})".format(n, file_of(k), anchor(n))

    schema = []
    detail = collections.defaultdict(list)
    consts = []
    for p in sorted(packets, key=lambda x: x["name"].lower()):
        name, kind = p["name"], kind_of(p["name"])
        decl = {f["name"]: f["type"] for f in p["fields"]}
        u = use.get(name)
        s = seen.get(name)
        direc = direction(name, kind, seen)
        wire = []
        for i, w in enumerate(p["writeBody"], 1):
            t = w.get("type") or w.get("type:")
            entry = {"order": i, "name": w["name"], "wire": t}
            if t == "super_call":
                entry["note"] = "поля родителя " + p["base"]
            elif t == "submodule":
                shown, n = ref_type(decl.get(w["name"]))
                entry["module"] = n or shown
            elif t == "arrayOfModules":
                shown, n = ref_type(decl.get(w["name"]))
                entry["module"] = n or shown
                entry["length"] = LEN.get(w.get("length_type"), w.get("length_type"))
            elif t == "arrayOfPrimitives":
                entry["element"] = w.get("subType")
                entry["length"] = LEN.get(w.get("length_type"), w.get("length_type"))
                r = rotation(w, w.get("subType"))
                if r:
                    entry["rotateLeft"] = r
            else:
                r = rotation(w, t)
                if r:
                    entry["rotateLeft"] = r
            if w["name"] in decl:
                entry["as3Type"] = decl[w["name"]]
            wire.append(entry)
        written = {w["name"] for w in p["writeBody"]}
        unwritten = [f for f in p["fields"] if f["name"] not in written]
        rec = {
            "id": p["id"], "name": name, "kind": kind, "direction": direc, "parent": None if p["base"] == "IModule" else p["base"],
            "subtypes": sorted(children.get(name, [])), "fields": wire,
            "declaredNotWritten": [{"name": f["name"], "as3Type": f["type"]} for f in unwritten],
            "constants": p["constants"], "containedIn": sorted(contained_in.get(name, [])),
            "usedByBot": sorted(u["files"]) if u else [], "botCreates": bool(u and u["new"]), "botHandles": bool(u and u["handled"]),
            "seen": s or {"c2s": 0, "s2c": 0},
        }
        schema.append(rec)
        for c in p["constants"]:
            consts.append((name, c))

        # detail section
        L = detail[file_of(kind)]
        L.append('<a id="{0}"></a>\n### {1}\n'.format(anchor(name), name))
        L.append("| | |\n|---|---|")
        L.append("| id | `{0}` (int16; сборка {1}) |".format(p["id"], meta["build"]))
        L.append("| направление | {0} |".format(direc))
        if rec["parent"]:
            L.append("| родитель | {0} |".format(link(rec["parent"]) if rec["parent"] in by_name else rec["parent"]))
        if rec["subtypes"]:
            L.append("| наследники | {0} |".format(", ".join(link(c) for c in rec["subtypes"])))
        if rec["containedIn"]:
            shown = sorted(rec["containedIn"])
            more = "" if len(shown) <= 25 else " … и ещё {0}".format(len(shown) - 25)
            L.append("| встречается внутри | {0}{1} |".format(", ".join(link(c) for c in shown[:25]), more))
        if s and (s["c2s"] or s["s2c"]):
            L.append("| в записях сессий | клиент→сервер {0}, сервер→клиент {1} |".format(s["c2s"], s["s2c"]))
        else:
            L.append("| в записях сессий | не встречался |")
        if u:
            how = []
            if u["new"]:
                how.append("создаёт")
            if u["handled"]:
                how.append("разбирает")
            L.append("| в коде бота | {0}{1} |".format(", ".join("`" + f + "`" for f in sorted(u["files"])[:12]),
                                                    (" (" + ", ".join(how) + ")") if how else ""))
        else:
            L.append("| в коде бота | не используется |")
        L.append("")
        if wire:
            L.append("Тело на проводе (по порядку, после `id:int16`):\n")
            L.append("| # | поле | на проводе | тип в клиенте | вращение | примечание |")
            L.append("|---|---|---|---|---|---|")
            for e in wire:
                t = e["wire"]
                note = ""
                if t == "super_call":
                    wire_txt = "id родителя int16 + его поля"
                    note = "поля родителя " + (link(p["base"]) if p["base"] in by_name else p["base"])
                elif t == "submodule":
                    wire_txt = "модуль: int16 id + поля (0 — null)"
                    note = link(e["module"]) if e["module"] in by_name else e["module"]
                elif t == "arrayOfModules":
                    wire_txt = "массив модулей: длина {0}, у каждого int16 id + поля".format(e.get("length"))
                    note = "элементы — " + (link(e["module"]) if e["module"] in by_name else e["module"]) + " или наследники"
                elif t == "arrayOfPrimitives":
                    wire_txt = "массив: длина {0}, элементы {1}".format(e.get("length"), WIRE.get(e.get("element"), e.get("element")))
                else:
                    wire_txt = WIRE.get(t, t)
                rot = "rotl {0}".format(e["rotateLeft"]) if e.get("rotateLeft") else ""
                L.append("| {0} | `{1}` | {2} | {3} | {4} | {5} |".format(
                    e["order"], e["name"], wire_txt, e.get("as3Type", ""), rot, note))
            L.append("")
        else:
            L.append("Тело пустое: на проводе только `id:int16`.\n")
        if unwritten:
            L.append("Поля класса, которые не пишутся в пакет: " + ", ".join(
                "`{0}` ({1})".format(f["name"], f["type"]) for f in unwritten) + "\n")
        if p["constants"]:
            L.append("Константы:\n")
            L.append("| имя | тип | значение |\n|---|---|---|")
            for c in p["constants"]:
                L.append("| `{0}` | {1} | `{2}` |".format(c.get("name"), c.get("type"), c.get("value")))
            L.append("")

    os.makedirs(OUT, exist_ok=True)
    head = ("<!-- Сгенерировано tools/protocol_doc.py из reference/protocol/{0} (сборка клиента {1}, {2}); "
            "не править руками. -->\n\n").format(meta["packets"], meta["build"], meta.get("mainSwfLastModified", ""))
    titles = {
        "requests.md": "Запросы клиента (*Request)",
        "commands.md": "Команды сервера (*Command)",
        "modules.md": "Модули — вложенные данные (*Module)",
        "other.md": "Прочие типы (имя без Request / Command / Module)",
    }
    for fname, title in titles.items():
        body = detail.get(fname, [])
        n = sum(1 for r in schema if file_of(r["kind"]) == fname)
        with open(os.path.join(OUT, fname), "w", encoding="utf-8") as f:
            f.write(head + "# {0}\n\n{1} типов. Как читать: [README](README.md).\n\n".format(title, n) + "\n".join(body) + "\n")

    # index
    rows = ["| id | тип | вид | направление | родитель | полей | в боте | в записях (→ / ←) |", "|---|---|---|---|---|---|---|---|"]
    for r in sorted(schema, key=lambda x: x["name"].lower()):
        bot = ("создаёт" if r["botCreates"] else "") + (" разбирает" if r["botHandles"] else "")
        bot = bot.strip() or ("упоминается" if r["usedByBot"] else "—")
        seen_txt = "{0} / {1}".format(r["seen"]["c2s"], r["seen"]["s2c"]) if (r["seen"]["c2s"] or r["seen"]["s2c"]) else "—"
        rows.append("| `{0}` | {1} | {2} | {3} | {4} | {5} | {6} | {7} |".format(
            r["id"], link(r["name"]), r["kind"], r["direction"], r["parent"] or "", len(r["fields"]), bot, seen_txt))
    stats = collections.Counter(r["kind"] for r in schema)
    used = sum(1 for r in schema if r["usedByBot"])
    seen_n = sum(1 for r in schema if r["seen"]["c2s"] or r["seen"]["s2c"])
    with open(os.path.join(OUT, "index.md"), "w", encoding="utf-8") as f:
        f.write(head + "# Все пакеты протокола игры\n\n")
        f.write("Сборка клиента {0} (`versionHash` {1}, сжатие `{2}`). Всего типов: {3} — Request {4}, Command {5}, "
                "Module {6}, прочих {7}. Бот использует в коде: {8}. Встречались в записях сессий: {9}{10}.\n\n".format(
                    meta["build"], meta["versionHash"], meta["compression"], len(schema), stats["Request"], stats["Command"],
                    stats["Module"], stats["other"], used, seen_n, (" (" + total.strip("= ") + ")") if total else ""))
        f.write("Подробно: [запросы](requests.md), [команды](commands.md), [модули](modules.md), [прочие](other.md), "
                "[константы](constants.md), машинно-читаемо — [schema.json](schema.json). Устройство протокола — "
                "[README](README.md).\n\n")
        f.write("\n".join(rows) + "\n")

    with open(os.path.join(OUT, "constants.md"), "w", encoding="utf-8") as f:
        f.write(head + "# Константы пакетов (значения перечислений)\n\n{0} констант в {1} типах.\n\n".format(
            len(consts), len({c[0] for c in consts})))
        last = None
        for name, c in consts:
            if name != last:
                f.write("\n## {0}\n\n| имя | тип | значение |\n|---|---|---|\n".format(link(name)))
                last = name
            f.write("| `{0}` | {1} | `{2}` |\n".format(c.get("name"), c.get("type"), c.get("value")))

    with open(os.path.join(OUT, "schema.json"), "w", encoding="utf-8") as f:
        json.dump({"client": meta, "packets": schema}, f, ensure_ascii=False, indent=1)
    print("packets {0}, used {1}, seen {2}, constants {3} -> {4}".format(len(schema), used, seen_n, len(consts), OUT))


if __name__ == "__main__":
    main()
