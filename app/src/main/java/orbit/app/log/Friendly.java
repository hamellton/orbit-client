package orbit.app.log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The window's journal in plain words (short, informative, no spam, each loot on its own line; the full lines are
 * still written underneath): each event one short line, ships and quests by name, big numbers shortened, a sign in
 * front (▶ start, ■ stop, ✖ death, ⚠ problem, ✔ solved). The full lines stay in the files and on the All tab. Keeps
 * a little state per account: a death and its repair become one line, a lost link and its return one pair with the
 * time between, a start one line.
 */
public final class Friendly {

    /**
     * A journal line: its text, a problem or not, whether it may fold with the same line (×N); with {@code sum} set,
     * lines of that kind within a while add up in one row ({@code body} the amounts, {@code head} the row's words).
     */
    public record Line(String text, boolean problem, boolean folds, String sum, String head, String body,
                       String replace, boolean live) {
        Line(String text, boolean problem, boolean folds) {
            this(text, problem, folds, null, null, null, null, false);
        }

        Line(String text, boolean problem, boolean folds, String sum, String head, String body) {
            this(text, problem, folds, sum, head, body, null, false);
        }
    }

    /** A row that keeps one place and changes its words (a countdown, the wave, the parts): {@code key} names it. */
    static Out replace(String key, String text, boolean live) {
        return new Out(new Line(text, false, false, null, null, null, key, live), null);
    }

    /** What to do with a line: add {@code add} (may be null), or put {@code amend} at the end of the last death row. */
    public record Out(Line add, String amend) {
        static final Out NONE = new Out(null, null);

        static Out add(String text, boolean problem) {
            return new Out(new Line(text, problem, true), null);
        }

        static Out once(String text) {
            return new Out(new Line(text, false, false), null);
        }
    }

    private static final class State {
        long startAt;
        boolean starting;
        String stopReason;
        long lostAt;
        boolean planned;
        long cubeKilledAt = Long.MIN_VALUE / 2;
        String target;
        String gate;
        int visit;
        int stage;
        long logoutAt;
        String killed;
        long killedAt = Long.MIN_VALUE / 2;
    }

    private final Map<String, State> states = new HashMap<>();
    private final BiFunction<String, Integer, String> shipName;

    /** @param shipName an account's hangar id → its ship's name, {@code null} when not known */
    public Friendly(BiFunction<String, Integer, String> shipName) {
        this.shipName = shipName;
    }

    private static Pattern p(String regex) {
        return Pattern.compile(regex);
    }

    private static final Pattern TARGET = p("^Target: (.+?) at \\d");
    private static final Pattern FIGHT_WON = p("^Fighting (.+?): \\d+ s, [^;]*killed;");
    private static final Pattern START = p("^Config «(.+)»: module (\\w+), map (.+)$");
    private static final Pattern DEATH = p("^Ship destroyed \\((.+)\\) — deaths (\\d+)$");
    private static final Pattern DEATH_PLAIN = p("^Ship destroyed — deaths (\\d+)$");
    private static final Pattern REPAIR = p("^Repair: (.+?) — (.+)$");
    private static final Pattern QUEST = p("^Quest (\\d+)(?: «([^»]*)»)? (.+)$");
    private static final Pattern JUMP = p("^Jump to map (.+)$");
    private static final Pattern TO_WORK = p("^Flying to the work map (.+)$");
    private static final Pattern CONFIG_SWITCH = p("^Config changed: «(.+)» → «(.+)»$");
    private static final Pattern CONFIG_SAVED = p("^Config «(.+)» updated$");
    private static final Pattern SHIP_CHANGE = p("^Changing ship: hangar (\\d+) → (\\d+)(?: \\((.+)\\))?$");
    private static final Pattern VISIT_GO = p("to the Skylab ship \\(hangar (\\d+)\\)");
    private static final Pattern VISIT_SUM = p("^Service: result — per visit: trips (\\d+), (.+)$");
    private static final Pattern VISIT_BACK = p("^Service: back on my own ship \\(hangar (\\d+)\\)$");
    private static final Pattern VISIT_RESUME = p("^Service: logged in on the Skylab ship .* back to (\\d+)$");
    private static final Pattern ENRICH = p("^Enrichment: (\\S+) ← (\\S+) (\\d+) \\(was (\\d+)\\)$");
    private static final Pattern LOOT_PART = p("^\\+([\\d\\s\\u00a0.,]*\\d)\\s+(.+)$");
    private static final Pattern NUM = p("[\\d\\u00a0 ,]*\\d");

