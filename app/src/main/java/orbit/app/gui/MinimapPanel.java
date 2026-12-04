package orbit.app.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.util.List;
import javax.swing.JPanel;
import orbit.app.WorldFeed;
import orbit.protocol.gen.MapAddPOICommand;
import orbit.protocol.gen.POITypeModule;
import orbit.world.WorldSnapshot;
import orbit.world.WorldSnapshot.Ship;
import orbit.world.WorldSnapshot.ShipKind;
import orbit.world.maps.MapCatalog;

/**
 * Minimap drawn from the world model: map bounds, zones, stations, portals, boxes and ores,
 * ships and the hero with its destination and target.
 */
final class MinimapPanel extends JPanel {

    static final Color BACKGROUND = new Color(0x10141a);
    static final Color BORDER = new Color(0x4a5568);
    static final Color HERO = new Color(0x4fd1ff);
    static final Color NPC = new Color(0xff4d4d);
    static final Color NPC_TAKEN = new Color(0x8a8a8a);
    static final Color ENEMY = new Color(0xff9f1c);
    static final Color FRIEND = new Color(0x5aa9ff);
    static final Color ALLY = new Color(0x4cd964);
    static final Color PET = new Color(0xb0b0b0);
    static final Color BOX = new Color(0xffd84d);
    static final Color ORE = new Color(0x5ee6d0);
    static final Color PORTAL = new Color(0xf2f2f2);
    /** The pet's enemy locator point. */
    static final Color LOCATOR = new Color(0xc77dff);
    static final Color PORTAL_LABEL = new Color(0xa0aec0);
    static final Color ZONE_DANGER = new Color(255, 60, 60, 60);
    static final Color ZONE_BLOCKED = new Color(160, 160, 160, 70);
    static final Color ZONE_OTHER = new Color(120, 160, 255, 28);
    /** A «DMG» zone (the reference bot: mist, the cloak does not hold; 5-3's palladium field): open to fly. */
    static final Color ZONE_MIST = new Color(170, 120, 255, 40);
    /** Faction colours of stations: MMO, EIC, VRU. */
    static final Color[] FACTION = {new Color(0x9e9e9e), new Color(0xe53935), new Color(0x1e88e5), new Color(0x43a047)};

    private final WorldFeed feed;
    private final MapCatalog catalog = MapCatalog.bundled();
    private final Hud hud;
    /** The cards over the map: see-through and short (the side panel keeps the full ones). */
    private final Hud mapHud;
    /** Where the blocks on the map were drawn last, for the right-click menu. */
    private volatile java.util.Map<java.awt.Rectangle, ViewSettings.Block> cardsAt = java.util.Map.of();
    /**
     * A map of the «All» grid: drawn as the account's own tab (user's choice 2026-11-21), but a click opens the
     * account instead of giving orders, and the map-only mode is the account tab's.
     */
    private final boolean overview;
    private final java.util.function.Supplier<String> config;

    MinimapPanel(WorldFeed feed) {
        this(feed, false, () -> null);
    }

