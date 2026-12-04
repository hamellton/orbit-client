package orbit.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

class SkylabTest {

    /** Invented numbers in the page's shape (the site's own markup, 2026-11-15). */
    static final String PAGE = """
            <div id="view_prometium" class="view_generally"> <div id="view_prometium_stock">
             <span class="ore_prometium">Prometium:</span><br />
             1,234,567 </div> <div id="view_prometium_maximal"> <div class="view_generally_maximal_bg" style="width: 6%;"></div>
             <div class="view_generally_maximal_number view_promerium_maximal_number">20,000,000</div> </div> </div>
            <div id="view_seprom" class="view_generally"> <div id="view_seprom_stock">
             <span class="ore_seprom">Seprom:</span><br /> 42 </div> <div id="view_seprom_maximal">
             <div class="view_generally_maximal_bg" style="width: 1%;"></div>
             <div class="view_generally_maximal_number view_seprom_maximal_number">9,000</div> </div> </div>
            <div id="module_baseModule_small" class="module module_small" onclick="Skylab.showModule('baseModule');"">
             <table><tr><td><div class="level skylab_font_level">17</div></td></tr></table></div>
            <div id="module_sepromRefinery_small" class="module module_small" onclick="Skylab.showModule('sepromRefinery');"">
             <table><tr><td><div class="level skylab_font_level_inactive">5</div></td></tr></table></div>
            <span id="prometiumCollector_skylabPendingRobots">2</span>
            """;

    @Test
    void modulesOresAndRobots() {
        Skylab.Info i = Skylab.parse(PAGE, 1);
        assertEquals(new Skylab.Module("baseModule", 17, true), i.module("baseModule"));
        assertEquals(new Skylab.Module("sepromRefinery", 5, false), i.module("sepromRefinery"));
        assertEquals(new Skylab.Ore("prometium", 1_234_567, 20_000_000), i.ore("prometium"));
        assertEquals(new Skylab.Ore("seprom", 42, 9_000), i.ore("seprom"));
        assertEquals(2, i.robots().get("prometiumCollector"));
        assertFalse(i.transporting());
        assertTrue(Skylab.parse(PAGE + "<div id=\"progress_timer_transportModule\"></div>", 1).transporting());
    }

    @Test
    void aSavedPageOfTheOwnAccountParses() throws Exception {
        // local only (local/ is not in git): the page saved by SkylabDump
        Path saved = Path.of("../local/skylab-3.html");
        Assumptions.assumeTrue(Files.exists(saved));
        Skylab.Info i = Skylab.parse(Files.readString(saved), 1);
        assertEquals(12, i.modules().size(), i.modules().toString());
        assertEquals(8, i.ores().size(), i.ores().toString());
        assertTrue(i.ores().stream().allMatch(o -> o.amount() >= 0 && o.capacity() > 0), i.ores().toString());
    }

    @Test
    void theReportOfATransportTellsTimesAnswerStockAndUridium() {
        Skylab.Info before = new Skylab.Info(java.util.List.of(), java.util.List.of(new Skylab.Ore("promerium", 62_122, 99_870)),
                false, java.util.Map.of(), 0);
        Skylab.Info after = new Skylab.Info(java.util.List.of(), java.util.List.of(new Skylab.Ore("promerium", 54_131, 99_870)),
                false, java.util.Map.of(), 0);
        HttpSession.Response sent = new HttpSession.Response(200,
                java.net.URI.create("https://ex.example/indexInternal.es?action=internalSkylab"), java.util.Map.of(), "");
        String r = Skylab.report(java.util.Map.of("promerium", 7_991L), true, 420, 3, 610, 17_000, sent, before, after,
                1_000_000, 998_750);
        assertEquals("{promerium=7991} urgent; page read 420 ms, before sending 3 ms, sending 610 ms; since last order 17 s;"
                + " answer HTTP 200 /indexInternal.es?action=internalSkylab; transport on the way no → no;"
                + " storage promerium 62122 → 54131; uridium 1000000 → 998750", r);
        assertTrue(Skylab.report(java.util.Map.of(), false, 1, 1, 1, -1, sent, before, after, -1, -1)
                .contains("since last order — (first since start)"));
    }

    @Test
    void theUridiumAndTheCutTokens() {
        assertEquals(1_525_699, Skylab.uridium("User.Parameters = {\"balance\":{\"uridium\":1525699,\"credits\":1};"));
        assertEquals(-1, Skylab.uridium("<html></html>"));
        String c = Skylab.clean("<input type=\"hidden\" name=\"reloadToken\" value=\"abcdef0123456789\">");
        assertFalse(c.contains("abcdef0123456789"), c);
    }
}
