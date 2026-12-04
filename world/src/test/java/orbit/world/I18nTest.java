package orbit.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** The window's languages: English by default, Ukrainian, Russian; a text without a translation shows in Russian. */
class I18nTest {

    @AfterEach
    void back() {
        I18n.use(I18n.Lang.RU);
    }

    @Test
    void translatesByTheRussianTextAndFallsBackToIt() {
        I18n.use(I18n.Lang.EN);
        assertEquals("Add…", I18n.t("Добавить…"));
        assertEquals("Такого текста нет", I18n.t("Такого текста нет"), "no entry: Russian");
        I18n.use(I18n.Lang.UK);
        assertEquals("Додати…", I18n.t("Добавить…"));
        I18n.use(I18n.Lang.RU);
        assertEquals("Добавить…", I18n.t("Добавить…"));
    }

    @Test
    void englishIsTheDefaultAndEveryLanguageHasItsFile() {
        assertEquals(I18n.Lang.EN, I18n.DEFAULT);
        for (I18n.Lang l : new I18n.Lang[] {I18n.Lang.EN, I18n.Lang.UK}) {
            assertFalse(I18n.load(l).isEmpty(), l + " file");
            assertEquals(I18n.load(I18n.Lang.EN).keySet(), I18n.load(l).keySet(), l + ": the same texts as English");
        }
    }

    @Test
    void aLineBuiltFromPiecesIsTranslatedPieceByPieceAndRussianStaysForTheLog() {
        I18n.use(I18n.Lang.RU);
        assertEquals("Очередь входа до 12:05", I18n.phrase("Очередь входа до 12:05"), "Russian as it is");
        I18n.use(I18n.Lang.EN);
        String en = I18n.phrase("Очередь входа до 12:05");
        assertFalse(en.contains("Очередь входа"), en);
        assertTrue(en.contains("12:05"), "the numbers stay: " + en);
    }

    @Test
    void placeholdersAreFilledInOrder() {
        I18n.use(I18n.Lang.RU);
        assertEquals("a 1 b 2", I18n.f("a {} b {}", 1, 2));
    }

    @Test
    void aFormatsValuesAreFormatsToo() {
        I18n.use(I18n.Lang.EN);
        assertEquals("Config «Test»: error: working map 5-9 is unknown",
                I18n.phrase("Конфиг «Test»: ошибка: рабочая карта 5-9 неизвестна"));
        I18n.use(I18n.Lang.UK);
        assertEquals("Конфіг «Test» не знайдено", I18n.phrase("Конфиг «Test» не найден"));
    }

    @Test
    void questTitlesAndItemNamesInTheWindowsLanguage() {
        I18n.use(I18n.Lang.RU);
        String ru = QuestTitles.of(1);
        assertEquals(ru, QuestTitles.shown(1));
        I18n.use(I18n.Lang.EN);
        String en = QuestTitles.shown(1);
        assertTrue(en != null && !en.equals(ru), "English title: " + en);
        String line = I18n.phrase("Квест 1 «" + ru + "» выполнен");
        assertTrue(line.contains("«" + en + "»"), "the journal's quest titles: " + line);
        assertEquals("20 Salvage Cores", ItemNames.shown("bpk_salvage-core-x20"));
        I18n.use(I18n.Lang.UK);
        assertEquals("Рівень 10", QuestTitles.shownFor("Уровень 10"));
    }
}
