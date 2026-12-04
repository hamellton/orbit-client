package orbit.app.gui.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;
import java.util.Set;
import orbit.config.BotConfig;
import orbit.config.Json;
import orbit.world.maps.MapCatalog;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The tabs give back exactly the config they were loaded with (no silent changes on save). */
class SectionsTest {

    @BeforeAll
    static void headless() {
        System.setProperty("java.awt.headless", "true");
    }

    static List<Section> sections() {
        MapCatalog maps = MapCatalog.bundled();
        GeneralSection general = new GeneralSection(maps);
        return List.of(general, new KillSection(maps), new CollectSection(), new PetSection(),
                new SafetySection(), new ZonesSection(maps), new CubikonSection(), new GateSection(), new BuySection(),
                new GroupSection(), new PalladiumSection(), new QuestsSection(), new SeasonSection(general));
    }

    static BotConfig roundTrip(BotConfig c) {
        List<Section> s = sections();
        s.forEach(x -> x.load(c));
        BotConfig out = c;
        for (Section x : s) {
            out = x.apply(out);
        }
        return out;
    }

    static BotConfig sample() throws Exception {
        List<String> rows = new java.util.ArrayList<>();
        for (int y = 0; y < 30; y++) {
            rows.add(y < 3 ? "###" + ".".repeat(27) : ".".repeat(30));
        }
        BotConfig c = BotConfig.empty()
                .withModule(BotConfig.Module.CUBIKON)
                .withGeneral(new BotConfig.General(26, new BotConfig.ShipMode(1, "drone_formation_f-01-tu"),
                        new BotConfig.ShipMode(2, "drone_formation_f-09-mo"),
                        new BotConfig.ShipMode(2, null), true, false, 300, false, true, true, false))
                .withNpcs(Map.of(
                        "-=[ Cubikon ]=-", new BotConfig.NpcRule(550, -100, true, Set.of("IGNORE_OWNERSHIP", "K"), Set.of(18, 22, 26, -1), null),
                        "-=[ Protegit ]=-", new BotConfig.NpcRule(500, 50, false, Set.of("PASSIVE"), Set.of(), "ammunition_laser_mcb-50")))
                .withLoot(new BotConfig.Loot("ammunition_laser_ucb-100", "ammunition_laser_sab-50",
                        0.92, 120_000, null, true, 15_500, "ammunition_rocket_plt-2021", true, true,
                        List.of("ammunition_laser_mcb-25", "ammunition_laser_lcb-10")))
                .withCollect(new BotConfig.Collect(Map.of("BONUS_BOX", new BotConfig.BoxRule(true, 150, 1)), 400, true, true))
                .withPet(new BotConfig.Pet(true, "ENEMY_LOCATOR"))
                .withSafety(new BotConfig.Safety(0.5, 0.65, 0.05, 0.45, new BotConfig.ShipMode(2, "some_future_formation"),
                        new BotConfig.Heal(0.6, -1, -1), 1000, "BASE", 10, 10).withJumps(0.15, true))
                .withZones(Map.of(26, new BotConfig.Zones(null, new BotConfig.ZoneGrid(30, rows))))
                .withModuleSettings("cubikon", Json.MAPPER.readTree("""
                        {"spots": [[7500, 3900], [13400, 3900], [13400, 7900], [7500, 7900]], "arriveDistance": 450,
                         "waitSeconds": 90, "collectBoxes": true, "boxesDuringFight": false, "boxesWhileCubikonHpAbove": 0.25, "waitKill": "ATTACKERS",
                         "waitKillRange": 1200, "chaseFromSpot": true, "spotMode": "LEARNED", "learnSpawns": false,
                         "maps": [22, 26], "mapMode": "ROUND",
                         "mapSchedule": [{"from": "08:00", "to": "12:00", "maps": [18]}, {"from": "22:00", "to": "02:00", "maps": [18, 26]}],
                         "travel": "JUMP_CPU", "jumpUridiumPerDay": 3000}"""))
                .withModuleSettings("gate", Json.MAPPER.readTree("{\"gateId\": 71, \"kamikaze\": {\"enabled\": true, \"minNpcs\": 5}}"))
                .withDescription("Кубы на 3-6");
        return new BotConfig(c.schema(), c.description(), c.module(), c.general(), c.npcs(), c.loot(), c.collect(), c.pet(),
                c.safety(), c.zones(), Map.of(26, List.of(new BotConfig.SafetySpot("PORTAL", 1000, 2000, "ALWAYS", "NEVER"))),
                c.modules(), Map.of("darkbot.GROUP", Json.MAPPER.readTree("{\"ACCEPT_INVITES\": false}")),
                new BotConfig.Buy(true, List.of(new BotConfig.BuyRule("ammunition_laser_lcb-10", 10_000, 50_000),
                        new BotConfig.BuyRule("ammunition_rocket_plt-2026", 200, 1_000)), 1_000_000, 5_000))
                .withSession(new BotConfig.Session(120, 20, 10))
                .withFlee(new BotConfig.Flee(BotConfig.FleeMode.LIST, Set.of("theKing", "[RS]"), Set.of("[FR]"), 1_500, 45,
                        false, 120))
                .withGroup(new BotConfig.GroupRules(BotConfig.Accept.LIST, true, true, Set.of("Friend", "[TAG]"), true, false,
                        "Friend", Boolean.TRUE));
    }

