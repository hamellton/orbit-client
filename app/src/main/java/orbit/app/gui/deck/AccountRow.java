package orbit.app.gui.deck;

import java.awt.Color;

/**
 * One account as Deck shows it, read by the manager each second (docs/DECK.md): nothing here is computed anew
 * by the look — the manager's own texts and numbers.
 *
 * @param name     the vault's name
 * @param login    the account's login on the site (Board's «Login» column), shown beside a name that differs
 * @param server   the account's home server ({@code int1}, {@code ge3} …)
 * @param group    its group in the manager, {@code ""} none
 * @param config   the config it runs (or will), {@code null} none
 * @param doing    what it does now: the module's line, the goal, or why it stands
 * @param map      the map's name, {@code ""} not in game
 * @param hp       the hull's share 0…1, {@code -1} unknown (not in game)
 * @param uridiumPerHour this session's uridium per hour, {@code -1} no session
 * @param creditsPerHour this session's credits per hour, {@code -1} no session
 * @param deaths   this session's deaths, {@code -1} no session
 * @param session  the session's length {@code hh:mm:ss}, {@code ""} none
 * @param state    the state in words (as the Radar look's «State» column)
 * @param color    the state's colour (as the Radar look's)
 * @param running  not stopped (logged in, logging in or out)
 * @param problem  why it needs a look (stopped by itself, an alert), {@code null} nothing wrong
 * @param paused   the bot waits (the account view's «Pause»: the ship moves only on map clicks)
 * @param canPause the bot is in game and takes orders (a pause means something)
 * @param started  started since the program started (Board's «All» shows it, stopped or not, till it is removed)
 */
public record AccountRow(String name, String login, String server, String group, String config, String doing, String map, double hp,
                         double uridiumPerHour, double creditsPerHour, int deaths, String session, String state, Color color,
                         boolean running, String problem, boolean paused, boolean canPause, boolean started) {
}
