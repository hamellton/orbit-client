# Neutral, English-only repository

The repository describes its own bot only. The hard rules are in `CLAUDE.md` ("Hard rules"); this file explains how they
are checked and what to do when a word has to stay.

## 1. The rules in short

1. **English only** in every tracked file and commit message. Russian and Ukrainian exist only as translations
   (`world/src/main/resources/orbit/i18n/*.json`, docs/I18N.md) and as data the code parses or must recognise (the game's
   and the site's own texts, names saved by older builds, the languages' own names).
2. **No quotes of a person.** A decision is written as a plain fact: "chosen setting", "required behaviour", "by
   decision".
3. **No names of other bots**, their plugins, modules, profiles or authors. Their behaviour is described abstractly: "a
   reference behaviour", "a common approach", "observed in live play". Third-party material may be studied locally (the
   reference copies and `docs/private/`, both outside git, CLAUDE.md "Rules") and is never cited.
4. **No accounts, machines or people**: no logins, player names or ids, no machine names. Write "an account", "a starter",
   "a test machine", "a cloud host", "a live run".
5. **Abstract and correct**: what the code does and why; a live observation by what happened.

## 2. The check

`scripts/check-neutral.sh` runs `tools/check_neutral.py`:

| Call | What is scanned |
|---|---|
| `scripts/check-neutral.sh` | every tracked file |
| `scripts/check-neutral.sh --staged` | only the lines added in the staged diff — run before every commit; a finding blocks it |
| `scripts/check-neutral.sh <paths>` | these tracked paths |

Every finding is printed as `file:line: [kind] text`, and the exit code is 1 when there is any. The kinds:

- `[name]` — a third-party bot, plugin, profile or author name (whole words, any case);
- `[people]` — machine and account words and people named by their relation to the owner; the game's own "friend list"
  is allowed;
- `[quote]` — a person named as the source of a choice, wish, rule, consent or request;
- `[cyrillic]` — Cyrillic outside translations, `reference/` and `docs/private/`; in `.java`/`.kt`/`.kts` only comments
  are reported (string data the code parses may keep it).

Skipped entirely: the check itself, `CLAUDE.md` (it lists what is banned), `.gitignore` (local-only folder patterns),
the game's own name lists (`reference/maps/quest-titles-*.json`, `reference/maps/item-names-*.json`,
`docs/quests/*.md` — a quest title may contain a banned word), and binary files.

**A word that must stay** (a config key written by older builds, the game's own term): put `neutral-ok` and the reason
on the same line, e.g. a comment `// neutral-ok: key saved by older builds`. Keep such lines rare.

Commit commands are chained with `&&` (`scripts/check-neutral.sh --staged && git commit …`), never `;`, so a finding
really stops the commit.

## 3. Renames kept for older files

- Profile import: `orbit.config.ProfileImport` (`PREFIX` `imported.`); keys written by older builds under the old prefix
  are read through `LEGACY_PREFIX` and renamed by `Migrations` on the next save.
- Default configs and their descriptions name behaviours ("Behemoth Follow", "Behemoth Train Follow"), never the bot they
  were modelled on.

## 4. Cleaning the history

When banned words are already in commits, the history is rewritten once in a mirror clone (outside the working tree and
outside any folder whose path the commit hooks reject):

1. `git clone --mirror` of the repository.
2. `git filter-repo` with a `--message-callback` that applies fixed phrase replacements first and general rules after
   (names → "the reference bot", machine words → "a test machine", account words → "a test account") and with
   `--replace-text` for the same words in file contents. A replacement must not touch the rule lists themselves
   (`CLAUDE.md`, the check), so exclude quoted words with a lookbehind.
3. Compare the rewritten head tree with the current working tree: it must be identical apart from intended replacements.
4. Point restore tags at the rewritten commits (`CLAUDE.md`, docs/LEVELING.md, docs/BLACKLIGHT.md list their hashes),
   then push with `--force-with-lease`. Keep the old mirror until the new history is confirmed.
