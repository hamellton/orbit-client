package orbit.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import orbit.world.maps.MapCatalog;
import orbit.world.maps.NpcCatalog;

/** Russian words for quest conditions and rewards (the meaning of {@code matches} — client {@code questfm/conditions}). */
public final class QuestTexts {

    private QuestTexts() {
    }

    /** Built for the window, not the log: each word through the window's language (docs/I18N.md). */
    private static final ThreadLocal<Boolean> SHOWN = ThreadLocal.withInitial(() -> false);

    /** The text {@code build} makes, in the window's language (the log keeps the Russian one). */
    public static String shown(java.util.function.Supplier<String> build) {
        boolean was = SHOWN.get();
        SHOWN.set(true);
        try {
            return build.get();
        } finally {
            SHOWN.set(was);
        }
    }

    private static String w(String ru) {
        return SHOWN.get() ? I18n.t(ru) : ru;
    }

    /** The client's old ore numbers ({@code InGameCatalog.as}). */
    static final Map<Integer, String> ORES = Map.ofEntries(Map.entry(1, w("Prometium")), Map.entry(2, w("Endurium")),
            Map.entry(3, w("Terbium")), Map.entry(4, w("Xenomit")), Map.entry(11, w("Prometid")), Map.entry(12, w("Duranium")),
            Map.entry(13, w("Promerium")), Map.entry(14, w("Seprom")), Map.entry(15, w("Palladium")), Map.entry(42, w("Osmium")));

    public static String ore(int id) {
        return id == 0 ? w("any ore") : ORES.containsKey(id) ? w(ORES.get(id)) : w("ore #") + id;
    }

    public static String npc(int id) {
        String n = NpcCatalog.bundled().name(id);
        return n == null ? "NPC №" + id : n;
    }

    public static String map(int id) {
        return MapCatalog.bundled().info(id).name();
    }

    /** Timer-like conditions: target and value are milliseconds. */
    public static boolean isTime(Quests.Condition c) {
        return c.type() == Quests.TIMER || c.type() == Quests.HASTE || c.type() == Quests.COUNTDOWN
                || c.type() == Quests.REAL_TIME_HASTE || c.type() == Quests.ENDURANCE;
    }

    /** A condition in Russian (kill Protegit, collect promerium on 1-BL or 3-BL…) with the maps it is bound to. */
    public static String condition(Quests.Condition c) {
        List<Integer> on = c.onMaps();
        String text = bare(c);
        return on.isEmpty() ? text : text + w(" (on ") + String.join(w(" or "), on.stream().map(QuestTexts::map).toList()) + ")";
    }