    @Test
    void tabsKeepTheConfig() throws Exception {
        BotConfig c = sample();
        assertEquals(c, roundTrip(c));
    }

    @Test
    void palladiumKeepsTheDarkBotSettings() throws Exception {
        // the reference plugin's Palladium Hangar settings, as imported (invented hangar numbers)
        com.fasterxml.jackson.databind.node.ObjectNode m = Json.MAPPER.createObjectNode();
        m.put("goPortalChange", false).put("sellOnDie", true).put("ignoreSID", false)
                .put("collectHangar", 123_456).put("sellHangar", 123_457).put("aditionalWaitingTime", 5);
        BotConfig c = BotConfig.empty().withModule(BotConfig.Module.PALLADIUM).withModuleSettings("palladium", m);
        assertEquals(Json.MAPPER.valueToTree(c), Json.MAPPER.valueToTree(roundTrip(c)));
    }

    @Test
    void theBehemothWaitPointsSurviveTheTabs() throws Exception {
        // wait points set on the zones tab, kept in modules.behemoth.waitPoints
        com.fasterxml.jackson.databind.node.ObjectNode m = Json.MAPPER.createObjectNode();
        com.fasterxml.jackson.databind.node.ObjectNode wp = m.putObject("waitPoints");
        wp.putArray("306").add(19_400).add(7_500);
        wp.putArray("307").add(5_370).add(5_740);
        m.put("trainStyle", "v2");
        BotConfig c = BotConfig.empty().withModule(BotConfig.Module.BEHEMOTH).withModuleSettings("behemoth", m);
        BotConfig out = roundTrip(c);
        assertEquals(c.moduleSettings("behemoth").get("waitPoints"), out.moduleSettings("behemoth").get("waitPoints"));
        assertEquals("v2", out.moduleSettings("behemoth").path("trainStyle").asText());
    }

    @Test
    void theBehemothStylesAreTheTwoDefaultConfigsAndAnyHandChangeIsOwn() throws Exception {
        orbit.config.ConfigStore store = new orbit.config.ConfigStore(
                java.nio.file.Files.createTempDirectory("behe-style"));
        BotConfig v1 = store.load("Behemoth Avoid Trains v1");
        BotConfig v2 = store.load("Behemoth Avoid Trains v2");
        BehemothSection s = new BehemothSection();
        s.load(v2);
        assertEquals(BehemothSection.BOLD, s.style(), "the bold default is «Смело»");
        var saved = s.apply(v2).moduleSettings("behemoth");
        for (String k : List.of("trainStyle", "waitInZone", "dodgeMax", "dodgeMargin", "maps")) {
            assertEquals(v2.moduleSettings("behemoth").get(k), saved.get(k), k + " kept on save");
        }
        s.load(v1);
        assertEquals(BehemothSection.CAREFUL, s.style(), "the careful default is «Осторожно»");
        com.fasterxml.jackson.databind.node.ObjectNode own = v2.moduleSettings("behemoth").deepCopy();
        own.put("fightBoxesCrowd", false);
        s.load(v2.withModuleSettings("behemoth", own));
        assertEquals(null, s.style(), "a hand change is the user's own");
        assertEquals(false, s.apply(v2.withModuleSettings("behemoth", own)).moduleSettings("behemoth")
                .path("fightBoxesCrowd").asBoolean(true), "and kept");
    }

    @Test
    void theEbgTabGivesBackTheDefaultsEternalSettings() throws Exception {
        orbit.config.ConfigStore store = new orbit.config.ConfigStore(
                java.nio.file.Files.createTempDirectory("ebg-tab"));
        for (String name : List.of("EBG", "EBG 256", "EBG Fast")) {
            BotConfig c = store.load(name);
            EbgSection s = new EbgSection();
            s.load(c);
            s.showFine(true);
            BotConfig out = s.apply(c);
            assertEquals(c.moduleSettings("gate").path("gates"), out.moduleSettings("gate").path("gates"), name);
            for (String k : List.of("runs", "map", "craft", "brakeOnWave", "brakeAction", "splitUberKristallon")) {
                assertEquals(c.moduleSettings("gate").path("eternal").path(k).asText(),
                        out.moduleSettings("gate").path("eternal").path(k).asText(), name + ": " + k);
            }
        }
    }

