package orbit.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * The window's languages: English (the code's own texts, the default), Ukrainian and Russian from their files; a text
 * without a translation shows in English.
 */
class I18nTest {

    @AfterEach
    void back() {
        I18n.use(I18n.Lang.EN);
    }

    @Test
    void translatesByTheEnglishTextAndFallsBackToIt() {
        I18n.use(I18n.Lang.EN);
        assertEquals("Add…", I18n.t("Add…"));
        I18n.use(I18n.Lang.UK);
        assertEquals("Додати…", I18n.t("Add…"));
        assertEquals("No such text", I18n.t("No such text"), "no entry: English");
        I18n.use(I18n.Lang.RU);
        assertEquals("Добавить…", I18n.t("Add…"));
    }

    @Test
    void englishIsTheDefaultAndEveryOtherLanguageHasItsFile() {
        assertEquals(I18n.Lang.EN, I18n.DEFAULT);
        assertTrue(I18n.load(I18n.Lang.EN).isEmpty(), "English is the code itself");
        for (I18n.Lang l : new I18n.Lang[] {I18n.Lang.UK, I18n.Lang.RU}) {
            assertFalse(I18n.load(l).isEmpty(), l + " file");
        }
        assertEquals(I18n.load(I18n.Lang.RU).keySet(), I18n.load(I18n.Lang.UK).keySet(), "the same texts in both");
    }

    @Test
    void aLineBuiltFromPiecesIsTranslatedAndEnglishStaysForTheLog() {
        I18n.use(I18n.Lang.EN);
        assertEquals("Login queue until 12:05", I18n.phrase("Login queue until 12:05"), "English as it is");
        I18n.use(I18n.Lang.RU);
        String ru = I18n.phrase("Login queue until 12:05");
        assertFalse(ru.contains("Login queue"), ru);
        assertTrue(ru.contains("12:05"), "the numbers stay: " + ru);
    }

    @Test
    void placeholdersAreFilledInOrder() {
        assertEquals("a 1 b 2", I18n.f("a {} b {}", 1, 2));
    }

    @Test
    void aFormatsValuesAreTranslatedToo() {
        I18n.use(I18n.Lang.RU);
        assertEquals("Конфиг «Test»: ошибка: рабочая карта 5-9 неизвестна",
                I18n.phrase("Config «Test»: error: working map 5-9 unknown"));
    }

    @Test
    void unitsAfterNumbersAndMapWords() {
        I18n.use(I18n.Lang.UK);
        String uk = I18n.phrase("Waiting for the behemoth, 7 min 32 s");
        assertTrue(uk.contains("7 хв 32 с"), uk);
    }

    @Test
    void questTitlesAndItemNamesInTheWindowsLanguage() {
        I18n.use(I18n.Lang.EN);
        String en = QuestTitles.of(1);
        assertEquals("Parting Advice", en);
        assertEquals(en, QuestTitles.shown(1));
        I18n.use(I18n.Lang.RU);
        assertEquals("Совет на прощание", QuestTitles.shown(1));
        String line = I18n.phrase("Quest 1 «" + en + "» completed");
        assertTrue(line.contains("«Совет на прощание»"), "the journal's quest titles: " + line);
        assertEquals("20 ядер спасения", ItemNames.shown("bpk_salvage-core-x20"));
        I18n.use(I18n.Lang.UK);
        assertEquals("Рівень 10", QuestTitles.shownFor("Level 10"));
    }
}