    private static String bare(Quests.Condition c) {
        return switch (c.type()) {
            case Quests.KILL_NPC -> w("kill ") + npc(c.match(0));
            case Quests.KILL_NPCS -> w("kill ") + String.join(w(" or "), npcs(c));
            case Quests.DAMAGE_NPCS -> w("damage to ") + String.join(w(" or "), npcs(c));
            case Quests.COLLECT -> w("collect ") + ore(c.match(0));
            // «visit maps» (VISIT_MULTIPLE_MAPS): its matches are map ids, any of them (20006: [2] = 1-2)
            case Quests.VISIT_MAP_TYPE -> w("visit ") + String.join(w(" or "), c.matches().stream()
                    .map(m -> { try { return map(Integer.parseInt(m.strip())); } catch (RuntimeException e) { return m; } })
                    .toList());
            case Quests.FINISH_STARTER_GATE -> w("complete the starter gate");
            case Quests.VISIT_MAP_ASSET -> w("visit ") + switch (c.match(0)) {
                case 46 -> w("company HQ");
                case 48 -> w("station hangar");
                case 50 -> w("ore trade");
                case 53 -> w("station repair");
                default -> w("map object");
            };
            case Quests.PUT_ITEM_IN_SLOT_BAR -> w("put on the action bar ") + (c.matches().isEmpty() ? w("item")
                    : item(c.matches().get(c.matches().size() - 1)));
            case Quests.SELL_ORE -> w("sell ") + ore(c.match(0));
            case Quests.COLLECT_LOOT -> w("collect ") + (c.matches().isEmpty() ? w("items") : c.matches().get(0));
            case Quests.REFINE_ORE -> w("refine ") + (c.matches().isEmpty() ? w("ore") : c.matches().get(0));
            case Quests.COLLECT_BONUS_BOX -> w("collect bonus boxes");
            case Quests.SALVAGE -> w("pick up NPC cargo") + (c.match(4) > 0 ? " (" + ore(c.match(4)) + ")" : "")
                    + (c.match(2) > 0 ? ": " + npc(c.match(2)) : "");
            case Quests.VISIT_MAP -> w("visit ") + map(c.match(0));
            case Quests.MAP, Quests.ON_MAP -> w("on map ") + String.join(w(" or "), maps(c));
            // x, y and the map (the client's CoordinatesCondition calls it z: 200 is LoW, the point of 408001 and the other
            // epic missions is there — the user's word 2026-12-01), then the radius
            case Quests.COORDINATES -> w("fly to ") + c.match(0) / 100 + "/" + c.match(1) / 100 + " ("
                    + map(c.match(2)) + ")";
            case Quests.TRAVEL -> w("travel");
            case Quests.KILL_PLAYERS, Quests.KILL_PLAYER -> w("kill players");
            case Quests.DAMAGE_PLAYERS -> w("damage to players");
            case Quests.AVOID_DEATH -> c.target() > 0 ? w("die no more than ") + (long) c.target() + w(" times") : w("do not die");
            case Quests.ENDURANCE -> w("survive ") + seconds(c.target());
            case Quests.REAL_TIME_HASTE -> w("finish within ") + seconds(c.target()) + w(" (left ") + seconds(c.current()) + ")";
            case Quests.MISCELLANEOUS -> w("special condition");
            case Quests.TIMER, Quests.HASTE, Quests.COUNTDOWN -> c.target() > 0
                    ? w("within ") + seconds(c.target()) + w(" (passed ") + seconds(c.current()) + ")" : w("timed");
            case Quests.LEVEL -> w("reach ") + (long) c.target() + w(" level");
            case Quests.VISIT_QUEST_GIVER -> w("to the quest giver");
            case Quests.FINISH_GALAXY_GATE -> w("complete gate ") + map(c.match(1));
            case Quests.CARGO -> w("pick up cargo boxes");
            case Quests.COLLECT_BUILT_RECIPE -> w("collect crafted items") + (c.matches().isEmpty() ? w(" (any recipe)")
                    : ": " + c.matches().get(0));
            case Quests.COMPLETED_OBJECTIVES -> w("complete quest objectives");
            case Quests.COMPLETE_SEASON_PASS_QUESTS -> w("complete Season Pass missions");
            case Quests.DURING_EVENT -> w("during the event ") + (c.matches().isEmpty() ? "" : c.matches().get(0));
            case Quests.SPEND_AMMUNITION -> w("fire ") + switch (c.match(0)) {
                case 1 -> w("laser ammo");
                case 2 -> w("rockets");
                default -> w("ammo");
            };
            case Quests.USE_ORE_UPDATE -> w("upgrade with ore ") + (c.matches().size() < 2 ? w("in the lab")
                    : switch (c.matches().get(0)) {
                        case "LASER" -> "lasers";
                        case "ROCKET" -> "rockets";
                        case "SPEED" -> "engine";
                        case "SHIELD" -> "shield";
                        default -> c.matches().get(0);
                    } + " (" + item("resource_ore_" + c.matches().get(1).toLowerCase()) + ")");
            case Quests.FINISH_GALAXY_GATES -> w("complete any of the gates");
            case Quests.SPEND_ITEM -> w("spend ") + (c.matches().isEmpty() ? w("items") : item(c.matches().get(0)));
            default -> OTHER.containsKey(c.type()) ? w(OTHER.get(c.type())) : w("condition ") + c.type();
        };
    }

    private static String item(String lootId) {
        String n = ItemNames.of(lootId);
        return n == null ? lootId : n;
    }