    /** Lines that never reach the journal: the routine and the machinery. */
    private static final Pattern HIDDEN = p(String.join("|",
            "^Account «.+» (started|stopped)$", "^Module:", "^Bot finished", "^Back in game",
            "^Ship changed on the site", "^Ship change — session continues", "^Connection lost",
            "^Remembered offender", "^Formation .*(did not answer|calls it)", "^Server corrected the ship position",
            "^Service: (run \\d|everything enriched|brought|.* ← )",
            "^Enrichment: .* is not in the cargo hold", "^Sessions ended", "^Ship destroyed$", "\\. Options: ",
            "^State:", "waiting for repair choice", "^Diagnostics", "^No path to", "server did not respond in"));

    /** The journal's line(s) for a log line, or {@link Out#NONE}. */
    public synchronized Out of(String account, boolean warn, String logger, String message, long time) {
        String m = message == null ? "" : message.strip();
        State st = states.computeIfAbsent(account == null ? "" : account, k -> new State());
        // the state first: these change it whether they are shown or not
        if (m.matches("^Account «.+» started.*")) {
            st.starting = true;
            st.startAt = time;
            st.stopReason = null;
            return Out.NONE;
        }
        if (m.startsWith("Stop: ")) {
            String r = m.substring("Stop: ".length()).replaceFirst(" — finishing the fight first$", "");
            if (!r.startsWith("ship change")) {
                st.stopReason = r;
            }
            return Out.NONE;
        }
        if (m.startsWith("Scheduled relog")) {
            st.planned = true;
            return Out.NONE;
        }
        if (m.startsWith("Game connection lost")) {
            st.lostAt = time;
            return st.planned ? Out.NONE : new Out(new Line("⚠ No connection — reconnecting", true, false), null);
        }
        if (m.startsWith("Connection restored")) {
            boolean planned = st.planned;
            st.planned = false;
            long gone = st.lostAt == 0 ? 0 : time - st.lostAt;
            st.lostAt = 0;
            return planned ? Out.NONE : Out.once("✔ Connection restored" + (gone >= 60_000
                    ? " (no connection " + duration(gone) + ")" : ""));
        }
        if (logger.endsWith("Attacker")) {
            Matcher t = TARGET.matcher(m);
            if (t.find()) {
                st.target = t.group(1);
            } else if (m.startsWith("Target destroyed") && st.target != null) {
                st.killed = st.target;
                st.killedAt = time;
            }
        }
        if (logger.endsWith("FightLog")) {
            Matcher f = FIGHT_WON.matcher(m);
            if (f.find()) {
                st.killed = f.group(1);
                st.killedAt = time;
            }
            return Out.NONE;
        }
        if (logger.endsWith("CubikonModule") && m.matches("^Cubikon at .* destroyed.*")) {
            st.cubeKilledAt = time;
            return Out.NONE;
        }
        if (m.equals("Session statistics reset")) {
            st.startAt = time; // the stop line's duration counts from here too
            return Out.add("↺ Statistics reset — counting from now", false);
        }
        if (m.startsWith("Eternal gate: ") && m.matches("(?i).*(run|brake|booster|using CPU|no CPU for the Eternal Gate|"
                + "not enriched|out of the game).*")) {
            return Out.add(m.replace("Eternal gate: ", "∞ "), warn);
        }
        // the Mimesis escort (docs/MIMESIS.md): the runs, the entry, the way out, the time out of the game
        if (m.startsWith("Mimesis: ") && m.matches(".*(run \\d+|jumping into|does not let in|leaving through the portal|"
                + "logging out).*")) {
            return Out.add(m.replace("Mimesis: ", "◈ Mimesis: "), warn);
        }
        Out g = gate(st, m, time);
        if (g != null) {
            return g;
        }
        Matcher out = LOGOUT.matcher(m);
        if (logger.endsWith("BotRunner") && out.matches()) {
            st.logoutAt = time;
            // the game counts down (20 s, 5 s with premium): the window shows what is left of it
            return replace("logout", "⏱ Logging out (" + (out.group(1) != null ? out.group(1) : "20") + " s)", true);
        }
        if (m.equals("Server ended the session (logout)") && st.logoutAt != 0) {
            long took = time - st.logoutAt;
            st.logoutAt = 0;
            return replace("logout", "Logged out in " + Math.max(1, Math.round(took / 1000.0)) + " s", false);
        }
        if (HIDDEN.matcher(m).find()) {
            return Out.NONE;
        }
        Matcher x;
        if ((x = START.matcher(m)).matches()) {
            if (!st.starting) {
                return Out.NONE; // a new login of the same session (a ship change, a reconnect)
            }
            st.starting = false;
            return Out.add("▶ Started: " + x.group(1) + " — " + module(x.group(2)) + " on " + x.group(3), false);
        }
        if (m.startsWith("Session result:")) {
            String reason = st.stopReason == null ? "" : " (" + st.stopReason + ")";
            String took = st.startAt > 0 ? " Over " + duration(time - st.startAt) + ":" : "";
            st.startAt = 0;
            st.stopReason = null;
            return Out.add("■ Stopped" + reason + "." + took + " " + totals(m.substring("Session result:".length())), false);
        }
        if (m.startsWith("Summary ")) {
            return Out.add(hour(m), false);
        }
        if (m.startsWith("Loot:")) {
            String body = m.substring("Loot:".length());
            // a kill pays experience and the rest; items alone are a box picked, also one picked right after a kill
            // (an Invoke's box beside a just killed Impulse was written as the Impulse's reward, 2026-12-04)
            boolean rewards = body.matches(".*(uridium|credits|experience|honor).*");
            if (!rewards && body.contains("+")) {
                return Out.once("Box: " + loot(body)); // each box its own row (user's choice 2026-11-20)
            }
            boolean cube = time - st.cubeKilledAt < 8_000;
            boolean npc = !cube && st.killed != null && time - st.killedAt < 8_000;
            String head = cube ? "Cubikon killed: " : npc ? bare(st.killed) + " killed: " : "Loot: ";
            st.cubeKilledAt = Long.MIN_VALUE / 2;
            st.killed = null;
            if (!cube && !npc && body.matches(".*[−-]\\s*\\d.*") && !body.contains("+")) {
                // spent (spins, lives, repairs): one row adding up
                String spent = body.replace("−", "+").replace("-", "+");
                return new Out(new Line("Spent: " + loot(spent).replace("+", ""), false, true, "spent", "Spent: ",
                        spent), null);
            }
            if (!cube && !npc && !body.matches(".*(uridium|credits|experience|honor).*")) {
                return Out.once("Box: " + loot(body)); // each box its own row (user's choice 2026-11-20)
            }
            return Out.once(head + loot(body));
        }
        if ((x = DEATH.matcher(m)).matches()) {
            String who = x.group(1);
            return Out.add("✖ Killed " + (npc(who) ? "NPC " + bare(who) : "by player " + who) + " (death " + x.group(2) + ")",
                    true);
        }
        if ((x = DEATH_PLAIN.matcher(m)).matches()) {
            return Out.add("✖ Ship destroyed (death " + x.group(1) + ")", true);
        }
        if ((x = REPAIR.matcher(m)).matches()) {
            String price = x.group(2).equals("free") ? "free" : "for " + x.group(2);
            return new Out(null, " — repair " + x.group(1) + " " + price);
        }
        if ((x = QUEST.matcher(m)).matches()) {
            String rest = x.group(3);
            String title = x.group(2) == null ? "" : " «" + x.group(2) + "»";
            if (rest.startsWith("completed")) {
                return Out.add("✔ Quest completed" + title + rest.substring("completed".length()), false);
            }
            return Out.add("Quest" + title + " " + rest, warn);
        }
        if ((x = JUMP.matcher(m)).matches()) {
            return Out.add("→ " + x.group(1), false);
        }
        if ((x = TO_WORK.matcher(m)).matches()) {
            return Out.add("Flying to " + x.group(1), false);
        }
        if ((x = CONFIG_SWITCH.matcher(m)).matches()) {
            return Out.add("Config: «" + x.group(2) + "»", false);
        }
        if ((x = CONFIG_SAVED.matcher(m)).matches()) {
            return Out.add("Config «" + x.group(1) + "» changed", false);
        }
        if ((x = SHIP_CHANGE.matcher(m)).matches()) {
            String why = x.group(3) == null ? "" : x.group(3);
            if (why.startsWith("service")) {
                return Out.NONE; // the Skylab's own lines tell it
            }
            boolean machinery = why.isEmpty() || why.startsWith("log out");
            return Out.add("Switching to " + ship(account, x.group(2)) + (machinery ? "" : " (" + why + ")"), false);
        }
        if (m.startsWith("Service: ")) {
            if ((x = VISIT_SUM.matcher(m)).matches()) {
                return Out.add("Skylab: brought " + visit(x.group(2), Integer.parseInt(x.group(1))), false);
            }
            if ((x = VISIT_BACK.matcher(m)).matches()) {
                return Out.add("Skylab: returned to " + ship(account, x.group(1)), false);
            }
            if ((x = VISIT_RESUME.matcher(m)).matches()) {
                return Out.add("Skylab: visit was interrupted — returning to " + ship(account, x.group(1)), false);
            }
            if ((x = VISIT_GO.matcher(m)).find()) {
                return Out.add("Skylab: switching to " + ship(account, x.group(1)) + " for ore", false);
            }
            String rest = m.substring("Service: ".length());
            return warn ? Out.add("⚠ Skylab: " + rest, true) : Out.NONE;
        }
        if (m.startsWith("Cargo hold full and nothing to sell")) {
            return Out.add("Cargo full, nothing to sell — taking no more cargo", false);
        }
        if ((x = ENRICH.matcher(m)).matches()) {
            return Out.add("Enrichment: " + x.group(1) + " ← " + number(Long.parseLong(x.group(3))) + " " + x.group(2),
                    false);
        }
        if (!LogRules.of(logger, warn, m).important()) {
            return Out.NONE;
        }
        return Out.add(warn ? "⚠ " + m : m, warn);
    }

