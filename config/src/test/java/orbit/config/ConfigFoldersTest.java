package orbit.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigFoldersTest {

    static final List<String> DEFAULTS = List.of("Behemoth", "Behemoth Bold", "Behemoth Careful", "Behemoth Follow", "Behemoth Leader", "Behemoth Train", "Behemoth Train Follow", "Blacklight Impulse", "Blacklight Invoke 1-BL",
            "Blacklight Invoke 2-BL", "Blacklight Invoke 3-BL",
            "Blacklight Invoke Train 1-BL", "Blacklight Invoke Train 2-BL", "Blacklight Invoke Train 3-BL", "Cubikon", "EBG", "EBG 256", "EBG Fast", "Galaxy Gates ABG", "Galaxy Gates ABG Fast", "Galaxy Gates Fiesta", "Galaxy Gates Kappa", "Galaxy Gates LoW",
            "Galaxy Gates Trinity", "Galaxy Gates Zeta", "Mimesis EIC 2-4", "Mimesis MMO 1-4",
            "Mimesis VRU 3-4", "Palladium");

    /** Every config of the program folder «Default», over its categories, sorted. */
    static List<String> defaults(ConfigStore store) throws IOException {
        List<String> out = new java.util.ArrayList<>();
        store.folders().forEach((f, names) -> {
            if (ConfigStore.isProgramFolder(f) && !f.equals(ConfigStore.LEVELING_FOLDER)) {
                out.addAll(names);
            }
        });
        out.sort(String.CASE_INSENSITIVE_ORDER);
        return out;
    }

    @Test
    void theDefaultsAreGroupedByCategoryOnlyForTheWindows(@TempDir Path dir) throws IOException {
        // by design: «Default» split into categories to find a config fast; names and loading stay as they were
        ConfigStore store = new ConfigStore(dir);
        List<String> folders = List.copyOf(store.folders().keySet());
        assertEquals(List.of("Default · Farming", "Default · Galaxy Gates", "Default · Eternal Gate", "Default · Behemoth",
                "Default · Blacklight", "Default · Mimesis", ConfigStore.LEVELING_FOLDER), folders.subList(0, 7));
        assertEquals(List.of("Galaxy Gates ABG", "Galaxy Gates ABG Fast", "Galaxy Gates Fiesta", "Galaxy Gates Kappa", "Galaxy Gates LoW", "Galaxy Gates Trinity",
                "Galaxy Gates Zeta"), store.folders().get("Default · Galaxy Gates"));
        assertEquals("Default · Farming", store.folderOf("Cubikon"));
        for (String f : folders.subList(0, 7)) {
            assertTrue(ConfigStore.isProgramFolder(f), f);
        }
        assertFalse(ConfigStore.isProgramFolder("Defaults"));
        assertThrows(IllegalArgumentException.class, () -> store.createFolder("Default · Mine"));
        assertEquals(store.list().size(), new java.util.HashSet<>(store.list()).size());
    }

    @Test
    void aRenamedDefaultStillOpensByItsOldName(@TempDir Path dir) throws IOException {
        ConfigStore store = new ConfigStore(dir);
        assertTrue(store.exists("Behemoth Avoid Trains v2"));
        assertEquals(store.load("Behemoth Bold"), store.load("Behemoth Avoid Trains v2"));
        assertEquals(store.load("Behemoth Careful"), store.load("Behemoth Avoid Trains v1"));
        assertTrue(store.folders().values().stream().noneMatch(l -> l.contains("Behemoth Avoid Trains v2")),
                "listed under the new name only");
    }

    @Test
    void theProgramsDefaultsAreListedFirstAndRead(@TempDir Path dir) throws IOException {
        ConfigStore store = new ConfigStore(dir);
        assertEquals(DEFAULTS, defaults(store));
        assertTrue(store.folders().keySet().iterator().next().startsWith(ConfigStore.DEFAULT_FOLDER));
        for (String n : DEFAULTS) {
            assertTrue(store.isDefault(n), n);
            BotConfig c = store.load(n);
            assertTrue(c.description().startsWith("[Default]"), n);
            assertFalse(c.modules().containsKey("enrich"), n + ": neutral");
        }
        assertEquals(BotConfig.Module.GALAXY_GATE, store.load("Galaxy Gates ABG").module());
        BotConfig zeta = store.load("Galaxy Gates Zeta");
        assertEquals("ammunition_laser_mcb-50", zeta.loot().ammo());
        assertEquals(java.util.List.of("ammunition_laser_ucb-100"), zeta.loot().fallback());
        assertEquals(590, zeta.npc("-=[ StreuneR ]=- ζ31").radius(), 0.1, "the reference Zeta radii, case kept");
        assertEquals(550, zeta.npc("-=[ Streuner ]=- ζ30").radius(), 0.1);
        assertEquals("kappa", store.load("Galaxy Gates Kappa").modules().get("gate").path("gates").get(0).path("gate").asText());
        assertEquals(BotConfig.Module.PALLADIUM, store.load("Palladium").module());
        assertEquals(26, store.load("Cubikon").general().workingMap(), "Venus, 3-6");
    }

    @Test
    void aDefaultIsNeverWrittenButCopied(@TempDir Path dir) throws IOException {
        ConfigStore store = new ConfigStore(dir);
        BotConfig c = store.load("Cubikon");
        assertThrows(IOException.class, () -> store.save("Cubikon", c));
        assertThrows(IOException.class, () -> store.delete("Cubikon"));
        assertThrows(IOException.class, () -> store.rename("Cubikon", "x"));
        assertThrows(IOException.class, () -> store.move("Cubikon", "Mine"));
        store.copy("Cubikon", "My cubes", "Cubikon");
        assertEquals("Cubikon", store.folderOf("My cubes"));
        assertTrue(Files.exists(dir.resolve("Cubikon/My cubes.json")));
        assertEquals(c.module(), store.load("My cubes").module());
        assertThrows(IllegalArgumentException.class, () -> store.createFolder("Default"));
    }

    @Test
    void foldersHoldConfigsByUniqueNames(@TempDir Path dir) throws IOException {
        ConfigStore store = new ConfigStore(dir, false);
        store.save("a", BotConfig.empty());
        store.createFolder("Blacklight");
        store.move("a", "Blacklight");
        assertEquals("Blacklight", store.folderOf("a"));
        assertEquals(BotConfig.empty(), store.load("a"), "found in its folder by its name");
        store.save("a", BotConfig.empty().withModule(BotConfig.Module.CUBIKON));
        assertTrue(Files.exists(dir.resolve("Blacklight/a.json")), "saved where it is");
        assertFalse(Files.exists(dir.resolve("a.json")));
        assertTrue(store.modified("a") > 0);
        assertThrows(IOException.class, () -> store.deleteFolder("Blacklight"), "not empty");
        store.renameFolder("Blacklight", "BL");
        assertEquals("BL", store.folderOf("a"));
        store.move("a", "");
        store.deleteFolder("BL");
        assertEquals(List.of("a"), store.folders().get(""));
        assertThrows(IOException.class, () -> store.copy("a", "a"));
    }

    @Test
    void aUsersConfigNamedLikeADefaultInAnotherCaseIsItsOwn(@TempDir Path dir) throws IOException {
        // macOS: CUBIKON.json is found by «Cubikon.json» too
        ConfigStore store = new ConfigStore(dir);
        store.createFolder("Cubikon");
        // an old config of the user's, from before the defaults (a new one so named is refused)
        Json.MAPPER.writeValue(dir.resolve("Cubikon/CUBIKON.json").toFile(), BotConfig.empty());
        assertThrows(IOException.class, () -> store.save("Other", "cubikon", BotConfig.empty()), "case only");
        assertTrue(store.isDefault("Cubikon"), "the program's one");
        assertEquals("Default · Farming", store.folderOf("Cubikon"));
        assertEquals("Cubikon", store.folderOf("CUBIKON"));
        assertEquals(BotConfig.Module.CUBIKON, store.load("Cubikon").module());
        assertEquals(BotConfig.empty(), store.load("CUBIKON"));
    }

    @Test
    void allStartersFollowTheSameQuestRules(@TempDir Path dir) throws IOException {
        // the starters of the three companies are kept the same (required behaviour): a quest rule, such as the boss
        // quests skipped, goes into every «Leveling … Quests» config
        ConfigStore store = new ConfigStore(dir);
        var mmo = store.load("Leveling MMO Quests").modules().get("quests");
        for (String n : List.of("Leveling EIC Quests", "Leveling VRU Quests")) {
            assertEquals(mmo, store.load(n).modules().get("quests"), n);
        }
        assertTrue(mmo.path("skip").size() > 0, "boss quests skipped");
    }

    @Test
    void aUsersConfigNamedAsADefaultIsShownOnceInItsOwnFolder(@TempDir Path dir) throws IOException {
        // «EBG 256» became a default while a user's «EBG 256» stays in its folder (2026-12-03): that one wins, listed once
        Files.createDirectories(dir.resolve("256 EBG FAST"));
        ConfigStore store = new ConfigStore(dir);
        Files.writeString(dir.resolve("256 EBG FAST").resolve("EBG 256.json"), ConfigStore.bundled().get("EBG 256"));
        assertTrue(!defaults(store).contains("EBG 256"));
        assertEquals(List.of("EBG 256"), store.folders().get("256 EBG FAST"));
        assertEquals(1, store.list().stream().filter("EBG 256"::equals).count());
        assertTrue(!store.isDefault("EBG 256"));
        assertEquals("256 EBG FAST", store.folderOf("EBG 256"));
    }

    @Test
    void theStartersTakeBonusBoxesOnlyTillLevelTwelve(@TempDir Path dir) throws IOException {
        // the chosen setting: from level 12 no bonus boxes; every other box as it was
        ConfigStore store = new ConfigStore(dir);
        for (String f : List.of("EIC", "MMO", "VRU")) {
            for (String m : List.of("Quests", "x-1", "x-2", "x-3", "x-6", "x-7", "Promerium")) {
                String n = "Leveling " + f + " " + m;
                var boxes = store.load(n).collect().boxes();
                var bonus = boxes.get("BONUS_BOX");
                assertEquals(12, bonus.untilLevel(), n);
                assertTrue(bonus.takenAt(11) && !bonus.takenAt(12) && !bonus.takenAt(20) && bonus.takenAt(0), n);
                boxes.forEach((type, r) -> {
                    if (!type.equals("BONUS_BOX")) {
                        assertEquals(null, r.untilLevel(), n + " " + type);
                    }
                });
            }
        }
        assertTrue(new BotConfig.BoxRule(true, 0, 0).takenAt(30), "no limit: at any level");
        assertTrue(!new BotConfig.BoxRule(false, 0, 0, 12).takenAt(5), "not collected at all stays so");
    }

    @Test
    void theLevelingConfigsAreAProgramFolderOfTheirOwn(@TempDir Path dir) throws IOException {
        ConfigStore store = new ConfigStore(dir);
        List<String> leveling = List.of("Leveling EIC Promerium", "Leveling EIC Quests", "Leveling EIC x-1", "Leveling EIC x-2",
                "Leveling EIC x-3", "Leveling EIC x-6", "Leveling EIC x-7", "Leveling EIC Zeta", "Leveling MMO Promerium",
                "Leveling MMO Quests", "Leveling MMO x-1", "Leveling MMO x-2", "Leveling MMO x-3", "Leveling MMO x-6",
                "Leveling MMO x-7", "Leveling MMO Zeta", "Leveling Palladium", "Leveling Trinity", "Leveling VRU Promerium",
                "Leveling VRU Quests", "Leveling VRU x-1", "Leveling VRU x-2", "Leveling VRU x-3", "Leveling VRU x-6",
                "Leveling VRU x-7", "Leveling VRU Zeta");
        assertEquals(leveling, store.folders().get(ConfigStore.LEVELING_FOLDER));
        assertEquals(DEFAULTS, defaults(store), "Default unchanged");
        assertEquals(ConfigStore.LEVELING_FOLDER, List.copyOf(store.folders().keySet()).get(6), "after Default's categories");
        for (String n : leveling) {
            assertTrue(store.isDefault(n), n);
            assertEquals(ConfigStore.LEVELING_FOLDER, store.folderOf(n));
            BotConfig c = store.load(n);
            assertTrue(c.description().startsWith("[Leveling]"), n);
            assertEquals(n.endsWith("Quests") ? BotConfig.Module.QUESTS : n.endsWith("Palladium") ? BotConfig.Module.PALLADIUM
                    : n.endsWith("Trinity") || n.endsWith("Zeta") ? BotConfig.Module.GALAXY_GATE : BotConfig.Module.KILL_COLLECT,
                    c.module(), n);
            if (n.endsWith("Zeta")) {
                // the Sunday Zeta (the chosen setting): MCB-50, then MCB-25, then LCB-10; in a gate only the base revives
                assertEquals("ammunition_laser_mcb-50", c.loot().ammo(), n);
                assertEquals(List.of("ammunition_laser_mcb-25", "ammunition_laser_lcb-10"), c.loot().fallback(), n);
                assertEquals("BASE", c.safety().revive(), n);
                continue;
            }
            assertEquals("ammunition_laser_lcb-10", c.loot().ammo());
            assertEquals("PORTAL", c.safety().revive()); // as the other configs (the chosen setting)
            assertThrows(IOException.class, () -> store.save(n, c), "read-only");
        }
        assertNull(TrinityConfigs.problem(store.load("Leveling Trinity")), "the starters' daily Trinity: Trinity alone");
        assertEquals(93, store.load("Leveling Palladium").general().workingMap(), "5-3");
        assertEquals(Boolean.TRUE, store.load("Leveling Palladium").pet().buyFuel(), "the P.E.T.'s fuel bought on the stage");
        assertEquals(1, store.load("Leveling MMO x-1").general().workingMap());
        assertEquals(5, store.load("Leveling EIC x-1").general().workingMap());
        assertEquals(9, store.load("Leveling VRU x-1").general().workingMap());
        assertEquals(3, store.load("Leveling MMO x-3").general().workingMap(), "1-3");
        assertEquals(19, store.load("Leveling MMO x-7").general().workingMap(), "1-7");
        assertEquals(22, store.load("Leveling EIC x-6").general().workingMap(), "2-6");
        assertEquals(27, store.load("Leveling VRU x-7").general().workingMap(), "3-7");
        assertEquals(6, store.load("Leveling EIC x-2").general().workingMap(), "2-2");
        // the palladium stage's promerium trip (docs/LEVELING.md «Promerium trips»): x-7's Kristallin and Kristallon on the
        // main ship, every NPC cargo picked; the engines kept up to 10 000 in every config before the stage
        java.util.Map<String, Integer> trips = java.util.Map.of("MMO", 19, "EIC", 23, "VRU", 27);
        for (var trip : trips.entrySet()) {
            String f = trip.getKey();
            int map = trip.getValue();
            BotConfig t = store.load("Leveling " + f + " Promerium");
            assertEquals(map, t.general().workingMap(), f);
            assertEquals(java.util.Set.of("-=[ Kristallin ]=-", "-=[ Kristallon ]=-"), t.npcs().entrySet().stream()
                    .filter(e -> e.getValue().kill()).map(java.util.Map.Entry::getKey).collect(java.util.stream.Collectors.toSet()), f);
            for (String box : List.of("FROM_SHIP", "TURKEY_CARGO", "CANDY_CARGO", "PROSPEROUS_CARGO")) {
                assertTrue(t.collect().boxes().get(box).collect(), f + " " + box);
            }
            assertFalse(t.modules().get("enrich").path("cargoWhenLow").asBoolean(true), f);
        }
        for (String n : leveling) {
            var drive = store.load(n).modules().get("enrich");
            if (drive != null && !n.endsWith("Palladium")) {
                assertEquals(10_000, drive.path("items").path("drive").path("below").asLong(), n);
            }
        }
        assertEquals("STARTER", store.load("Leveling VRU Quests").modules().get("quests").path("types").get(0).asText(),
                "the tutorial first");
        assertThrows(IllegalArgumentException.class, () -> store.createFolder("Leveling"));
        assertTrue(ConfigStore.isProgramFolder(ConfigStore.LEVELING_FOLDER));
        assertFalse(ConfigStore.isProgramFolder("Tests"));
        store.copy("Leveling MMO x-1", "my x-1");
        assertEquals("", store.folderOf("my x-1"), "a copy leaves the program folder");
    }
}