    /** The client's other condition types ({@code QuestConditionModule}), told by their kind only. */
    static final Map<Integer, String> OTHER = Map.ofEntries(Map.entry(0, w("quest condition")), Map.entry(7, w("deal damage")),
            Map.entry(8, w("take no damage")), Map.entry(9, w("take damage")), Map.entry(12, w("keep at a distance")),
            Map.entry(14, w("without fuel")), Map.entry(15, w("stay close")), Map.entry(17, w("visit different maps")),
            Map.entry(18, w("empty condition")), Map.entry(20, w("ammo")), Map.entry(21, w("save ammo")),
            Map.entry(24, w("steal")), Map.entry(25, w("kill")), Map.entry(26, w("deal damage")),
            Map.entry(31, w("damage to players of other companies")), Map.entry(32, w("destroy map objects")),
            Map.entry(33, w("damage to map objects")), Map.entry(35, w("die")), Map.entry(36, w("do not kill NPCs")),
            Map.entry(37, w("do not kill NPCs")), Map.entry(38, w("do not kill players")), Map.entry(39, w("do not damage NPCs")),
            Map.entry(40, w("do not damage players")), Map.entry(41, w("prevent")), Map.entry(42, w("jump")),
            Map.entry(43, w("do not jump")), Map.entry(44, w("do not move")), Map.entry(45, w("multiplier")),
            Map.entry(46, w("keep away")), Map.entry(47, w("be in a group")), Map.entry(48, w("kill anyone")),
            Map.entry(49, w("on the website")), Map.entry(50, w("in the client")), Map.entry(54, w("special condition")),
            Map.entry(56, w("complete a quest")), Map.entry(57, w("quick buy")), Map.entry(58, w("join a group")),
            Map.entry(59, w("kill NPCs only with this ammo")), Map.entry(60, w("kill players only with this ammo")),
            Map.entry(64, w("honor below zero")), Map.entry(65, w("special honor")), Map.entry(66, w("be in a clan")),
            Map.entry(68, w("complete the starter gate")), Map.entry(70, w("put an item on the action bar")),
            Map.entry(71, w("visit maps of type")), Map.entry(73, w("jump through a portal to maps of type")),
            Map.entry(74, w("activate a map object")), Map.entry(75, w("visit a map object")),
            Map.entry(76, w("upgrade Skylab to level")), Map.entry(78, w("capture a beacon")),
            Map.entry(81, w("gain influence")), Map.entry(82, w("objective")), Map.entry(83, w("visit an interference zone")),
            Map.entry(84, w("finish before the date")), Map.entry(86, w("collect boxes of type")), Map.entry(88, w("activate the CPU")),
            Map.entry(90, w("clear a gate wave")), Map.entry(91, w("Astral Ascension points")),
            Map.entry(92, w("collect loot boxes of type")), Map.entry(93, w("spend recipe ingredients")),
            Map.entry(94, w("has a Gold Pass")), Map.entry(96, w("log in to the game")),
            Map.entry(98, w("get a ship")), Map.entry(99, w("get a ship design")),
            Map.entry(100, w("top up by")), Map.entry(101, w("boosters")));

    private static List<String> npcs(Quests.Condition c) {
        List<String> out = new ArrayList<>();
        int n = c.match(0);
        for (int i = 1; i <= n && i < c.matches().size(); i++) {
            out.add(npc(c.match(i)));
        }
        return out.isEmpty() ? List.of("NPC") : out;
    }

    private static List<String> maps(Quests.Condition c) {
        List<String> out = new ArrayList<>();
        for (int i = 0; i < c.matches().size(); i++) {
            if (c.match(i) > 0) {
                out.add(map(c.match(i)));
            }
        }
        return out.isEmpty() ? List.of("?") : out;
    }

    private static String seconds(double ms) {
        long s = (long) (ms / 1000);
        if (s >= 3600) {
            return s / 3600 + w(" h") + (s % 3600 / 60 > 0 ? " " + s % 3600 / 60 + w(" min") : "");
        }
        return s >= 60 ? s / 60 + w(" min") + (s % 60 > 0 ? " " + s % 60 + w(" s") : "") : s + w(" s");
    }

    /** A reward in Russian, such as 425 000 000 experience. */
    public static String reward(Quests.Reward r) {
        String what = switch (r.lootId()) {
            case "currency_experience" -> "experience";
            case "currency_honour" -> "honor";
            case "currency_credits" -> "credits";
            case "currency_uridium" -> "uridium";
            default -> r.lootId();
        };
        return String.format(java.util.Locale.ROOT, "%,d", r.amount()).replace(',', ' ') + " " + what;
    }

    /** The quest types in Russian, such as mission or daily. */
    public static String type(List<Integer> types) {
        for (int t : types) {
            String s = switch (t) {
                case Quests.STARTER -> w("starter");
                case Quests.MISSION -> w("mission");
                case Quests.DAILY -> w("daily");
                case Quests.CHALLENGE -> w("challenge");
                case Quests.EVENT -> w("event");
                case Quests.WEEKLY -> w("weekly");
                case Quests.BATTLEPASS -> "Battle Pass";
                case Quests.DIMINISHING -> w("decreasing");
                case Quests.SEASONPASS -> "Season Pass";
                default -> null;
            };
            if (s != null) {
                return s;
            }
        }
        return w("quest");
    }
}