    private static final Pattern G_IN = p("^In the gates (\\S+)[^(]*\\(.+?\\)(?:, lives (\\d+))?$");
    private static final Pattern G_PARTS = p("^Gates (\\S+)[^:]*: spins by \\d+, parts (\\d+) of (\\d+)$");
    private static final Pattern G_SET = p("^Gates (\\S+)[^:]*: all parts present");
    private static final Pattern G_LAST = p("^Gates (\\S+)[^:]*: last stage");
    private static final Pattern G_LIFE = p("^Gates (\\S+)[^:]*: lives \\d+ \\(keeping \\d+\\) — buying a life for (\\d+) uridium");
    private static final Pattern G_DONE = p("^Gates (\\S+)[^ ]* ?\\S* cleared in (\\d+) min$");
    private static final Pattern G_OUT = p("^From the gates (\\S+)[^,—]* exited(?:, lives (\\d+) — will be back| — cleared)?$");
    private static final Pattern S_COUNT = p("^Server: «-=-\\s*(\\d+)\\s*-=-»$");
    private static final Pattern S_WAVE = p("(?i)^Server: «wave\\s+(\\d+)\\.?»$");
    private static final Pattern S_LIVES = p("(?i)^Server: «(\\d+)\\s+lives?\\s+left\\.?»$");