    MinimapPanel(WorldFeed feed, boolean overview, java.util.function.Supplier<String> config) {
        this.feed = feed;
        this.overview = overview;
        this.config = config;
        setBackground(BACKGROUND);
        setToolTipText(""); // enables getToolTipText(MouseEvent)
        Font f = javax.swing.UIManager.getFont("Label.font");
        hud = new Hud(f != null ? f : getFont());
        mapHud = new Hud(f != null ? f : getFont(), false, true);
        setPreferredSize(overview ? new Dimension(420, 262) : new Dimension(840, 524));
        setMinimumSize(new Dimension(240, 150));
        if (!overview) {
            BlockMenu.attach(this, p -> SidePanel.blockAt(cardsAt, p), this::orders);
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mousePressed(java.awt.event.MouseEvent e) {
                    if (javax.swing.SwingUtilities.isLeftMouseButton(e) && !e.isPopupTrigger()
                            && SidePanel.blockAt(cardsAt, e.getPoint()) == null) {
                        double[] at = toMap(e.getX(), e.getY());
                        orbit.bot.run.BotRunner r = feed.runner();
                        if (at != null && r != null && r.takesOrders()) {
                            r.order(orbit.bot.run.BotRunner.Order.move(at[0], at[1]));
                            clickX = at[0];
                            clickY = at[1];
                            clickAt = System.nanoTime();
                            repaint();
                        }
                    }
                }
            });
        }
    }

    /** Where the last click was, drawn for a moment. */
    private volatile double clickX;
    private volatile double clickY;
    private volatile long clickAt;
    private static final long CLICK_MARK_NS = 1_500_000_000L;

    /** A panel point on the map in game units, or {@code null} off the map or before the ship is known. */
    double[] toMap(int x, int y) {
        WorldSnapshot.Hero hero = feed.snapshot().hero();
        if (hero.id() == 0) {
            return null;
        }
        MapCatalog.MapInfo map = catalog.info(hero.mapId());
        Projection p = projection(map);
        double mx = (x - p.ox()) / p.sx();
        double my = (y - p.oy()) / p.sy();
        if (mx < 0 || my < 0 || mx > map.width() || my > map.height()) {
            return null;
        }
        return new double[] {mx, my};
    }

    /** Portals of the hero's map near a click this far (game units) or 25 px, whichever is more; like the reference bot. */
    private static final double PORTAL_MENU_REACH = 1_000;

    /** The bot's orders for a right click at {@code pt}: jump through a portal there, fly here, pause. */
    private java.util.List<javax.swing.JComponent> orders(java.awt.Point pt) {
        orbit.bot.run.BotRunner r = feed.runner();
        if (r == null || !r.takesOrders()) {
            return java.util.List.of();
        }
        java.util.List<javax.swing.JComponent> out = new java.util.ArrayList<>();
        WorldSnapshot.Hero hero = feed.snapshot().hero();
        double[] at = toMap(pt.x, pt.y);
        if (at != null) {
            double reach = Math.max(PORTAL_MENU_REACH, 25 / projection(catalog.info(hero.mapId())).scale());
            catalog.portals(hero.mapId()).stream()
                    .filter(p -> p.toId() > 0 && (p.faction() == 0 || p.faction() == hero.factionId()))
                    .filter(p -> Math.hypot(p.x() - at[0], p.y() - at[1]) <= reach)
                    .sorted(java.util.Comparator.comparingDouble(p -> Math.hypot(p.x() - at[0], p.y() - at[1])))
                    .forEach(p -> {
                        javax.swing.JMenuItem jump = new javax.swing.JMenuItem(orbit.app.I18n.t("Jump to ") + p.toName());
                        jump.addActionListener(e -> r.order(orbit.bot.run.BotRunner.Order.jump(p.toId())));
                        out.add(jump);
                    });
            javax.swing.JMenuItem fly = new javax.swing.JMenuItem(orbit.app.I18n.t("Fly here"));
            fly.addActionListener(e -> r.order(orbit.bot.run.BotRunner.Order.move(at[0], at[1])));
            out.add(fly);
        }
        javax.swing.JCheckBoxMenuItem pause = new javax.swing.JCheckBoxMenuItem(orbit.app.I18n.t("Pause bot"), r.paused());
        pause.setToolTipText(orbit.app.I18n.t("The module waits, the ship flies only on clicks"));
        pause.addActionListener(e -> r.setPaused(pause.isSelected()));
        out.add(pause);
        return out;
    }

    /** Where the map sits in the panel, keeping its proportions (21000:13100 for most maps). */
    private Projection projection(MapCatalog.MapInfo map) {
        boolean mapOnly = !overview && ViewSettings.shared().mapOnlyNow();
        int pad = overview || mapOnly ? 0 : 8; // only the map: edge to edge
        double sx = (getWidth() - 2.0 * pad) / map.width();
        double sy = (getHeight() - 2.0 * pad) / map.height();
        if (mapOnly && fullScreen()) {
            // only the map on the whole screen: the screen is wider than the map (16:9 against 1.6:1), the map is
            // stretched to it, nothing cut and no bands (stretched over the width)
            return new Projection(0, 0, sx, sy);
        }
        // only the map: it always covers the window (a sliver cut off while the window is being resized, until
        // the window takes the map's shape), so no empty band shows
        double scale = mapOnly ? Math.max(sx, sy) : Math.min(sx, sy);
        double ox = (getWidth() - map.width() * scale) / 2;
        double oy = (getHeight() - map.height() * scale) / 2;
        return new Projection(ox, oy, scale, scale);
    }

    /** The panel's window maximized or over the whole screen (macOS full screen keeps the state NORMAL). */
    private boolean fullScreen() {
        java.awt.Window win = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (win == null || !win.isShowing()) {
            return false;
        }
        if (win instanceof java.awt.Frame f && (f.getExtendedState() & java.awt.Frame.MAXIMIZED_BOTH) == java.awt.Frame.MAXIMIZED_BOTH) {
            return true;
        }
        java.awt.Rectangle screen = win.getGraphicsConfiguration().getBounds();
        return win.getWidth() >= screen.width - 2 && win.getHeight() >= screen.height - 2;
    }

    /** Draws the minimap of the feed's current state into an image (no window needed). */
    static java.awt.image.BufferedImage render(WorldFeed feed, int width, int height) {
        MinimapPanel panel = new MinimapPanel(feed);
        panel.setSize(width, height);
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(width, height,
                java.awt.image.BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        try {
            panel.paint(g);
        } finally {
            g.dispose();
        }
        return img;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            paintWorld(g, feed.snapshot());
        } finally {
            g.dispose();
        }
    }

    private void paintWorld(Graphics2D g, WorldSnapshot w) {
        labels.clear();
        WorldSnapshot.Hero hero = w.hero();
        MapCatalog.MapInfo map = catalog.info(hero.mapId());
        Projection p = projection(map);
        double ox = p.ox();
        double oy = p.oy();
        double scale = p.scale();
        double mw = map.width() * p.sx();
        double mh = map.height() * p.sy();
        // marks grow a little with the map: readable on a big screen, not blobs in the overview
        double u = Math.max(0.8, Math.min(1.5, mw / 900));

        ViewSettings.MapBackground ground = ViewSettings.shared().mapBackground();
        java.awt.image.BufferedImage bg = hero.id() == 0 || ground != ViewSettings.MapBackground.PICTURE
                ? null : MinimapBackgrounds.get(hero.mapId());
        double dpi = Math.max(1, g.getTransform().getScaleX());
        // the reference bot's map name: «3-BL→2-BL» while a jump is under way
        String title = w.jumpingTo() != 0 && w.jumpingTo() != map.id() && hero.id() != 0
                ? map.name() + "→" + catalog.info(w.jumpingTo()).name() : map.name();
        BackKey key = new BackKey(getWidth(), getHeight(), dpi, ox, oy, mw, mh, map.id(), title, ground, bg,
                hero.id() != 0);
        if (!key.equals(backKey) || back == null) {
            back = background(key, p, map);
            backKey = key;
        }
        // the map's ground drawn once into a picture (anti-aliased shapes and the big name cost most of a frame,
        // 10 frames a second); redrawn when the size, the map or the background choice change
        g.drawImage(back, 0, 0, getWidth(), getHeight(), null);
        if (key.named()) {
            sessionClock(g, ox, oy, mw, mh, title);
        }
        java.awt.geom.RoundRectangle2D.Double frame = new java.awt.geom.RoundRectangle2D.Double(ox, oy, mw, mh, 10, 10);
        Shape oldClip = g.getClip();
        // marks and their names stay inside the map, also at its edges (a rectangle: a rounded clip is slow)
        g.clipRect((int) Math.floor(ox), (int) Math.floor(oy), (int) Math.ceil(mw), (int) Math.ceil(mh));

        for (WorldSnapshot.Zone z : w.zones().values()) {
            if (!z.active()) {
                continue;
            }
            Shape s = zoneShape(z, p);
            if (s == null) {
                continue;
            }
            g.setColor(z.type() == POITypeModule.POITYPE_RADIATION ? ZONE_DANGER
                    : z.type() == POITypeModule.POITYPE_DAMAGE ? ZONE_MIST
                    : z.type() == POITypeModule.POITYPE_NO_ACCESS || z.type() == POITypeModule.POITYPE_FACTION_NO_ACCESS
                    ? ZONE_BLOCKED : ZONE_OTHER);
            if (z.inverted()) {
                Path2D.Double outside = new Path2D.Double(Path2D.WIND_EVEN_ODD);
                outside.append(new Rectangle2D.Double(ox, oy, mw, mh), false);
                outside.append(s, false);
                g.fill(outside);
            } else {
                g.fill(s);
            }
        }

        for (WorldSnapshot.Asset a : w.assets().values()) {
            if (a.invisible()) {
                continue;
            }
            g.setColor(FACTION[a.factionId() >= 0 && a.factionId() < FACTION.length ? a.factionId() : 0]);
            g.fill(new Rectangle2D.Double(p.x(a.x()) - 3 * u, p.y(a.y()) - 3 * u, 6 * u, 6 * u));
        }
        g.setFont(hud.font(Font.PLAIN, (float) (10 * Math.min(1.2, u))));
        for (WorldSnapshot.Portal portal : w.portals().values()) {
            // the game shows only the own faction's on its minimap; the others are drawn dimmer (logging out by
            // them is as good, they are just not for the jumps)
            double px = p.x(portal.x());
            double py = p.y(portal.y());
            g.setColor(portal.visibleOnMinimap() ? PORTAL : PORTAL.darker().darker());
            g.setStroke(new BasicStroke((float) (1.4 * u)));
            g.draw(new Ellipse2D.Double(px - 6 * u, py - 6 * u, 12 * u, 12 * u));
            g.setStroke(new BasicStroke(1f));
            // where it leads (known for regular portals); gates and event portals stay unlabelled
            MapCatalog.Portal known = catalog.portalNear(hero.mapId(), portal.x(), portal.y(), 50);
            String label = gateLabel(hero.mapId(), portal);
            if (label == null && known != null) {
                label = known.toName();
            }
            if (label != null) {
                int tw = g.getFontMetrics().stringWidth(label);
                placeLabel(g, label, px - tw / 2.0, py - 9 * u, PORTAL_LABEL, false);
            }
        }
        for (WorldSnapshot.Collectable c : w.collectables().values()) {
            g.setColor(c.kind() == WorldSnapshot.CollectableKind.BOX ? BOX : ORE);
            g.fill(new Rectangle2D.Double(p.x(c.x()) - 1.5 * u, p.y(c.y()) - 1.5 * u, 3 * u, 3 * u));
        }
        // mines: a red cross and the circle the bot keeps off
        for (WorldSnapshot.Mine m : w.mines().values()) {
            double mx = p.x(m.x());
            double my = p.y(m.y());
            double mr = Math.abs(p.x(m.x() + orbit.bot.nav.PathFinder.MINE_RADIUS) - mx);
            double mry = Math.abs(p.y(m.y() + orbit.bot.nav.PathFinder.MINE_RADIUS) - my);
            g.setColor(new Color(230, 70, 60, 70));
            g.draw(new Ellipse2D.Double(mx - mr, my - mry, 2 * mr, 2 * mry));
            g.setColor(new Color(230, 70, 60));
            g.draw(new java.awt.geom.Line2D.Double(mx - 2.5, my - 2.5, mx + 2.5, my + 2.5));
            g.draw(new java.awt.geom.Line2D.Double(mx - 2.5, my + 2.5, mx + 2.5, my - 2.5));
        }
        Font labelFont = hud.font(Font.PLAIN, (float) (10 * Math.min(1.2, u)));
        // players who attacked the ship this session: the circle the bot keeps clear, and the name
        orbit.bot.run.BotRunner runner = feed.runner();
        if (runner != null) {
            g.setFont(labelFont);
            for (orbit.bot.run.Offenders.Circle c : runner.avoidedPlayers()) {
                double cx = p.x(c.x());
                double cy = p.y(c.y());
                double cr = Math.abs(p.x(c.x() + c.radius()) - cx);
                double cry = Math.abs(p.y(c.y() + c.radius()) - cy);
                g.setColor(OFFENDER_FILL);
                g.fill(new Ellipse2D.Double(cx - cr, cy - cry, 2 * cr, 2 * cry));
                g.setColor(OFFENDER);
                g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[] {5f, 4f}, 0f));
                g.draw(new Ellipse2D.Double(cx - cr, cy - cry, 2 * cr, 2 * cry));
                g.setStroke(new BasicStroke(1f));
                String label = orbit.app.I18n.t("offender: ") + c.name();
                int lw = g.getFontMetrics().stringWidth(label);
                g.drawString(label, (float) (cx - lw / 2.0), (float) (cy - cr - 4));
            }
        }
        // names only where they help and never on top of each other (no clutter of labels): the
        // target, the fight, the nearest players; the rest under the mouse
        java.util.Set<Integer> named = nearestPlayers(w, hero, NAMED_PLAYERS);
        for (Ship s : w.ships().values()) {
            Color c = shipColor(s, hero, w.group());
            g.setColor(c);
            double sx = p.x(s.x());
            double sy = p.y(s.y());
            switch (s.kind()) {
                case PET -> g.fill(new Ellipse2D.Double(sx - 2 * u, sy - 2 * u, 4 * u, 4 * u));
                case NPC -> g.fill(new Ellipse2D.Double(sx - 3 * u, sy - 3 * u, 6 * u, 6 * u));
                case PLAYER -> {
                    double d = 4.5 * u;
                    Path2D.Double diamond = new Path2D.Double();
                    diamond.moveTo(sx, sy - d);
                    diamond.lineTo(sx + d, sy);
                    diamond.lineTo(sx, sy + d);
                    diamond.lineTo(sx - d, sy);
                    diamond.closePath();
                    g.fill(diamond);
                }
            }
            // players always, NPCs only when they matter (target or attacker): maps hold dozens of NPCs
            boolean fighting = s.id() == hero.selectedId() || s.id() == hero.attackTargetId()
                    || (hero.attackers().size() <= MAX_ATTACKER_LABELS && hero.attackers().contains(s.id()));
            boolean target = s.id() == hero.attackTargetId() || s.id() == hero.selectedId();
            if (fighting || s.kind() == ShipKind.PLAYER && named.contains(s.id())) {
                g.setFont(labelFont);
                placeLabel(g, label(s), sx + 6 * u, sy - 4 * u, c, target);
            }
        }

        // group members on this map (their own ships, or the position the group update reports)
        for (WorldSnapshot.Member m : w.group().members()) {
            if (m.id() == hero.id() || m.mapId() != hero.mapId() || m.loggedOut()) {
                continue;
            }
            Ship s = w.ships().get(m.id());
            double mx = p.x(s != null ? s.x() : m.x());
            double my = p.y(s != null ? s.y() : m.y());
            Path2D.Double diamond = new Path2D.Double();
            diamond.moveTo(mx, my - 5);
            diamond.lineTo(mx + 5, my);
            diamond.lineTo(mx, my + 5);
            diamond.lineTo(mx - 5, my);
            diamond.closePath();
            g.setColor(ALLY);
            g.draw(diamond);
        }

        long sinceClick = System.nanoTime() - clickAt;
        if (clickAt != 0 && sinceClick < CLICK_MARK_NS) {
            float a = 1f - (float) sinceClick / CLICK_MARK_NS;
            double cx = p.x(clickX);
            double cy = p.y(clickY);
            double r = 5 + 10 * (1 - a);
            g.setColor(new Color(HERO.getRed(), HERO.getGreen(), HERO.getBlue(), (int) (200 * a)));
            g.setStroke(new BasicStroke(1.5f));
            g.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
            g.setStroke(new BasicStroke(1f));
        }
        if (hero.id() != 0) {
            double hx = p.x(hero.x());
            double hy = p.y(hero.y());
            g.setColor(ENEMY);
            for (int id : hero.attackers()) {
                Ship a = w.ships().get(id);
                if (a != null) {
                    g.draw(new Line2D.Double(p.x(a.x()), p.y(a.y()), hx, hy));
                }
            }
            Ship attacked = w.ships().get(hero.attackTargetId());
            if (attacked != null) {
                g.setColor(NPC);
                g.setStroke(new BasicStroke(2f));
                g.draw(new Line2D.Double(hx, hy, p.x(attacked.x()), p.y(attacked.y())));
                g.setStroke(new BasicStroke(1f));
            }
            if (hero.moving()) {
                g.setColor(new Color(HERO.getRed(), HERO.getGreen(), HERO.getBlue(), 120));
                g.draw(new Line2D.Double(hx, hy, p.x(hero.targetX()), p.y(hero.targetY())));
            }
            Ship target = w.ships().get(hero.selectedId());
            if (target != null) {
                g.setColor(NPC);
                g.setStroke(new BasicStroke((float) (1.5 * u)));
                g.draw(new Ellipse2D.Double(p.x(target.x()) - 7 * u, p.y(target.y()) - 7 * u, 14 * u, 14 * u));
                g.setStroke(new BasicStroke(1f));
            }
            locatorRing(g, w, p, u, target, labelFont);
            trail(g, w, p, u);
            // the hero: a glow, then the dot
            g.setColor(new Color(HERO.getRed(), HERO.getGreen(), HERO.getBlue(), 60));
            g.fill(new Ellipse2D.Double(hx - 9 * u, hy - 9 * u, 18 * u, 18 * u));
            g.setColor(hero.alive() ? HERO : Color.GRAY);
            g.fill(new Ellipse2D.Double(hx - 4.5 * u, hy - 4.5 * u, 9 * u, 9 * u));
        }
        g.setClip(oldClip);
        // the overlays keep to the part of the map in view (the map may run past the edges in map-only mode)
        double vx = Math.max(ox, 0);
        double vy = Math.max(oy, 0);
        double vw = Math.min(ox + mw, getWidth()) - vx;
        double vh = Math.min(oy + mh, getHeight()) - vy;
        // the overlays as the reference bot draws them, one to one (the bottom strip,
        // the game's fading lines and the map itself stay ours): stats left, boosters right, both in the middle of the
        // height; the target's bars bottom right, the pet's bottom left, above our strip
        // the map's bottom strip as the reference bot's too: the ship's name and
        // bars on the left half, the target's on the right, the pet over the ship's, the configuration in the corner
        int bottom = (int) Math.round(vy + vh);
        int stripTop = bottom - 96; // over the ship's bars and the pet's
        boolean roomForBlocks = vh >= 260;
        // the stats on smaller maps too (the «All» tab's cells, the user's request 2026-12-02): squeezed to fit there
        statsRight = 0;
        if (hero.id() != 0 && vh >= STATS_MIN_HEIGHT) {
            dbStats(g, vx, vy, vh, stripTop, w);
        }
        if (hero.id() != 0 && roomForBlocks) {
            dbBoosters(g, vx + vw, vy, vh, stripTop, w);
        }
        if (hero.id() != 0) {
            int nameTop = dbHero(g, vx + 10, vw / 2 - 20, bottom - 10, w);
            dbTarget(g, vx + vw / 2 + 10, vw / 2 - 20, bottom - 10, w);
            // the pet over the ship's name, clear of it (on top of each other in the reference bot's places)
            dbPet(g, vx + 10, (vw / 2 - 20) * 0.25, vx + vw / 2 - 10, nameTop - 4, w);
        } else {
            g.setFont(hud.font(Font.PLAIN, 12f));
            g.setColor(Hud.DIM);
            String state = Hud.clip(g, feed.title() + "  ·  " + orbit.world.I18n.phrase(feed.action()), (int) vw - 20);
            g.drawString(state, (float) (vx + 10), bottom - 12);
        }
        int statusBottom = mapStatus(g, vx, vy, vw);
        if (!overview) {
            menuHint(g, vx, statusBottom, vw); // the overview has no menu
        }
        // the overview's cards: the game's lines under the status line, not over it (it spans the card's width there)
        gameFeed(g, vx, overview ? statusBottom + 2 : (int) Math.round(vy) + 8, vw, FEED_LINES);
        cardsAt = java.util.Map.of();
        if (w.boxCheck() != null) {
            boxCheck(g, w, p, vx, vy, vw);
        }
    }

    /** The map without the game's picture: the reference bot's slate (preferred to a plain ground). */
    static final Color SLATE = new Color(0x26303b);
    /** Players named on the map: the nearest this many (the rest under the mouse). */
    static final int NAMED_PLAYERS = 3;
    /** The game's lines over the map: the last few, each fully seen this long, then fading out. */
    static final int FEED_LINES = 4;
    static final long FEED_SHOW_NS = 4_000_000_000L;
    static final long FEED_FADE_NS = 1_500_000_000L;

    /** The names drawn this frame: a new one finds a free place or is left out. */
    private final java.util.List<Rectangle2D> labels = new java.util.ArrayList<>();

    /** A name beside a mark where no other name is: as asked, a little lower, a little higher, or not at all. */
    private void placeLabel(Graphics2D g, String text, double x, double y, Color color, boolean always) {
        java.awt.FontMetrics fm = g.getFontMetrics();
        double w = fm.stringWidth(text);
        double h = fm.getAscent();
        for (double dy : new double[] {0, h + 2, -(h + 2), 2 * (h + 2)}) {
            Rectangle2D r = new Rectangle2D.Double(x - 1, y + dy - h, w + 2, h + 3);
            if (labels.stream().noneMatch(r::intersects)) {
                labels.add(r);
                drawLabel(g, text, x, y + dy, color);
                return;
            }
        }
        if (always) {
            drawLabel(g, text, x, y, color); // the target is named whatever is near
        }
    }

    private static java.util.Set<Integer> nearestPlayers(WorldSnapshot w, WorldSnapshot.Hero hero, int n) {
        java.util.Set<Integer> out = new java.util.HashSet<>();
        w.ships().values().stream().filter(s -> s.kind() == ShipKind.PLAYER)
                .sorted(java.util.Comparator.comparingDouble(s -> s.distanceTo(hero.x(), hero.y())))
                .limit(n).forEach(s -> out.add(s.id()));
        return out;
    }

    /** What the map's ground picture depends on: a change draws it anew. */
    private record BackKey(int width, int height, double scale, double ox, double oy, double mw, double mh, int mapId,
            String mapName, ViewSettings.MapBackground ground, java.awt.image.BufferedImage picture, boolean named) {

        @Override
        public boolean equals(Object o) {
            return o instanceof BackKey k && width == k.width && height == k.height && scale == k.scale && ox == k.ox
                    && oy == k.oy && mw == k.mw && mh == k.mh && mapId == k.mapId
                    && java.util.Objects.equals(mapName, k.mapName) && ground == k.ground && picture == k.picture
                    && named == k.named;
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(width, height, mapId, ground);
        }
    }

    private BackKey backKey;
    private java.awt.image.BufferedImage back;

    /** The map's ground: its colour, the game's picture dimmed, the grid, the border, the map's name. */
    private java.awt.image.BufferedImage background(BackKey k, Projection p, MapCatalog.MapInfo map) {
        int pw = Math.max(1, (int) Math.ceil(k.width() * k.scale()));
        int ph = Math.max(1, (int) Math.ceil(k.height() * k.scale()));
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(pw, ph,
                java.awt.image.BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g = img.createGraphics();
        try {
            g.scale(k.scale(), k.scale());
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            double ox = k.ox();
            double oy = k.oy();
            double mw = k.mw();
            double mh = k.mh();
            java.awt.geom.RoundRectangle2D.Double frame = new java.awt.geom.RoundRectangle2D.Double(ox, oy, mw, mh, 10, 10);
            g.clip(frame);
            g.setColor(k.ground() == ViewSettings.MapBackground.SLATE ? SLATE : new Color(0x0b0e14));
            g.fill(frame);
            if (k.picture() != null) {
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.drawImage(k.picture(), (int) Math.round(ox), (int) Math.round(oy), (int) Math.round(mw),
                        (int) Math.round(mh), null);
                g.setColor(new Color(6, 8, 12, 110)); // dim the picture so the marks stand out
                g.fill(frame);
            }
            grid(g, p, map, k.ground() != ViewSettings.MapBackground.SLATE);
            if (k.named()) {
                watermark(g, ox, oy, mw, mh, k.mapName());
            }
            g.setClip(null);
            g.setColor(BORDER);
            g.setStroke(new BasicStroke(1f));
            g.draw(frame);
        } finally {
            g.dispose();
        }
        return img;
    }

    /** The map name's size: big and faint, a long name («Eternal Blacklight») no wider than about half the map. */
    private float watermarkSize(Graphics2D g, double mw, double mh, String name) {
        float size = (float) Math.max(28, Math.min(110, mh * 0.2));
        // smaller: the first size was too big
        double fit = mw * 0.55;
        int nw = g.getFontMetrics(hud.font(Font.BOLD, size)).stringWidth(name);
        return nw > fit ? (float) Math.max(20, size * fit / nw) : size;
    }

    /** The map's name big and faint in the middle (as the reference bot and the reference bot); the session's time is drawn live. */
    private void watermark(Graphics2D g, double ox, double oy, double mw, double mh, String name) {
        g.setFont(hud.font(Font.BOLD, watermarkSize(g, mw, mh, name)));
        java.awt.FontMetrics fm = g.getFontMetrics();
        g.setColor(new Color(255, 255, 255, 34));
        double cy = oy + mh / 2;
        g.drawString(name, (float) (ox + (mw - fm.stringWidth(name)) / 2), (float) (cy + fm.getAscent() * 0.35));
    }

    /** The session's time under the map's name. */
    private void sessionClock(Graphics2D g, double ox, double oy, double mw, double mh, String name) {
        float size = watermarkSize(g, mw, mh, name);
        java.awt.FontMetrics fm = g.getFontMetrics(hud.font(Font.BOLD, size));
        double cy = oy + mh / 2;
        long ns = feed.sessionNanos();
        if (ns > 0) {
            String t = orbit.app.I18n.t("session ") + Hud.clock(java.time.Duration.ofNanos(ns));
            g.setFont(hud.font(Font.PLAIN, Math.max(11f, size * 0.2f)));
            java.awt.FontMetrics tm = g.getFontMetrics();
            g.setColor(new Color(255, 255, 255, 70));
            g.drawString(t, (float) (ox + (mw - tm.stringWidth(t)) / 2), (float) (cy + fm.getAscent() * 0.35 + tm.getHeight() + 4));
        }
    }

    private static final java.util.regex.Pattern COUNT = java.util.regex.Pattern.compile("-=-\\s*(\\d+)\\s*-=-");

    /**
     * The account's state and the bot's action, top left where the reference bot writes the module's status (always shown on
     * the map too): a dot, "in game", then e.g. "waiting for the behemoth...". @return the line's bottom
     */
    private int mapStatus(Graphics2D g, double vx, double vy, double vw) {
        AccountStatus st = AccountStatus.of(feed);
        String action = orbit.world.I18n.phrase(feed.action());
        g.setFont(hud.font(Font.PLAIN, 12f));
        java.awt.FontMetrics fm = g.getFontMetrics();
        int x = (int) Math.round(vx) + 8;
        int y = (int) Math.round(vy) + 8;
        int h = fm.getHeight() + 6;
        int dot = 8;
        // the overview's cards: the account and its server first (the game's nick alone did not say which account it is,
        // user's request 2026-12-02), the state by the dot's colour; the line gets most of the card's width
        String who = overview ? accountLabel() : "";
        String text = Hud.clip(g, (who.isEmpty() ? st.label : who) + (action == null || action.isBlank() ? "" : "  ·  " + action)
                + fightAmmo(), (int) (vw * (overview ? 0.85 : 0.45)));
        int width = dot + 8 + fm.stringWidth(text) + 10;
        g.setColor(DB_BACK);
        g.fillRect(x, y, width, h);
        g.setColor(st.color);
        g.fillOval(x + 6, y + (h - dot) / 2, dot, dot);
        g.setColor(Hud.TEXT);
        g.drawString(text, x + 6 + dot + 6, y + (h + fm.getAscent() - fm.getDescent()) / 2);
        return y + h;
    }

    /** «st1 · int1»: the account's name in the bot and its server; empty when the feed has no account. */
    private String accountLabel() {
        String a = feed.account();
        if (a == null || a.isBlank()) {
            return "";
        }
        String server = feed.server();
        return server == null || server.isBlank() ? a : a + " · " + server;
    }

    /**
     * While the ship shoots: the ammunition in use, as the reference bot's line "Killing … | ammo: A-BL";
     * nothing out of a fight.
     */
    private String fightAmmo() {
        WorldSnapshot w = feed.snapshot();
        if (w.hero().attackTargetId() == 0) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        WorldSnapshot.Item laser = w.selected("lasers");
        if (laser != null) {
            out.append(orbit.app.I18n.t("  ·  lasers: ")).append(orbit.config.ItemCatalog.label(laser.id()));
        }
        WorldSnapshot.Item rocket = w.selected("rockets");
        if (rocket != null) {
            out.append(orbit.app.I18n.t("  ·  rockets: ")).append(orbit.config.ItemCatalog.label(rocket.id()));
        }
        return out.toString();
    }

    /** The header with its buttons is hidden: where the menu is, under the state line. */
    private void menuHint(Graphics2D g, double vx, double vy, double vw) {
        if (ViewSettings.shared().shown(ViewSettings.Section.HEADER)) {
            return;
        }
        String hint = getWidth() >= 700 ? orbit.app.I18n.t("☰ right click — menu") : "☰"; // a small map has no room for words
        g.setFont(hud.font(Font.PLAIN, 11f));
        java.awt.FontMetrics hm = g.getFontMetrics();
        int hw = hm.stringWidth(hint) + 16;
        g.setColor(DB_BACK);
        g.fillRect((int) Math.round(vx) + 8, (int) Math.round(vy) + 4, hw, 22);
        g.setColor(Hud.DIM);
        g.drawString(hint, (float) (vx + 16), (float) (vy + 19));
    }

    /** the reference bot's {@code texts_background}: a dark band the map shows through. */
    static final Color DB_BACK = new Color(10, 12, 18, 170);

    /**
     * the reference bot's stats area ({@code OverlayDrawer.drawStats}): per hour credits, uridium, experience and honour, the hold,
     * the deaths of the limit — small, on a dark band at the left edge, in the middle of the map's height.
     */
    private void dbStats(Graphics2D g, double vx, double vy, double vh, int bottom, WorldSnapshot w) {
        WorldSnapshot.Hero hero = w.hero();
        double hours = Math.max(feed.sessionHours(), 1.0 / 3600);
        WorldSnapshot.Rewards r = feed.sessionRewards();
        // titles dim on the left, values on the right edge, a thin line between the groups
        java.util.List<String[]> rows = new java.util.ArrayList<>();
        rows.add(new String[] {orbit.app.I18n.t("credits/h"), group(r.credits() / hours)});
        rows.add(new String[] {orbit.app.I18n.t("uridium/h"), group(r.uridium() / hours)});
        rows.add(new String[] {orbit.app.I18n.t("experience/h"), group(r.experience() / hours)});
        rows.add(new String[] {orbit.app.I18n.t("honor/h"), group(r.honor() / hours)});
        rows.add(null);
        if (hero.cargoMax() > 0) {
            rows.add(new String[] {orbit.app.I18n.t("cargo"), group(Math.max(0, hero.cargoMax() - w.cargoFree())) + " / " + group(hero.cargoMax())});
        }
        orbit.bot.run.Stats st = feed.sessionStats();
        orbit.bot.run.BotRunner run = feed.runner();
        int limit = run == null ? -1 : run.maxDeaths();
        rows.add(new String[] {orbit.app.I18n.t("deaths"), (st == null ? 0 : st.deaths.get()) + " / " + (limit > 0 ? String.valueOf(limit) : "∞")});
        rows.add(null);
        // the reference bot's stats have these too: the ship, configuration | formation, speed, cloak
        if (!hero.shipType().isBlank()) {
            rows.add(new String[] {orbit.app.I18n.t("ship"), Hud.shipName(hero.shipType().replaceFirst("_design_.*$", ""))});
        }
        String formation = Hud.formation(w.items()).replaceFirst(" \\(.*$", "");
        rows.add(new String[] {orbit.app.I18n.t("config"), hero.config() + (formation.equals("—") ? "" : " | " + formation)});
        if (hero.speed() > 0) {
            rows.add(new String[] {orbit.app.I18n.t("speed"), String.valueOf(hero.speed())});
        }
        rows.add(new String[] {orbit.app.I18n.t("invisibility"), hero.cloaked() ? orbit.app.I18n.t("yes") : orbit.app.I18n.t("no")});
        statsTable(g, rows, vx, vy, vh, bottom);
    }

    /**
     * The stats as a table on the reference bot's dark band: titles dim, values in the text colour flush right, a {@code null} row a
     * thin line between groups; centred on the map's height like {@link #backgrounded}.
     */
    private void statsTable(Graphics2D g, java.util.List<String[]> rows, double edge, double vy, double vh, int bottom) {
        // room between the status line at the top and the bottom strip; a small map gets smaller lines, then loses the
        // last groups of rows rather than the whole table
        int room = bottom - 4 - ((int) Math.round(vy) + STATS_TOP_GAP);
        boolean small = tableHeight(rows, 15, 7) > room;
        g.setFont(hud.font(Font.PLAIN, small ? 9.5f : 11f));
        java.awt.FontMetrics fm = g.getFontMetrics();
        int line = small ? 12 : 15;
        int gapRow = small ? 5 : 7;
        if (small) {
            rows = new java.util.ArrayList<>(rows);
            while (tableHeight(rows, line, gapRow) > room && rows.size() > 1) {
                int cut = rows.lastIndexOf(null);
                rows = new java.util.ArrayList<>(cut > 0 ? rows.subList(0, cut) : rows.subList(0, rows.size() - 1));
            }
        }
        int pad = 4;
        int titles = 0;
        int values = 0;
        int height = 4;
        for (String[] row : rows) {
            if (row == null) {
                height += gapRow;
                continue;
            }
            titles = Math.max(titles, fm.stringWidth(row[0]));
            values = Math.max(values, fm.stringWidth(row[1]));
            height += line;
        }
        int width = pad + titles + 14 + values + pad;
        int top = (int) Math.round(vy + vh / 2 - height / 2.0);
        top = Math.max((int) Math.round(vy) + (small ? STATS_TOP_GAP : 4), Math.min(top, bottom - height - 4)); // clear of the bottom strip
        int left = (int) Math.round(edge);
        statsRight = left + width;
        g.setColor(DB_BACK);
        g.fillRect(left, top, width, height);
        int y = top;
        for (String[] row : rows) {
            if (row == null) {
                g.setColor(STATS_RULE);
                g.drawLine(left + pad, y + gapRow / 2, left + width - pad, y + gapRow / 2);
                y += gapRow;
                continue;
            }
            y += line;
            g.setColor(Hud.DIM);
            g.drawString(row[0], left + pad, y - 1);
            g.setColor(Hud.TEXT);
            g.drawString(row[1], left + width - pad - fm.stringWidth(row[1]), y - 1);
        }
    }

    private static final Color STATS_RULE = new Color(255, 255, 255, 40);
    /** The stats table's right edge in this paint (0: none drawn): the overview's game lines keep right of it. */
    private int statsRight;
    /** Below this map height no stats at all. */
    static final double STATS_MIN_HEIGHT = 150;
    /** The status line at the top of the map: the stats table starts under it. */
    static final int STATS_TOP_GAP = 34;

    private static int tableHeight(java.util.List<String[]> rows, int line, int gapRow) {
        int h = 4;
        for (String[] row : rows) {
            h += row == null ? gapRow : line;
        }
        return h;
    }

    /** Booster kinds in the reference bot's short words, with a colour each (the reference bot colours them by kind). */
    record DbBoost(String small, String prefix, Color color) {
    }

    static final java.util.Map<String, DbBoost> DB_BOOSTS = java.util.Map.ofEntries(
            java.util.Map.entry("DAMAGE", new DbBoost("DMG", "dmg", new Color(0xef5350))),
            java.util.Map.entry("HITPOINTS", new DbBoost("HP", "hp", new Color(0x66bb6a))),
            java.util.Map.entry("SHIELD", new DbBoost("SHD", "shd", new Color(0x42a5f5))),
            java.util.Map.entry("EXPERIENCE_POINTS", new DbBoost("EP", "ep", new Color(0xab47bc))),
            java.util.Map.entry("HONOUR_POINTS", new DbBoost("HON", "hon", new Color(0xffca28))),
            java.util.Map.entry("REPAIR", new DbBoost("REP", "rep", new Color(0xffa726))),
            java.util.Map.entry("COLLECT_RESOURCES", new DbBoost("RES", "res", new Color(0x26c6da))),
            java.util.Map.entry("ABILITY_COOLDOWN_TIME", new DbBoost("CD", "cd", new Color(0x8d6e63))),
            java.util.Map.entry("SHIELD_REGENERATION", new DbBoost("SHR", "shr", new Color(0x5c6bc0))));

    /**
     * the reference bot's booster area ({@code OverlayDrawer.drawBoosters}): a row a kind, «%3s %2.0f%% %s» — the time left, the
     * bonus, the kind — in the kind's colour, on a dark band at the right edge, in the middle of the map's height.
     */
    private void dbBoosters(Graphics2D g, double right, double vy, double vh, int bottom, WorldSnapshot w) {
        WorldSnapshot.Boosters b = w.boosters();
        if (!b.known()) {
            return;
        }
        long now = w.nanos();
        java.util.List<String> rows = new java.util.ArrayList<>();
        java.util.List<Color> colors = new java.util.ArrayList<>();
        // a steady order, kind by kind (the totals are a hash map: the rows jumped from frame to frame)
        java.util.List<String> order = java.util.List.of("DAMAGE", "HITPOINTS", "SHIELD", "SHIELD_REGENERATION",
                "EXPERIENCE_POINTS", "HONOUR_POINTS", "REPAIR", "COLLECT_RESOURCES", "ABILITY_COOLDOWN_TIME");
        java.util.List<java.util.Map.Entry<String, Double>> kinds = new java.util.ArrayList<>(b.totals().entrySet());
        kinds.sort(java.util.Comparator.comparingInt((java.util.Map.Entry<String, Double> e) -> {
            int i = order.indexOf(e.getKey().replace("_NEWBIE", ""));
            return i < 0 ? order.size() : i;
        }).thenComparing(java.util.Map.Entry::getKey));
        kinds.forEach(e -> {
            String attr = e.getKey();
            Double total = e.getValue();
            if (total == null || total <= 0) {
                return;
            }
            DbBoost kind = DB_BOOSTS.get(attr.replace("_NEWBIE", ""));
            String small = kind != null ? kind.small() : attr.substring(0, Math.min(3, attr.length()));
            long left = -1;
            for (WorldSnapshot.Booster x : b.active().values()) {
                String id = x.lootId().replaceFirst("^booster_", "");
                if (kind != null && id.startsWith(kind.prefix() + "-")) {
                    left = Math.max(left, x.secondsLeftAt(now));
                }
            }
            rows.add(String.format(java.util.Locale.ROOT, "%3s %2.0f%% %s", shortTime(left), total, small));
            colors.add(kind != null ? kind.color() : Hud.TEXT);
        });
        backgrounded(g, rows, colors, right, vy, vh, bottom, true);
    }

    /** the reference bot's {@code Time.secondsToShort}: «2h», «47m», «30s»; «∞» for a booster with no time. */
    static String shortTime(long seconds) {
        if (seconds < 0) {
            return "∞";
        }
        return seconds >= 3600 ? seconds / 3600 + "h" : seconds >= 60 ? seconds / 60 + "m" : seconds + "s";
    }

    /** 12 345 678: the reference bot's «###,###,###» with spaces. */
    static String group(double v) {
        return String.format(java.util.Locale.ROOT, "%,.0f", v).replace(',', ' ');
    }

    /** the reference bot's {@code drawBackgrounded}: rows of 15 px on a band as wide as the widest, centred on the height. */
    private void backgrounded(Graphics2D g, java.util.List<String> rows, java.util.List<Color> colors, double edge,
                              double vy, double vh, int bottom, boolean right) {
        if (rows.isEmpty()) {
            return;
        }
        g.setFont(hud.font(Font.PLAIN, 11f));
        java.awt.FontMetrics fm = g.getFontMetrics();
        int line = 15;
        int width = rows.stream().mapToInt(fm::stringWidth).max().orElse(0) + 8;
        int height = rows.size() * line + 4;
        int top = (int) Math.round(vy + vh / 2 - height / 2.0);
        top = Math.max((int) Math.round(vy) + 4, Math.min(top, bottom - height - 4)); // clear of the bottom strip
        int left = right ? (int) Math.round(edge) - width : (int) Math.round(edge);
        g.setColor(DB_BACK);
        g.fillRect(left, top, width, height);
        for (int i = 0; i < rows.size(); i++) {
            g.setColor(colors.get(i));
            g.drawString(rows.get(i), left + 4, top + (i + 1) * line - 1);
        }
    }

    /**
     * the reference bot's target ({@code InfosDrawer.drawHealth}): its name in its side's colour, centred, then hull and shield as
     * bars of 12 px with the numbers on them — over the bottom strip, on the right half.
     */
    private void dbTarget(Graphics2D g, double x, double width, int bottom, WorldSnapshot w) {
        WorldSnapshot.Hero h = w.hero();
        int id = h.attackTargetId() != 0 ? h.attackTargetId() : h.selectedId();
        Ship t = w.ships().get(id);
        if (t == null) {
            return;
        }
        int bar = 12;
        int barsTop = bottom - 2 * bar; // the reference bot's place: the shield row under it, there or not
        g.setFont(hud.font(Font.PLAIN, 12f));
        g.setColor(shipColor(t, h, w.group()));
        String name = Hud.clip(g, label(t), (int) width);
        g.drawString(name, (float) (x + (width - g.getFontMetrics().stringWidth(name)) / 2), barsTop - 6);
        if (t.health().known()) {
            dbBars(g, x, barsTop, width, bar, t.health().hp(), t.health().hpMax(), t.health().shield(),
                    t.health().shieldMax(), true);
        }
    }

    /**
     * the reference bot's own ship ({@code InfosDrawer.drawHealth}): the name over hull and shield bars of 12 px with numbers; the
     * configuration at the name line's left (the reference bot puts it in the corner, on the bars). @return the name's top
     */
    private int dbHero(Graphics2D g, double x, double width, int bottom, WorldSnapshot w) {
        WorldSnapshot.Hero h = w.hero();
        int bar = 12;
        int barsTop = bottom - 2 * bar;
        g.setFont(hud.font(Font.PLAIN, 12f));
        java.awt.FontMetrics fm = g.getFontMetrics();
        int baseline = barsTop - 6;
        String config = orbit.app.I18n.t("conf. ") + h.config();
        int cw = fm.stringWidth(config) + 10;
        g.setColor(Hud.DIM);
        g.drawString(config, (float) x, baseline);
        g.setColor(Hud.TEXT);
        String name = Hud.clip(g, h.name(), (int) width - 2 * cw);
        g.drawString(name, (float) (x + (width - fm.stringWidth(name)) / 2), baseline);
        if (h.health().known()) {
            dbBars(g, x, barsTop, width, bar, h.health().hp(), h.health().hpMax(), h.health().shield(),
                    Math.max(h.health().shieldMax(), 1), true);
        }
        return baseline - fm.getAscent();
    }

    /**
     * the reference bot's pet ({@code InfosDrawer.drawHealth}): a quarter-wide hull bar of 6 px with the name over it, the fuel under
     * it; the pet's target likewise at the right end of the left half — over the bottom strip.
     */
    private void dbPet(Graphics2D g, double x, double width, double rightEnd, int bottom, WorldSnapshot w) {
        WorldSnapshot.Pet pet = w.pet();
        if (!pet.active() || width < 30) {
            return;
        }
        int bar = 6;
        int fuelTop = bottom - bar;
        int hullTop = fuelTop - 2 * bar; // the reference bot: the hull at −52, the fuel at −40
        g.setFont(hud.font(Font.PLAIN, 10f));
        if (pet.health().known()) {
            dbBars(g, x, hullTop, width, bar, pet.health().hp(), pet.health().hpMax(), 0, 0, false);
        }
        if (pet.fuelMax() > 0) {
            g.setColor(new Color(0x5a5a5a));
            g.fillRect((int) Math.round(x), fuelTop, (int) Math.round(width), bar);
            g.setColor(new Color(0xf2f2f2));
            g.fillRect((int) Math.round(x), fuelTop,
                    (int) Math.round(width * Math.max(0, Math.min(1, (double) pet.fuel() / pet.fuelMax()))), bar);
        }
        g.setColor(Hud.TEXT);
        String name = Hud.clip(g, pet.name(), (int) width);
        g.drawString(name, (float) (x + (width - g.getFontMetrics().stringWidth(name)) / 2), hullTop - 3);
        Ship self = w.ships().get(pet.id());
        Ship t = self == null ? null : w.ships().get(self.attackTargetId());
        if (t != null && t.health().known()) {
            double tx = rightEnd - width;
            dbBars(g, tx, hullTop, width, bar, t.health().hp(), t.health().hpMax(), 0, 0, false);
            g.setColor(shipColor(t, w.hero(), w.group()));
            String tn = Hud.clip(g, label(t), (int) width);
            g.drawString(tn, (float) (tx + (width - g.getFontMetrics().stringWidth(tn)) / 2), hullTop - 3);
        }
    }

    static final Color DB_HEALTH = new Color(0x3fa864);
    static final Color DB_SHIELD = new Color(0x4f82d1);

    /** the reference bot's bars: hull on a darker track, the shield under it; the numbers on them when {@code numbers}. */
    private void dbBars(Graphics2D g, double x, int y, double width, int height, double hp, double hpMax, double sh,
                        double shMax, boolean numbers) {
        int ix = (int) Math.round(x);
        int iw = (int) Math.round(width);
        g.setColor(DB_HEALTH.darker().darker());
        g.fillRect(ix, y, iw, height);
        g.setColor(DB_HEALTH);
        g.fillRect(ix, y, hpMax <= 0 ? 0 : (int) Math.round(iw * Math.max(0, Math.min(1, hp / hpMax))), height);
        Font font = hud.font(Font.PLAIN, 10f);
        if (numbers && height >= 8) {
            g.setFont(font);
            dbNumber(g, group(hp) + "/" + group(hpMax), ix, iw, y + height - 2);
        }
        if (shMax > 0) {
            int sy = y + height;
            g.setColor(DB_SHIELD.darker().darker());
            g.fillRect(ix, sy, iw, height);
            g.setColor(DB_SHIELD);
            g.fillRect(ix, sy, (int) Math.round(iw * Math.max(0, Math.min(1, sh / shMax))), height);
            if (numbers && height >= 8) {
                g.setFont(font);
                dbNumber(g, group(sh) + "/" + group(shMax), ix, iw, sy + height - 2);
            }
        }
    }

    private static void dbNumber(Graphics2D g, String text, int x, int width, int baseline) {
        java.awt.FontMetrics fm = g.getFontMetrics();
        g.setColor(Hud.TEXT);
        g.drawString(text, x + (width - fm.stringWidth(text)) / 2, baseline);
    }

    /** the reference bot's trail ({@code TrailDrawer}): the ship's way over the last seconds, fading from the oldest. */
    static final long TRAIL_NS = 15_000_000_000L;
    private final java.util.ArrayDeque<double[]> trail = new java.util.ArrayDeque<>();
    private int trailMap;

    private void trail(Graphics2D g, WorldSnapshot w, Projection p, double u) {
        WorldSnapshot.Hero h = w.hero();
        long now = w.nanos();
        if (trailMap != h.mapId()) {
            trail.clear();
            trailMap = h.mapId();
        }
        double[] last = trail.peekLast();
        double moved = last == null ? Double.MAX_VALUE : Math.hypot(h.x() - last[0], h.y() - last[1]);
        if (last != null && moved > 5_000) {
            trail.clear(); // a jump on the map (a revive, a teleport): no line across
            last = null;
        }
        if (last == null || moved > 250) {
            trail.addLast(new double[] {h.x(), h.y(), now});
        }
        while (!trail.isEmpty() && now - trail.peekFirst()[2] > TRAIL_NS) {
            trail.removeFirst();
        }
        if (trail.size() < 2) {
            return;
        }
        g.setStroke(new BasicStroke((float) Math.max(1, u), BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        double[] prev = null;
        for (double[] pt : trail) {
            if (prev != null) {
                float a = (float) Math.max(0, Math.min(1, 1 - (now - pt[2]) / (double) TRAIL_NS));
                g.setColor(new Color(224, 224, 224, (int) (200 * a)));
                g.draw(new Line2D.Double(p.x(prev[0]), p.y(prev[1]), p.x(pt[0]), p.y(pt[1])));
            }
            prev = pt;
        }
        g.setColor(new Color(224, 224, 224, 200));
        g.draw(new Line2D.Double(p.x(prev[0]), p.y(prev[1]), p.x(h.x()), p.y(h.y())));
        g.setStroke(new BasicStroke(1f));
    }

    /**
     * The game's own lines (a feed on the map: the game's own log): "you received 26 880 experience",
     * the items, the server's text — the last {@code lines}, a new one at once, the old fading out.
     */
    private void gameFeed(Graphics2D g, double vx, int top, double vw, int lines) {
        long now = feed.nowNanos();
        java.util.List<orbit.world.World.GameNote> all = feed.gameNotes();
        java.util.List<orbit.world.World.GameNote> shown = new java.util.ArrayList<>();
        for (int i = all.size() - 1; i >= 0 && shown.size() < lines; i--) {
            orbit.world.World.GameNote n = all.get(i);
            long age = now - n.nanos();
            if (age > FEED_SHOW_NS + FEED_FADE_NS) {
                break;
            }
            shown.add(0, n);
        }
        g.setFont(hud.font(Font.PLAIN, 12f));
        java.awt.FontMetrics fm = g.getFontMetrics();
        int y = top + fm.getAscent();
        for (orbit.world.World.GameNote n : shown) {
            long age = now - n.nanos();
            float a = age <= FEED_SHOW_NS ? 1f : Math.max(0f, 1f - (float) (age - FEED_SHOW_NS) / FEED_FADE_NS);
            String text = noteText(n);
            int tx = (int) Math.round(vx + (vw - fm.stringWidth(text)) / 2);
            if (overview && statsRight > 0) {
                tx = Math.max(tx, statsRight + 8); // clear of the stats on a small card
            }
            g.setColor(new Color(0, 0, 0, (int) (170 * a)));
            g.drawString(text, tx + 1, y + 1);
            Color c = n.amount() < 0 ? MinimapPanel.ENEMY : Hud.TEXT;
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) (235 * a)));
            g.drawString(text, tx, y);
            y += fm.getHeight() + 2;
        }
    }

    /** A game's line in the client's words: "you received 100 uridium", "spent 500 uridium", the server's text. */
    static String noteText(orbit.world.World.GameNote n) {
        if (n.text() != null) {
            return n.text();
        }
        if (n.item() != null && n.item().startsWith("ore_")) { // ore into the hold: the game logs no line of its own
            return orbit.app.I18n.t("You received ") + orbit.app.I18n.t(orbit.config.LootNames.of(n.item())) + ": "
                    + String.format("%,.0f", n.amount()).replace(',', ' ').replace('\u00a0', ' ');
        }
        String what = switch (n.item()) {
            case "uridium" -> "uridium";
            case "credits" -> "credits";
            case "experience" -> "experience";
            case "honor" -> "honor";
            default -> orbit.app.SessionSummary.displayName(n.item());
        };
        String amount = String.format("%,.0f", Math.abs(n.amount())).replace(',', ' ').replace('\u00a0', ' ');
        return (n.amount() < 0 ? orbit.app.I18n.t("Spent ") : orbit.app.I18n.t("You received ")) + amount + " " + what;
    }

    static final Color BOX_CHECK = new Color(0xff3b30);
    static final Color OFFENDER = new Color(0xff6b3d);
    static final Color OFFENDER_FILL = new Color(255, 107, 61, 26);

    /** The game's box check: its circle on the map and the task with the time left, big, over the map. */
    private void boxCheck(Graphics2D g, WorldSnapshot w, Projection p, double vx, double vy, double vw) {
        WorldSnapshot.BoxCheck c = w.boxCheck();
        double rx = c.radius() * p.sx();
        double ry = c.radius() * p.sy();
        g.setColor(BOX_CHECK);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[] {6f, 5f}, 0f));
        g.draw(new Ellipse2D.Double(p.x(c.x()) - rx, p.y(c.y()) - ry, 2 * rx, 2 * ry));
        g.setStroke(new BasicStroke(1f));
        double s = 4;
        for (WorldSnapshot.BoxCheck.CheckBox b : c.boxes()) {
            if (b.picked()) {
                continue;
            }
            Rectangle2D.Double box = new Rectangle2D.Double(p.x(b.x()) - s, p.y(b.y()) - s, 2 * s, 2 * s);
            g.setColor(b.red() ? BOX_CHECK : Color.BLACK);
            g.fill(box);
            g.setColor(b.red() == c.pickRed() ? Color.WHITE : Color.GRAY);
            g.draw(box);
        }
        String text = c.text(w.nanos());
        g.setFont(hud.font(Font.BOLD, 18f));
        java.awt.FontMetrics fm = g.getFontMetrics();
        int pad = 10;
        int width = Math.min((int) vw - 20, fm.stringWidth(text) + 2 * pad);
        int height = fm.getHeight() + 2 * pad - 4;
        int x = (int) Math.round(vx + (vw - width) / 2);
        int y = (int) Math.round(vy) + 52;
        g.setColor(new Color(120, 10, 10, 225));
        g.fill(new java.awt.geom.RoundRectangle2D.Double(x, y, width, height, 10, 10));
        g.setColor(BOX_CHECK);
        g.setStroke(new BasicStroke(2f));
        g.draw(new java.awt.geom.RoundRectangle2D.Double(x, y, width, height, 10, 10));
        g.setStroke(new BasicStroke(1f));
        g.setColor(Color.WHITE);
        Shape clip = g.getClip();
        g.clip(new Rectangle2D.Double(x + pad, y, width - 2 * pad, height));
        g.drawString(text, x + pad, y + pad + fm.getAscent() - 2);
        g.setClip(clip);
    }

    /**
     * The pet's enemy locator point: a ring like the selected target's, in its own colour. On the selected target
     * itself it goes round the red ring at the same gap, so one ring or two never overlap.
     */
    private void locatorRing(Graphics2D g, WorldSnapshot w, Projection p, double u, Ship target, Font labelFont) {
        WorldSnapshot.Pet pet = w.pet();
        if (!pet.active() || !pet.locatorWithin(w.nanos(), Hud.LOCATOR_SHOWN_MS)) {
            return;
        }
        // the server's point comes every few seconds and the NPC moves on meanwhile: the ring rides the NPC by the point —
        // the selected target first, else the nearest one (the ring lagged behind the target, the
        // red one did not)
        double px = pet.locatorX();
        double py = pet.locatorY();
        Ship on = target != null && target.npc() && Math.hypot(target.x() - px, target.y() - py) <= LOCATOR_SNAP ? target
                : w.ships().values().stream().filter(Ship::npc)
                        .filter(s -> Math.hypot(s.x() - px, s.y() - py) <= LOCATOR_SNAP)
                        .min(java.util.Comparator.comparingDouble(s -> Math.hypot(s.x() - px, s.y() - py))).orElse(null);
        boolean onTarget = on != null && on == target;
        double cx = on != null ? p.x(on.x()) : p.x(px);
        double cy = on != null ? p.y(on.y()) : p.y(py);
        double r = onTarget ? 10 * u : 7 * u;
        g.setColor(LOCATOR);
        g.setStroke(new BasicStroke((float) (1.5 * u)));
        g.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
        g.setStroke(new BasicStroke(1f));
        if (!onTarget) {
            g.setFont(labelFont);
            drawLabel(g, orbit.app.I18n.t("locator"), cx + r + 4 * u, cy + 4 * u, LOCATOR);
        }
    }

    /** How far an NPC may have gone from the locator's last point and still be the one it shows (game units). */
    static final double LOCATOR_SNAP = 1_500;

    /** Faint lines every 1000 game units, like the game's own minimap ruler. */
    private void grid(Graphics2D g, Projection p, MapCatalog.MapInfo map, boolean picture) {
        if (p.scale() * 1000 < 18) {
            return;
        }
        g.setColor(new Color(255, 255, 255, picture ? 14 : 20));
        for (int x = 1000; x < map.width(); x += 1000) {
            g.draw(new Line2D.Double(p.x(x), p.y(0), p.x(x), p.y(map.height())));
        }
        for (int y = 1000; y < map.height(); y += 1000) {
            g.draw(new Line2D.Double(p.x(0), p.y(y), p.x(map.width()), p.y(y)));
        }
    }

    /** A name next to a mark, with a dark shadow so it reads on any background. */
    private static void drawLabel(Graphics2D g, String text, double x, double y, Color color) {
        g.setColor(new Color(0, 0, 0, 170));
        g.drawString(text, (float) x + 1, (float) y + 1);
        g.setColor(color);
        g.drawString(text, (float) x, (float) y);
    }

    /** From this map width the fight and the ship are shown over the map too. */
    static final double BIG_MAP = 760;

    /** Up to this many attackers get a name on the map; a swarm is listed in the corner panel only. */
    private static final int MAX_ATTACKER_LABELS = 3;

    static String label(Ship s) {
        String tag = s.clanTag() == null || s.clanTag().isBlank() ? "" : "[" + s.clanTag() + "] ";
        return tag + s.name();
    }

    /** Tooltip for the object under the mouse: name, kind, ship, health, distance. */
    @Override
    public String getToolTipText(java.awt.event.MouseEvent e) {
        WorldSnapshot w = feed.snapshot();
        WorldSnapshot.Hero hero = w.hero();
        MapCatalog.MapInfo map = catalog.info(hero.mapId());
        Projection pr = projection(map);
        double scale = pr.scale();
        double mx = (e.getX() - pr.ox()) / pr.sx();
        double my = (e.getY() - pr.oy()) / pr.sy();
        double reach = 8 / scale;
        Ship best = null;
        double bestD = reach;
        for (Ship s : w.ships().values()) {
            double d = Math.hypot(s.x() - mx, s.y() - my);
            if (d < bestD) {
                bestD = d;
                best = s;
            }
        }
        if (best == null) {
            for (WorldSnapshot.Portal portal : w.portals().values()) {
                if (Math.hypot(portal.x() - mx, portal.y() - my) < reach) {
                    MapCatalog.Portal known = catalog.portalNear(hero.mapId(), portal.x(), portal.y(), 50);
                    orbit.bot.run.BotRunner r = feed.runner();
                    String gl = gateLabel(hero.mapId(), portal);
                    if (gl != null) {
                        return orbit.app.I18n.t("Portal: ") + gl + "  (" + portal.x() / 100 + "/" + portal.y() / 100 + ")";
                    }
                    return orbit.app.I18n.t("Portal") + (known != null ? orbit.app.I18n.t(" on ") + known.toName() : "") + "  (" + portal.x() / 100 + "/"
                            + portal.y() / 100 + ")" + (!overview && known != null && r != null && r.takesOrders()
                            ? orbit.app.I18n.t(" — right click: jump") : "");
                }
            }
            return null;
        }
        String kind = switch (best.kind()) {
            case NPC -> "NPC";
            case PET -> orbit.app.I18n.t("pet");
            case PLAYER -> best.factionId() == hero.factionId() ? orbit.app.I18n.t("own player") : orbit.app.I18n.t("other player");
        };
        StringBuilder t = new StringBuilder("<html><b>").append(escape(label(best))).append("</b><br>").append(kind);
        if (!best.typeId().isBlank()) {
            t.append(", ").append(escape(Hud.shipName(best.typeId())));
        }
        if (best.health().known()) {
            t.append(String.format("<br>HP %,.0f / %,.0f", best.health().hp(), best.health().hpMax()));
        }
        if (best.health().shieldMax() > 0) {
            t.append(String.format(orbit.app.I18n.t(", shield %,d / %,d"), best.health().shield(), best.health().shieldMax()));
        }
        t.append(String.format(orbit.app.I18n.t("<br>distance %,.0f"), best.distanceTo(hero.x(), hero.y())));
        if (best.lockedByOther()) {
            t.append(orbit.app.I18n.t("<br>another player is hitting it"));
        }
        return t.append("</html>").toString();
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    static Color shipColor(Ship s, WorldSnapshot.Hero hero, WorldSnapshot.Group group) {
        if (group.members().stream().anyMatch(m -> m.id() == s.id())) {
            return ALLY;
        }
        return switch (s.kind()) {
            case PET -> PET;
            case NPC -> s.lockedByOther() ? NPC_TAKEN : NPC;
            case PLAYER -> s.factionId() == hero.factionId() ? (hero.clanId() != 0 && s.clanId() == hero.clanId() ? ALLY : FRIEND)
                    : ENEMY;
        };
    }

    private static Shape zoneShape(WorldSnapshot.Zone z, Projection p) {
        List<Integer> c = z.coords();
        if (z.shape() == MapAddPOICommand.SHAPETYPE_CIRCLE) {
            if (c.size() < 3) {
                return null;
            }
            double rx = c.get(2) * p.sx();
            double ry = c.get(2) * p.sy();
            return new Ellipse2D.Double(p.x(c.get(0)) - rx, p.y(c.get(1)) - ry, 2 * rx, 2 * ry);
        }
        if (c.size() < 4) {
            return null;
        }
        if (z.shape() == MapAddPOICommand.SHAPETYPE_RECTANGLE) {
            double minX = Double.MAX_VALUE;
            double minY = Double.MAX_VALUE;
            double maxX = -Double.MAX_VALUE;
            double maxY = -Double.MAX_VALUE;
            for (int i = 0; i + 1 < c.size(); i += 2) {
                minX = Math.min(minX, c.get(i));
                maxX = Math.max(maxX, c.get(i));
                minY = Math.min(minY, c.get(i + 1));
                maxY = Math.max(maxY, c.get(i + 1));
            }
            return new Rectangle2D.Double(p.x(minX), p.y(minY), (maxX - minX) * p.sx(), (maxY - minY) * p.sy());
        }
        Path2D.Double poly = new Path2D.Double();
        poly.moveTo(p.x(c.get(0)), p.y(c.get(1)));
        for (int i = 2; i + 1 < c.size(); i += 2) {
            poly.lineTo(p.x(c.get(i)), p.y(c.get(i + 1)));
        }
        poly.closePath();
        return poly;
    }

    /** {@code sx} and {@code sy} differ only for the map stretched over the whole screen. */
    private record Projection(double ox, double oy, double sx, double sy) {
        double x(double mapX) {
            return ox + mapX * sx;
        }

        double y(double mapY) {
            return oy + mapY * sy;
        }

        /** Game units to pixels for sizes (the smaller of the two when stretched). */
        double scale() {
            return Math.min(sx, sy);
        }
    }

    /**
     * In a galaxy gate a portal by its type: home (type 1, out of the gate) or on (the next stage, the next map);
     * {@code null} out of a gate (in ABG the left portal was labelled 3-1, but it leads to the next wave).
     */
    static String gateLabel(int mapId, WorldSnapshot.Portal p) {
        if (orbit.config.GateCatalog.byMap(mapId) == null) {
            return null;
        }
        return p.designId() == orbit.config.GateCatalog.HOME_PORTAL ? orbit.app.I18n.t("home") : orbit.app.I18n.t("farther");
    }
}
