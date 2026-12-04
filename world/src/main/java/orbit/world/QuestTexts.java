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
    static final Map<Integer, String> ORES = Map.ofEntries(Map.entry(1, w("прометий")), Map.entry(2, w("эндуриум")),
            Map.entry(3, w("тербий")), Map.entry(4, w("ксеномит")), Map.entry(11, w("прометид")), Map.entry(12, w("дюраниум")),
            Map.entry(13, w("промериум")), Map.entry(14, w("сепром")), Map.entry(15, w("палладий")), Map.entry(42, w("осмий")));

    public static String ore(int id) {
        return id == 0 ? w("любой руды") : ORES.containsKey(id) ? w(ORES.get(id)) : w("руды №") + id;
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
        return on.isEmpty() ? text : text + w(" (на ") + String.join(w(" или "), on.stream().map(QuestTexts::map).toList()) + ")";
    }

    private static String bare(Quests.Condition c) {
        return switch (c.type()) {
            case Quests.KILL_NPC -> w("убить ") + npc(c.match(0));
            case Quests.KILL_NPCS -> w("убить ") + String.join(w(" или "), npcs(c));
            case Quests.DAMAGE_NPCS -> w("урон по ") + String.join(w(" или "), npcs(c));
            case Quests.COLLECT -> w("собрать ") + ore(c.match(0));
            // «visit maps» (VISIT_MULTIPLE_MAPS): its matches are map ids, any of them (20006: [2] = 1-2)
            case Quests.VISIT_MAP_TYPE -> w("побывать на ") + String.join(w(" или "), c.matches().stream()
                    .map(m -> { try { return map(Integer.parseInt(m.strip())); } catch (RuntimeException e) { return m; } })
                    .toList());
            case Quests.FINISH_STARTER_GATE -> w("пройти стартовые врата");
            case Quests.VISIT_MAP_ASSET -> w("посетить ") + switch (c.match(0)) {
                case 46 -> w("штаб компании");
                case 48 -> w("ангар станции");
                case 50 -> w("торговлю рудой");
                case 53 -> w("ремонт станции");
                default -> w("объект карты");
            };
            case Quests.PUT_ITEM_IN_SLOT_BAR -> w("положить на панель ") + (c.matches().isEmpty() ? w("предмет")
                    : item(c.matches().get(c.matches().size() - 1)));
            case Quests.SELL_ORE -> w("продать ") + ore(c.match(0));
            case Quests.COLLECT_LOOT -> w("собрать ") + (c.matches().isEmpty() ? w("предметы") : c.matches().get(0));
            case Quests.REFINE_ORE -> w("переработать ") + (c.matches().isEmpty() ? w("руду") : c.matches().get(0));
            case Quests.COLLECT_BONUS_BOX -> w("собрать бонусные ящики");
            case Quests.SALVAGE -> w("подобрать груз с NPC") + (c.match(4) > 0 ? " (" + ore(c.match(4)) + ")" : "")
                    + (c.match(2) > 0 ? ": " + npc(c.match(2)) : "");
            case Quests.VISIT_MAP -> w("побывать на ") + map(c.match(0));
            case Quests.MAP, Quests.ON_MAP -> w("на карте ") + String.join(w(" или "), maps(c));
            // x, y and the map (the client's CoordinatesCondition calls it z: 200 is LoW, the point of 408001 and the other
            // epic missions is there — the user's word 2026-12-01), then the radius
            case Quests.COORDINATES -> w("долететь до ") + c.match(0) / 100 + "/" + c.match(1) / 100 + " ("
                    + map(c.match(2)) + ")";
            case Quests.TRAVEL -> w("пролететь");
            case Quests.KILL_PLAYERS, Quests.KILL_PLAYER -> w("убить игроков");
            case Quests.DAMAGE_PLAYERS -> w("урон по игрокам");
            case Quests.AVOID_DEATH -> c.target() > 0 ? w("умереть не больше ") + (long) c.target() + w(" раз") : w("не умереть");
            case Quests.ENDURANCE -> w("продержаться ") + seconds(c.target());
            case Quests.REAL_TIME_HASTE -> w("успеть за ") + seconds(c.target()) + w(" (осталось ") + seconds(c.current()) + ")";
            case Quests.MISCELLANEOUS -> w("особое условие");
            case Quests.TIMER, Quests.HASTE, Quests.COUNTDOWN -> c.target() > 0
                    ? w("за ") + seconds(c.target()) + w(" (прошло ") + seconds(c.current()) + ")" : w("на время");
            case Quests.LEVEL -> w("достичь ") + (long) c.target() + w(" уровня");
            case Quests.VISIT_QUEST_GIVER -> w("к квестодателю");
            case Quests.FINISH_GALAXY_GATE -> w("пройти врата ") + map(c.match(1));
            case Quests.CARGO -> w("подобрать грузовые ящики");
            case Quests.COLLECT_BUILT_RECIPE -> w("собрать скрафченное") + (c.matches().isEmpty() ? w(" (любой рецепт)")
                    : ": " + c.matches().get(0));
            case Quests.COMPLETED_OBJECTIVES -> w("выполнить задания квестов");
            case Quests.COMPLETE_SEASON_PASS_QUESTS -> w("выполнить миссии Season Pass");
            case Quests.DURING_EVENT -> w("во время события ") + (c.matches().isEmpty() ? "" : c.matches().get(0));
            case Quests.SPEND_AMMUNITION -> w("выстрелить ") + switch (c.match(0)) {
                case 1 -> w("лазерными боеприпасами");
                case 2 -> w("ракетами");
                default -> w("боеприпасами");
            };
            case Quests.USE_ORE_UPDATE -> w("улучшить рудой ") + (c.matches().size() < 2 ? w("в лаборатории")
                    : switch (c.matches().get(0)) {
                        case "LASER" -> "лазеры";
                        case "ROCKET" -> "ракеты";
                        case "SPEED" -> "двигатель";
                        case "SHIELD" -> "щит";
                        default -> c.matches().get(0);
                    } + " (" + item("resource_ore_" + c.matches().get(1).toLowerCase()) + ")");
            case Quests.FINISH_GALAXY_GATES -> w("пройти любые из врат");
            case Quests.SPEND_ITEM -> w("потратить ") + (c.matches().isEmpty() ? w("предметы") : item(c.matches().get(0)));
            default -> OTHER.containsKey(c.type()) ? w(OTHER.get(c.type())) : w("условие ") + c.type();
        };
    }

    private static String item(String lootId) {
        String n = ItemNames.of(lootId);
        return n == null ? lootId : n;
    }

    /** The client's other condition types ({@code QuestConditionModule}), told by their kind only. */
    static final Map<Integer, String> OTHER = Map.ofEntries(Map.entry(0, w("условие квеста")), Map.entry(7, w("нанести урон")),
            Map.entry(8, w("не получать урона")), Map.entry(9, w("получить урон")), Map.entry(12, w("держаться на расстоянии")),
            Map.entry(14, w("без топлива")), Map.entry(15, w("быть рядом")), Map.entry(17, w("побывать на разных картах")),
            Map.entry(18, w("пустое условие")), Map.entry(20, w("боеприпасы")), Map.entry(21, w("сберечь боеприпасы")),
            Map.entry(24, w("украсть")), Map.entry(25, w("убить")), Map.entry(26, w("нанести урон")),
            Map.entry(31, w("урон по игрокам чужих фирм")), Map.entry(32, w("уничтожить объекты карты")),
            Map.entry(33, w("урон по объектам карты")), Map.entry(35, w("погибнуть")), Map.entry(36, w("не убивать NPC")),
            Map.entry(37, w("не убивать NPC")), Map.entry(38, w("не убивать игроков")), Map.entry(39, w("не наносить урон NPC")),
            Map.entry(40, w("не наносить урон игрокам")), Map.entry(41, w("не допустить")), Map.entry(42, w("прыгнуть")),
            Map.entry(43, w("не прыгать")), Map.entry(44, w("не двигаться")), Map.entry(45, w("множитель")),
            Map.entry(46, w("держаться подальше")), Map.entry(47, w("быть в группе")), Map.entry(48, w("убить кого угодно")),
            Map.entry(49, w("на сайте")), Map.entry(50, w("в клиенте")), Map.entry(54, w("особое условие")),
            Map.entry(56, w("выполнить квест")), Map.entry(57, w("быстрая покупка")), Map.entry(58, w("вступить в группу")),
            Map.entry(59, w("убить NPC только этими боеприпасами")), Map.entry(60, w("убить игроков только этими боеприпасами")),
            Map.entry(64, w("честь ниже нуля")), Map.entry(65, w("особая честь")), Map.entry(66, w("быть в клане")),
            Map.entry(68, w("пройти стартовые врата")), Map.entry(70, w("поставить предмет на панель")),
            Map.entry(71, w("побывать на картах типа")), Map.entry(73, w("пройти портал на карты типа")),
            Map.entry(74, w("включить объект карты")), Map.entry(75, w("посетить объект карты")),
            Map.entry(76, w("улучшить Скайлаб до уровня")), Map.entry(78, w("захватить маяк")),
            Map.entry(81, w("набрать влияние")), Map.entry(82, w("задание")), Map.entry(83, w("побывать в зоне помех")),
            Map.entry(84, w("успеть до даты")), Map.entry(86, w("собрать ящики типа")), Map.entry(88, w("включить процессор")),
            Map.entry(90, w("пройти волну врат")), Map.entry(91, w("очки Астрального вознесения")),
            Map.entry(92, w("собрать трофейные ящики типа")), Map.entry(93, w("потратить ингредиенты рецептов")),
            Map.entry(94, w("есть золотой пропуск")), Map.entry(96, w("войти в игру")),
            Map.entry(98, w("получить корабль")), Map.entry(99, w("получить дизайн корабля")),
            Map.entry(100, w("пополнение на сумму")), Map.entry(101, w("бустеры")));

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
            return s / 3600 + w(" ч") + (s % 3600 / 60 > 0 ? " " + s % 3600 / 60 + w(" мин") : "");
        }
        return s >= 60 ? s / 60 + w(" мин") + (s % 60 > 0 ? " " + s % 60 + w(" с") : "") : s + w(" с");
    }

    /** A reward in Russian, such as 425 000 000 experience. */
    public static String reward(Quests.Reward r) {
        String what = switch (r.lootId()) {
            case "currency_experience" -> "опыта";
            case "currency_honour" -> "чести";
            case "currency_credits" -> "кредитов";
            case "currency_uridium" -> "уридия";
            default -> r.lootId();
        };
        return String.format(java.util.Locale.ROOT, "%,d", r.amount()).replace(',', ' ') + " " + what;
    }

    /** The quest types in Russian, such as mission or daily. */
    public static String type(List<Integer> types) {
        for (int t : types) {
            String s = switch (t) {
                case Quests.STARTER -> w("начальный");
                case Quests.MISSION -> w("миссия");
                case Quests.DAILY -> w("ежедневный");
                case Quests.CHALLENGE -> w("испытание");
                case Quests.EVENT -> w("событие");
                case Quests.WEEKLY -> w("еженедельный");
                case Quests.BATTLEPASS -> "Battle Pass";
                case Quests.DIMINISHING -> w("убывающий");
                case Quests.SEASONPASS -> "Season Pass";
                default -> null;
            };
            if (s != null) {
                return s;
            }
        }
        return w("квест");
    }
}