    /** A galaxy gate's lines: parts, set up, in, the countdown, the wave, lives, done, out; {@code null} for others. */
    private Out gate(State st, String m, long time) {
        Matcher x;
        if ((x = G_PARTS.matcher(m)).matches()) {
            return replace("parts|" + x.group(1), "Gates " + x.group(1) + ": parts " + x.group(2) + " of " + x.group(3),
                    false);
        }
        if (m.matches("^Gates \\S+[^:]*: placing$")) {
            return Out.NONE;
        }
        if ((x = G_SET.matcher(m)).find()) {
            return Out.add("Gates " + x.group(1) + ": built and fitted", false);
        }
        if ((x = G_IN.matcher(m)).matches()) {
            st.gate = x.group(1);
            if (x.group(2) == null) {
                return Out.NONE; // in again after a new login: nothing new
            }
            st.visit++;
            return Out.add("Entered the Gates " + x.group(1) + " (lives " + x.group(2) + ")", false);
        }
        if ((x = G_LAST.matcher(m)).find()) {
            return Out.add("Gates " + x.group(1) + ": last stage", false);
        }
        if ((x = G_LIFE.matcher(m)).find()) {
            return Out.add("Gates " + x.group(1) + ": buying a life for " + number(Long.parseLong(x.group(2))) + " uridium",
                    false);
        }
        if ((x = G_DONE.matcher(m)).matches()) {
            return Out.add("✔ Gates " + x.group(1) + " cleared in " + x.group(2) + " min", false);
        }
        if ((x = G_OUT.matcher(m)).matches()) {
            st.gate = null;
            if (m.endsWith("— cleared")) {
                return Out.NONE;
            }
            return Out.add("Left the Gates " + x.group(1) + (x.group(2) == null ? "" : " (lives " + x.group(2)
                    + ") — will be back"), false);
        }
        String gate = st.gate == null ? "" : " " + st.gate;
        if ((x = S_COUNT.matcher(m)).matches()) {
            int n = Integer.parseInt(x.group(1));
            String key = "count|" + st.stage;
            if (n == 0) {
                st.stage++;
                return replace(key, "⏱ Gates" + gate + ": wave started", false);
            }
            return replace(key, "⏱ Gates" + gate + ": wave in " + n + " s", false);
        }
        if ((x = S_WAVE.matcher(m)).matches()) {
            String of = GATE_WAVES.getOrDefault(st.gate == null ? "" : st.gate, "");
            return replace("wave|" + st.visit, "Gates" + gate + ": wave " + x.group(1) + of, false);
        }
        if ((x = S_LIVES.matcher(m)).matches()) {
            return Out.add("Gates" + gate + ": lives left " + x.group(1), false);
        }
        if (m.matches("(?i)^Server: «gate\\s+completed\\.?»$")) {
            return Out.NONE; // the gate-completed line with its duration tells it
        }
        return null;
    }