    @Test
    void emptyConfigStaysEmpty() {
        BotConfig c = BotConfig.empty();
        assertEquals(c, roundTrip(c));
    }

    @Test
    void badInputIsRefused() throws Exception {
        BotConfig c = sample().withSafety(new BotConfig.Safety(0.9, 0.5, 0.5, 0, null, null, 10, null, 10, 10));
        List<Section> s = sections();
        s.forEach(x -> x.load(c));
        assertThrows(IllegalArgumentException.class, () -> s.get(4).apply(c));
    }

    @Test
    void days() {
        assertEquals(Set.of(), Days.parse("все"));
        assertEquals(Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY),
                Days.parse("Пн-Пт"));
        assertEquals(Set.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY, DayOfWeek.MONDAY), Days.parse("Сб-Пн"));
        assertEquals("Пн-Пт", Days.text(Days.parse("пн-пт")));
        assertEquals("Сб, Вс", Days.text(Days.parse("Сб, Вс")));
        assertThrows(IllegalArgumentException.class, () -> Days.parse("Пн-Xx"));
    }

    @Test
    void theQuestsTabKeepsItsChoices() {
        com.fasterxml.jackson.databind.node.ObjectNode q = com.fasterxml.jackson.databind.node.JsonNodeFactory.instance.objectNode();
        q.putArray("types").add("DAILY").add("MISSION");
        q.putArray("do").add("KILL").add("MAP");
        q.put("revisitMinutes", 120);
        q.putArray("first").add(122004);
        q.putArray("skip").add(122001);
        BotConfig c = BotConfig.empty().withModule(BotConfig.Module.QUESTS).withModuleSettings("quests", q);
        BotConfig out = roundTrip(c);
        var m = out.modules().get("quests");
        org.junit.jupiter.api.Assertions.assertEquals("[\"DAILY\",\"MISSION\"]", m.path("types").toString());
        org.junit.jupiter.api.Assertions.assertEquals("[\"KILL\",\"MAP\"]", m.path("do").toString());
        org.junit.jupiter.api.Assertions.assertEquals(120, m.path("revisitMinutes").asInt());
        org.junit.jupiter.api.Assertions.assertEquals("[122004]", m.path("first").toString(), "marks kept");
        org.junit.jupiter.api.Assertions.assertEquals("[122001]", m.path("skip").toString());
        // a config of another module gets no quests section
        org.junit.jupiter.api.Assertions.assertFalse(roundTrip(BotConfig.empty()).modules().containsKey("quests"));
    }

    @Test
    void quests_alongside_aConfigOfAnotherModuleKeepsJustItsSwitch() throws Exception {
        // the Mimesis configs since 2026-11-19: only alongside in the quests section — none of the module's keys added
        BotConfig c = BotConfig.empty().withModule(BotConfig.Module.MIMESIS).withModuleSettings("quests",
                Json.MAPPER.readTree("{\"alongside\": true, \"trek\": false}"));
        assertEquals(c, roundTrip(c));
    }

    @Test
    void theQuestsSelectorSwitchesTheModuleAndBack() {
        MapCatalog maps = MapCatalog.bundled();
        GeneralSection general = new GeneralSection(maps);
        SeasonSection season = new SeasonSection(general);
        BotConfig c = BotConfig.empty().withModule(BotConfig.Module.MIMESIS);
        general.load(c);
        season.load(c);
        org.junit.jupiter.api.Assertions.assertFalse(season.on(), "off: nothing set");
        // the main-module choice: the header's module becomes Quests
        click(season, "Главный модуль");
        assertEquals(BotConfig.Module.QUESTS, general.selectedModule());
        // the alongside choice: back to the module it was
        click(season, "Попутно");
        assertEquals(BotConfig.Module.MIMESIS, general.selectedModule());
        BotConfig out = season.apply(general.apply(c));
        org.junit.jupiter.api.Assertions.assertTrue(out.modules().get("quests").path("alongside").asBoolean());
        // the module switched to Quests in the header: the selector follows
        general.selectModule(BotConfig.Module.QUESTS);
        org.junit.jupiter.api.Assertions.assertTrue(season.on());
    }

    /** Clicks the selector's radio button whose text starts with {@code prefix}. */
    static void click(SeasonSection s, String prefix) {
        java.util.ArrayDeque<java.awt.Component> q = new java.util.ArrayDeque<>(List.of(s.view()));
        while (!q.isEmpty()) {
            java.awt.Component c = q.poll();
            if (c instanceof javax.swing.JRadioButton r && r.getText().startsWith(prefix)) {
                r.doClick();
                return;
            }
            if (c instanceof java.awt.Container k) {
                q.addAll(List.of(k.getComponents()));
            }
        }
        throw new AssertionError("no " + prefix);
    }
}
