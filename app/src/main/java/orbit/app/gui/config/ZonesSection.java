package orbit.app.gui.config;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingUtilities;
import orbit.config.BotConfig;
import orbit.world.maps.MapCatalog;

/**
 * «Зоны»: preferred and avoided areas drawn on the map, cell by cell (a 30 × 30 grid over the map,
 * the way the reference bot stores them), edited the way the reference bot's zone editor does it: drag a frame over the cells (a
 * click is a frame of one); on release, a frame whose cells are all like the first one flips them, a mixed one
 * is filled by the left button and cleared by the right; the middle button flips every cell on its own.
 */
final class ZonesSection implements Section {

    static final int RESOLUTION = 30;
    private static final Color PREFERRED = new Color(70, 190, 90, 120);
    private static final Color AVOIDED = new Color(220, 70, 60, 120);

    private final MapCatalog catalog;
    private final MapBox map;
    private final JRadioButton preferred = new JRadioButton("Предпочтительная зона", true);
    private final JRadioButton avoided = new JRadioButton("Запретная зона");
    private final Canvas canvas = new Canvas();
    private final Map<Integer, boolean[][][]> grids = new TreeMap<>(); // map → [layer][y][x]
    private Map<Integer, List<BotConfig.SafetySpot>> spots = Map.of();
    private final JComponent view;