    /** Waves of a gate by its sign (docs/GALAXY-GATES.md; ζ by the reference bot's live run: the reward after wave 40). */
    private static final Map<String, String> GATE_WAVES = Map.of("α", " of 40", "β", " of 40", "γ", " of 40",
            "δ", " of 29", "ε", " of 30", "ζ", " of 40", "κ", " of 29", "λ", " of 21");

    // ---------------------------------------------------------------------------------------------- the wording

    private String ship(String account, String id) {
        try {
            String n = shipName == null ? null : shipName.apply(account, Integer.parseInt(id));
            return n == null || n.isBlank() ? "ship " + id : n;
        } catch (RuntimeException e) {
            return "ship " + id;
        }
    }

    static String module(String m) {
        return switch (m) {
            case "CUBIKON" -> "Cubikons";
            case "PALLADIUM" -> "Palladium";
            case "GALAXY_GATE" -> "Gates";
            case "LOW" -> "LoW";
            case "MIMESIS" -> "Mimesis";
            case "BEHEMOTH" -> "behemoth";
            case "KILL_COLLECT" -> "NPCs and boxes";
            case "QUESTS" -> "quests";
            default -> m.toLowerCase(Locale.ROOT);
        };
    }

    /** An NPC's decorated name: «-=[ Kristallin ]=-», «..::{ Boss … }::..», «\\ Abide I //». */
    static boolean npc(String name) {
        return name.matches("^(-=\\[|\\.\\.::\\{|\\\\\\\\|<=<|\\[).*");
    }