    ZonesSection(MapCatalog catalog) {
        this.catalog = catalog;
        this.map = new MapBox(catalog);
        map.addActionListener(e -> canvas.repaint());
        orbit.app.gui.MinimapBackgrounds.onLoaded(() -> javax.swing.SwingUtilities.invokeLater(canvas::repaint));
        ButtonGroup g = new ButtonGroup();
        g.add(preferred);
        g.add(avoided);
        JButton clear = new JButton("Очистить");
        clear.addActionListener(e -> {
            boolean[][] layer = layer(map.mapId());
            for (boolean[] row : layer) {
                java.util.Arrays.fill(row, false);
            }
            canvas.repaint();
        });
        // never scrolls: the controls in one line (wrapping when narrow), the whole map in the rest of the tab
        javax.swing.JLabel help = new javax.swing.JLabel("ⓘ");
        help.setForeground(Color.GRAY);
        help.setToolTipText("<html>Как в the reference bot: выделите рамкой (или кликните клетку).<br>Одинаковые клетки — "
                + "переключатся; разные — ЛКМ закрасит, ПКМ сотрёт;<br>колесо — каждую наоборот. Зоны свои для каждой карты.</html>");
        canvas.setToolTipText(null);
        preferred.setText("Предпочтительная");
        avoided.setText("Запретная");
        JPanel controls = new JPanel(new orbit.app.gui.WrapLayout(java.awt.FlowLayout.LEFT, 8, 4));
        controls.add(new javax.swing.JLabel("Карта"));
        controls.add(map);
        controls.add(new javax.swing.JLabel("   Зона"));
        controls.add(preferred);
        controls.add(avoided);
        controls.add(clear);
        controls.add(help);
        JPanel page = new JPanel(new java.awt.BorderLayout(0, 4));
        page.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 6, 8, 8));
        page.add(controls, java.awt.BorderLayout.NORTH);
        page.add(canvas, java.awt.BorderLayout.CENTER);
        view = page;
    }

    @Override
    public String title() {
        return "Зоны";
    }

    @Override
    public JComponent view() {
        return view;
    }

    @Override
    public void load(BotConfig c) {
        grids.clear();
        c.zones().forEach((id, z) -> {
            boolean[][][] g = new boolean[2][RESOLUTION][RESOLUTION];
            fill(g[0], z.preferred());
            fill(g[1], z.avoided());
            grids.put(id, g);
        });
        spots = c.safetySpots();
        map.setMap(c.general().workingMap());
        canvas.repaint();
    }

    @Override
    public BotConfig apply(BotConfig c) {
        Map<Integer, BotConfig.Zones> out = new TreeMap<>();
        grids.forEach((id, g) -> {
            BotConfig.ZoneGrid p = grid(g[0]);
            BotConfig.ZoneGrid a = grid(g[1]);
            if (p != null || a != null) {
                out.put(id, new BotConfig.Zones(p, a));
            }
        });
        return c.withZones(out);
    }

    /** Rescales a stored grid of another resolution onto ours. */
    private static void fill(boolean[][] target, BotConfig.ZoneGrid g) {
        if (g == null || g.resolution() <= 0) {
            return;
        }
        for (int y = 0; y < RESOLUTION; y++) {
            for (int x = 0; x < RESOLUTION; x++) {
                int sy = y * g.resolution() / RESOLUTION;
                int sx = x * g.resolution() / RESOLUTION;
                String row = sy < g.rows().size() ? g.rows().get(sy) : "";
                target[y][x] = sx < row.length() && row.charAt(sx) == '#';
            }
        }
    }

    private static BotConfig.ZoneGrid grid(boolean[][] cells) {
        List<String> rows = new ArrayList<>();
        boolean any = false;
        for (boolean[] r : cells) {
            StringBuilder b = new StringBuilder();
            for (boolean on : r) {
                b.append(on ? '#' : '.');
                any |= on;
            }
            rows.add(b.toString());
        }
        return any ? new BotConfig.ZoneGrid(RESOLUTION, rows) : null;
    }

    private boolean[][] layer(int mapId) {
        return grids.computeIfAbsent(mapId, k -> new boolean[2][RESOLUTION][RESOLUTION])[preferred.isSelected() ? 0 : 1];
    }

    /** Below this width the map is drawn without names. */
    private static final int SMALL = 240;

    /** The map with its grid. */
    private final class Canvas extends JPanel {

        /** The frame being dragged: where it started and where the mouse is (cells), or {@code null}. */
        private int[] from;
        private int[] to;
        /** The cell under the mouse, for the highlight. */
        private int[] hover;

        Canvas() {
            setPreferredSize(new Dimension(640, 420));
            setMinimumSize(new Dimension(60, 40)); // the map scales down to fit whatever room is left
            setBackground(new Color(18, 22, 30));
            MouseAdapter m = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    from = cell(e);
                    to = from;
                    repaint();
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    int[] c = cell(e);
                    hover = c;
                    if (from != null && c != null) {
                        to = c;
                    }
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (from != null && to != null) {
                        apply(SwingUtilities.isMiddleMouseButton(e), SwingUtilities.isLeftMouseButton(e));
                    }
                    from = null;
                    to = null;
                    repaint();
                }

                @Override
                public void mouseMoved(MouseEvent e) {
                    hover = cell(e);
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = null;
                    repaint();
                }
            };
            addMouseListener(m);
            addMouseMotionListener(m);
        }

        private java.awt.Rectangle area() {
            MapCatalog.MapInfo info = catalog.info(map.mapId());
            double aspect = (double) info.width() / info.height();
            int w = getWidth() - 4;
            int h = getHeight() - 4;
            if (w / aspect > h) {
                w = (int) (h * aspect);
            } else {
                h = (int) (w / aspect);
            }
            return new java.awt.Rectangle((getWidth() - w) / 2, (getHeight() - h) / 2, w, h);
        }

        /** The grid cell under the mouse, or {@code null} off the map. */
        private int[] cell(MouseEvent e) {
            java.awt.Rectangle a = area();
            int x = (e.getX() - a.x) * RESOLUTION / Math.max(1, a.width);
            int y = (e.getY() - a.y) * RESOLUTION / Math.max(1, a.height);
            return x >= 0 && y >= 0 && x < RESOLUTION && y < RESOLUTION ? new int[] {x, y} : null;
        }

        /**
         * the reference bot's rule for the released frame: the middle button flips each cell; otherwise, all cells like
         * the first one — flip them all; mixed — the left button fills, the right one clears.
         */
        private void apply(boolean each, boolean left) {
            frame(layer(map.mapId()), from[0], from[1], to[0], to[1], each, left);
        }

        /** A cell's rectangle on the screen. */
        private java.awt.Rectangle cellRect(java.awt.Rectangle a, int x0, int y0, int x1, int y1) {
            int sx = a.x + x0 * a.width / RESOLUTION;
            int sy = a.y + y0 * a.height / RESOLUTION;
            return new java.awt.Rectangle(sx, sy, a.x + (x1 + 1) * a.width / RESOLUTION - sx,
                    a.y + (y1 + 1) * a.height / RESOLUTION - sy);
        }

        private double sx(java.awt.Rectangle a, MapCatalog.MapInfo info, double x) {
            return a.x + x / info.width() * a.width;
        }

        private double sy(java.awt.Rectangle a, MapCatalog.MapInfo info, double y) {
            return a.y + y / info.height() * a.height;
        }

        /** Obstacles the bot saw here: no-access and mine fields red, radiation and damage orange, the base ring blue. */
        private void features(Graphics2D g, java.awt.Rectangle a, MapCatalog.MapInfo info) {
            for (orbit.app.MapFeatures.Obstacle o : orbit.app.MapFeatures.shared().obstacles(info.id())) {
                java.awt.Shape sh = shape(a, info, o);
                if (sh == null) {
                    continue;
                }
                boolean base = o.type() == orbit.app.MapFeatures.BASE_ZONE;
                Color c = base ? new Color(80, 160, 255) : o.type() == 8 || o.type() == 3 ? new Color(245, 150, 50)
                        : new Color(230, 70, 60);
                if (o.inverted()) {
                    java.awt.geom.Path2D.Double outside = new java.awt.geom.Path2D.Double(java.awt.geom.Path2D.WIND_EVEN_ODD);
                    outside.append(a, false);
                    outside.append(sh, false);
                    sh = outside;
                }
                g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), base ? 28 : 60));
                g.fill(sh);
                g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), base ? 120 : 170));
                g.setStroke(new BasicStroke(1f));
                g.draw(sh);
            }
        }

        private java.awt.Shape shape(java.awt.Rectangle a, MapCatalog.MapInfo info, orbit.app.MapFeatures.Obstacle o) {
            List<Integer> c = o.coords();
            if (o.shape() == 0) { // circle
                if (c.size() < 3) {
                    return null;
                }
                double rx = (double) c.get(2) / info.width() * a.width;
                double ry = (double) c.get(2) / info.height() * a.height;
                return new java.awt.geom.Ellipse2D.Double(sx(a, info, c.get(0)) - rx, sy(a, info, c.get(1)) - ry, 2 * rx, 2 * ry);
            }
            if (c.size() < 4) {
                return null;
            }
            if (o.shape() == 2) { // rectangle: its corners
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
                return new java.awt.geom.Rectangle2D.Double(sx(a, info, minX), sy(a, info, minY),
                        sx(a, info, maxX) - sx(a, info, minX), sy(a, info, maxY) - sy(a, info, minY));
            }
            java.awt.geom.Path2D.Double poly = new java.awt.geom.Path2D.Double();
            poly.moveTo(sx(a, info, c.get(0)), sy(a, info, c.get(1)));
            for (int i = 2; i + 1 < c.size(); i += 2) {
                poly.lineTo(sx(a, info, c.get(i)), sy(a, info, c.get(i + 1)));
            }
            poly.closePath();
            return poly;
        }

        /** Stations: a base's HQ with a word (own / shared / other company), clan battle stations as diamonds. */
        private void stations(Graphics2D g, java.awt.Rectangle a, MapCatalog.MapInfo info) {
            for (orbit.app.MapFeatures.Station st : orbit.app.MapFeatures.shared().stations(info.id())) {
                double x = sx(a, info, st.x());
                double y = sy(a, info, st.y());
                if (st.type() == 36) {
                    java.awt.geom.Path2D.Double d = new java.awt.geom.Path2D.Double();
                    d.moveTo(x, y - 6);
                    d.lineTo(x + 6, y);
                    d.lineTo(x, y + 6);
                    d.lineTo(x - 6, y);
                    d.closePath();
                    g.setColor(new Color(240, 90, 80));
                    g.fill(d);
                    if (a.width >= SMALL) {
                        g.drawString("станция" + (st.clanTag().isEmpty() ? "" : " [" + st.clanTag() + "]"), (int) x + 8, (int) y + 4);
                    }
                    continue;
                }
                boolean hq = st.type() == 46 || st.type() == 47;
                Color c = st.faction() == 0 ? new Color(200, 200, 210) : new Color(90, 170, 255);
                g.setColor(c);
                int sz = hq ? 9 : 5;
                g.fillRect((int) x - sz / 2, (int) y - sz / 2, sz, sz);
                if (hq && a.width >= SMALL) {
                    String[] company = {"", "MMO", "EIC", "VRU"};
                    g.drawString(st.faction() == 0 ? "общая база" : "база " + (st.faction() < company.length
                            ? company[st.faction()] : String.valueOf(st.faction())), (int) x + 8, (int) y + 4);
                }
                if (!hq && st.faction() == 0 && st.type() >= 50 && st.type() <= 52 && a.width >= SMALL) {
                    g.drawString("станция (общая)", (int) x + 8, (int) y + 4);
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            java.awt.Rectangle a = area();
            MapCatalog.MapInfo info = catalog.info(map.mapId());
            g.setColor(new Color(28, 34, 46));
            g.fillRect(a.x, a.y, a.width, a.height);
            // the game's own picture of the map, dimmed, then what the bot saw on it: obstacles and stations
            java.awt.image.BufferedImage bg = orbit.app.gui.MinimapBackgrounds.get(map.mapId());
            if (bg != null) {
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.drawImage(bg, a.x, a.y, a.width, a.height, null);
                g.setColor(new Color(8, 10, 16, 120));
                g.fillRect(a.x, a.y, a.width, a.height);
            }
            features(g, a, info);
            boolean[][][] layers = grids.get(map.mapId());
            if (layers != null) {
                for (int l = 0; l < 2; l++) {
                    g.setColor(l == 0 ? PREFERRED : AVOIDED);
                    for (int y = 0; y < RESOLUTION; y++) {
                        for (int x = 0; x < RESOLUTION; x++) {
                            if (layers[l][y][x]) {
                                int x0 = a.x + x * a.width / RESOLUTION;
                                int y0 = a.y + y * a.height / RESOLUTION;
                                g.fillRect(x0, y0, a.x + (x + 1) * a.width / RESOLUTION - x0,
                                        a.y + (y + 1) * a.height / RESOLUTION - y0);
                            }
                        }
                    }
                }
            }
            g.setColor(new Color(255, 255, 255, 18));
            for (int i = 1; i < RESOLUTION; i++) {
                g.drawLine(a.x + i * a.width / RESOLUTION, a.y, a.x + i * a.width / RESOLUTION, a.y + a.height);
                g.drawLine(a.x, a.y + i * a.height / RESOLUTION, a.x + a.width, a.y + i * a.height / RESOLUTION);
            }
            // what the mouse would change: the frame being dragged, or the cell under it
            Color mark = preferred.isSelected() ? PREFERRED : AVOIDED;
            if (from != null && to != null) {
                java.awt.Rectangle r = cellRect(a, Math.min(from[0], to[0]), Math.min(from[1], to[1]),
                        Math.max(from[0], to[0]), Math.max(from[1], to[1]));
                g.setColor(new Color(mark.getRed(), mark.getGreen(), mark.getBlue(), 60));
                g.fill(r);
                g.setColor(new Color(mark.getRed(), mark.getGreen(), mark.getBlue(), 220));
                g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] {5f, 4f}, 0f));
                g.draw(r);
            } else if (hover != null) {
                g.setColor(new Color(mark.getRed(), mark.getGreen(), mark.getBlue(), 200));
                g.setStroke(new BasicStroke(1.5f));
                g.draw(cellRect(a, hover[0], hover[1], hover[0], hover[1]));
            }
            g.setColor(new Color(120, 140, 170));
            g.setStroke(new BasicStroke(1.5f));
            g.drawRect(a.x, a.y, a.width, a.height);
            g.setFont(g.getFont().deriveFont(11f));
            for (MapCatalog.Portal p : catalog.portals(info.id())) {
                int px = a.x + (int) ((double) p.x() / info.width() * a.width);
                int py = a.y + (int) ((double) p.y() / info.height() * a.height);
                g.setColor(new Color(240, 240, 240));
                g.drawOval(px - 6, py - 6, 12, 12);
                if (a.width >= SMALL) {
                    g.drawString(p.toName(), px + 8, py + 4);
                }
            }
            stations(g, a, info);
            for (BotConfig.SafetySpot s : spots.getOrDefault(info.id(), List.of())) {
                int px = a.x + (int) ((double) s.x() / info.width() * a.width);
                int py = a.y + (int) ((double) s.y() / info.height() * a.height);
                g.setColor(new Color(90, 170, 255));
                g.fillOval(px - 3, py - 3, 6, 6);
            }
            if (a.width >= SMALL) { // a tiny map keeps only its marks: the names would cover it
                g.setColor(Color.LIGHT_GRAY);
                g.drawString(info.name() + "   " + info.width() / 100 + "×" + info.height() / 100, a.x + 6, a.y + 16);
            }
        }
    }

    /**
     * the reference bot's zone editor rule for a frame from the cell (fx, fy) to (tx, ty): {@code each} (middle button) flips
     * every cell; otherwise, all cells like the first one — all flipped; mixed — {@code left} fills, else clears.
     */
    static void frame(boolean[][] layer, int fx, int fy, int tx, int ty, boolean each, boolean left) {
        int x0 = Math.min(fx, tx);
        int x1 = Math.max(fx, tx);
        int y0 = Math.min(fy, ty);
        int y1 = Math.max(fy, ty);
        boolean first = layer[fy][fx];
        boolean mixed = false;
        for (int y = y0; y <= y1 && !mixed; y++) {
            for (int x = x0; x <= x1; x++) {
                if (layer[y][x] != first) {
                    mixed = true;
                    break;
                }
            }
        }
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                layer[y][x] = each ? !layer[y][x] : mixed ? left : !first;
            }
        }
    }
}