    private static final Pattern DECOR = p("^(?:-=\\[\\s*(.+?)\\s*]=-|\\.\\.::\\{\\s*(.+?)\\s*}::\\.\\.|\\\\\\\\\\s*(.+?)"
            + "\\s*//|<=<\\s*(.+?)\\s*>=>)");

    /** «-=[ Sibelonit ]=- α29» → «Sibelonit», «..::{ Boss Kristallin }::..» → «Boss Kristallin». */
    static String bare(String name) {
        Matcher m = DECOR.matcher(name.strip());
        if (m.find()) {
            for (int g = 1; g <= m.groupCount(); g++) {
                if (m.group(g) != null) {
                    return m.group(g);
                }
            }
        }
        return name.strip();
    }

    /** Two bodies of amounts added up («+20 MCB-50 · +4 ACM-01» and «+40 MCB-50») — for the rows that sum. */
    public static String add(String a, String b) {
        return a + " · " + b;
    }

    /** {@link #number}, for the window's corners too. */
    public static String short_(double v) {
        return number(v);
    }

    /** 1 024; 40 380; 614 thousand; 1.6 million (Russian units, decimal comma). */
    static String number(double v) {
        double a = Math.abs(v);
        if (a >= 1_000_000) {
            return String.format(Locale.ROOT, "%.1f", v / 1_000_000).replace('.', ',').replace(",0", "") + " M";
        }
        if (a >= 100_000) {
            return Math.round(v / 1_000) + " K";
        }
        return String.format(Locale.ROOT, "%,.0f", v).replace(',', ' ');
    }

    private static double parse(String digits) {
        String d = digits.replaceAll("[\\s\\u00a0]", "");
        // 5,495,923 — commas between groups of three are thousands (Windows' report, live 2026-11-17 on the test machine:
        // 5 credits shown); 1,6 is a decimal comma
        return Double.parseDouble(d.matches("\\d{1,3}(,\\d{3})+") ? d.replace(",", "") : d.replace(',', '.'));
    }

    /** Loot parts summed by name and reordered, numbers shortened (uridium, credits, experience, honour first). */
    static String loot(String body) {
        Map<String, Double> sum = new LinkedHashMap<>();
        List<String> other = new ArrayList<>();
        for (String part : body.split("·")) {
            String t = part.strip();
            if (t.isEmpty()) {
                continue;
            }
            Matcher m = LOOT_PART.matcher(t);
            if (m.matches()) {
                try {
                    sum.merge(m.group(2).strip(), parse(m.group(1)), Double::sum);
                    continue;
                } catch (NumberFormatException ignored) {
                    // as words
                }
            }
            other.add(t);
        }
        List<String> out = new ArrayList<>();
        for (String first : List.of("uridium", "credits", "experience", "honor")) {
            Double v = sum.remove(first);
            if (v != null) {
                out.add("+" + number(v) + " " + first);
            }
        }
        sum.forEach((k, v) -> out.add("+" + number(v) + " " + k));
        out.addAll(other);
        return String.join(", ", out);
    }

    private static String grab(String text, String regex) {
        Matcher m = Pattern.compile(regex).matcher(text);
        return m.find() ? m.group(1).strip() : null;
    }

    /** The session's results in a few words: uridium, credits, cubes or NPC, palladium, deaths. */
    static String totals(String s) {
        List<String> out = new ArrayList<>();
        add(out, grab(s, "Uridium: ([\\d\\u00a0 ,]*\\d)"), " uridium");
        add(out, grab(s, "Credits: ([\\d\\u00a0 ,]*\\d)"), " credits");
        String cubes = grab(s, "finished (\\d+)");
        if (cubes != null && !cubes.equals("0")) {
            out.add(cubes + " " + plural(Integer.parseInt(cubes), "Cubikon", "Cubikon", "Cubikons"));
        } else {
            String npc = grab(s, "NPCs killed (\\d+)");
            if (npc != null && !npc.equals("0")) {
                out.add("NPC " + npc);
            }
        }
        add(out, grab(s, "(?i)palladium ([\\d\\u00a0 ,]*\\d)"), " palladium");
        String deaths = grab(s, "deaths (\\d+)");
        out.add("deaths " + (deaths == null ? "0" : deaths));
        String spent = grab(s, "Spent: ([^;]+)");
        return String.join(", ", out) + (spent == null ? "" : "; spent " + spent.strip());
    }

    /** The bot's logout line, with the game's countdown (in seconds) since 2026-11-17. */
    private static final Pattern LOGOUT = Pattern.compile("Logging out(?: of the game)?(?: \\((\\d+) s\\))?");

    /** The hourly summary line turned into a short hour line: the period, then the gains. */
    static String hour(String s) {
        String span = grab(s, "^Summary (\\S+)");
        List<String> out = new ArrayList<>();
        String inGame = grab(s, "· (in game \\d+ of \\d+ min|not in game) ·");
        if (inGame != null) {
            out.add(inGame);
        }
        add(out, grab(s, "uridium \\+([\\d\\u00a0 ,]*\\d)"), " uridium");
        add(out, grab(s, "credits \\+([\\d\\u00a0 ,]*\\d)"), " credits");
        String cubes = grab(s, "Cubikons (\\d+)");
        if (cubes != null) {
            out.add(cubes + " " + plural(Integer.parseInt(cubes), "Cubikon", "Cubikon", "Cubikons"));
        } else {
            String npc = grab(s, "· NPC (\\d+)");
            if (npc != null) {
                out.add("NPC " + npc);
            }
        }
        String pal = grab(s, "(?i)palladium \\+?([\\d\\u00a0 ,]*\\d)");
        add(out, pal, " palladium");
        String deaths = grab(s, "deaths (\\d+)");
        if (deaths != null) {
            out.add("deaths " + deaths);
        }
        String spent = grab(s, "spent ([^·]+)");
        if (spent != null) {
            out.add("spent " + spent.strip());
        }
        return "Hour " + span + ": " + String.join(" · ", out);
    }

    private static void add(List<String> out, String digits, String name) {
        if (digits == null) {
            return;
        }
        try {
            double v = parse(digits);
            if (v != 0) {
                out.add(number(v) + name);
            }
        } catch (NumberFormatException ignored) {
            // not a number
        }
    }

    /** A service visit's details (ore delivered, laser stock before and after) with the number of trips added. */
    static String visit(String rest, int trips) {
        String[] parts = rest.split("; ");
        List<String> ores = new ArrayList<>();
        List<String> items = new ArrayList<>();
        for (String part : parts) {
            Matcher m = Pattern.compile("^(\\p{L}+) ([\\d\\u00a0 ,]*\\d)$").matcher(part.strip());
            if (m.matches()) {
                String ore = m.group(1);
                ores.add(m.group(2) + " " + Character.toUpperCase(ore.charAt(0)) + ore.substring(1));
            } else if (!part.isBlank()) {
                items.add(part.strip());
            }
        }
        String head = String.join(", ", ores);
        return (head.isEmpty() ? "ore" : head) + " for " + trips + " " + plural(trips, "run", "runs", "runs")
                + (items.isEmpty() ? "" : ", " + String.join(", ", items));
    }

    static String plural(int n, String one, String few, String many) {
        return Math.abs(n) == 1 ? one : many; // the journal is English; the window translates the whole line
    }

    static String duration(long ms) {
        long min = Math.max(1, Math.round(ms / 60_000.0));
        return min < 60 ? min + " min" : min / 60 + " h" + (min % 60 == 0 ? "" : " " + min % 60 + " min");
    }
}
