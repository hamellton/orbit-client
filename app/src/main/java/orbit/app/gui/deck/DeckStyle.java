package orbit.app.gui.deck;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JToggleButton;
import orbit.app.gui.Theme;

/** Deck's own small parts in the program's colours (docs/DECK.md). */
final class DeckStyle {

    private DeckStyle() {
    }


    /**
     * A choice of a row of choices: the chosen one plainly marked (the selection colour), never by the keyboard focus —
     * the focus ring made another choice look chosen after a tab change (seen live 2026-12-05).
     */
    static JToggleButton toggle(String text) {
        JToggleButton b = new JToggleButton(text);
        b.setFocusable(false);
        b.addItemListener(e -> mark(b));
        mark(b);
        return b;
    }

    private static void mark(JToggleButton b) {
        b.setBackground(b.isSelected() ? DeckPalette.p().selection() : DeckPalette.p().button());
        b.setForeground(b.isSelected() ? DeckPalette.p().text() : DeckPalette.p().dim());
        b.setFont(b.getFont().deriveFont(b.isSelected() ? Font.BOLD : Font.PLAIN));
    }

    /** A config's name in a box with a clear chevron, as a closed drop-down list looks (a click opens the configs). */
    static final class ConfigButton extends JButton {
        ConfigButton() {
            setFocusable(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            setToolTipText(orbit.app.I18n.t("Click — choose another config (the account switches at once)"));
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(Math.min(260, fm.stringWidth(getText()) + 40), 26);
        }

        @Override
        protected void paintComponent(Graphics g) {
            paintBox((Graphics2D) g, 0, 0, getWidth(), getHeight(), getText(), getFont(), getModel().isRollover());
        }
    }

    /** The drop-down box: the field colour, the border, the name cut with «…» when long, the chevron on the right. */
    static void paintBox(Graphics2D g0, int x, int y, int w, int h, String text, Font font, boolean hover) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(hover ? DeckPalette.p().hover() : DeckPalette.p().field());
        g.fillRoundRect(x, y, w - 1, h - 1, 6, 6);
        g.setColor(Theme.CONTROL_BORDER); // clear on Windows too, where nothing shadows the box
        g.drawRoundRect(x, y, w - 1, h - 1, 6, 6);
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        int room = w - 34;
        String shown = text;
        if (fm.stringWidth(shown) > room) {
            while (shown.length() > 1 && fm.stringWidth(shown + "…") > room) {
                shown = shown.substring(0, shown.length() - 1);
            }
            shown += "…";
        }
        g.setColor(DeckPalette.p().text());
        g.drawString(shown, x + 9, y + (h + fm.getAscent() - fm.getDescent()) / 2);
        // the chevron: two strokes, clearly a drop-down
        int cx = x + w - 15;
        int cy = y + h / 2 - 1;
        g.setColor(DeckPalette.p().dim());
        g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(cx - 4, cy - 2, cx, cy + 2);
        g.drawLine(cx, cy + 2, cx + 4, cy - 2);
        g.dispose();
    }

    /** A cell renderer piece that paints the drop-down box (the accounts table's config column). */
    static class ConfigCell extends JComponent {
        String text = "";
        Color back = DeckPalette.p().field();

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(back);
            g.fillRect(0, 0, getWidth(), getHeight());
            int h = Math.min(24, getHeight() - 6);
            paintBox((Graphics2D) g, 6, (getHeight() - h) / 2, getWidth() - 12, h, text, getFont(), false);
        }
    }

    /** Marks a part Deck does not recolour: the map, the program's own account view, its cards and log. */
    static <T extends JComponent> T keep(T c) {
        c.putClientProperty("deck.keep", true);
        return c;
    }

    /**
     * Gives the standard parts under {@code root} the theme's colours (FlatLaf's per-part style: the program's other
     * windows and Radar keep theirs). Parts marked by {@link #keep} and what is under them are left alone.
     */
    static void apply(java.awt.Component root) {
        DeckPalette p = DeckPalette.p();
        if (root instanceof JComponent j && Boolean.TRUE.equals(j.getClientProperty("deck.keep"))) {
            return;
        }
        String bg = DeckPalette.hex(p.bg());
        String surface = DeckPalette.hex(p.surface());
        String field = DeckPalette.hex(p.field());
        String text = DeckPalette.hex(p.text());
        String border = DeckPalette.hex(p.border());
        // fields, buttons and lists: the brighter control border (Windows draws no shadow round them)
        String control = Theme.hex(Theme.CONTROL_BORDER);
        String menu = Theme.hex(Theme.MENU);
        String button = DeckPalette.hex(p.button());
        String hover = DeckPalette.hex(p.hover());
        String sel = DeckPalette.hex(p.selection());
        String dim = DeckPalette.hex(p.dim());
        if (root instanceof javax.swing.JTable t) {
            t.setBackground(p.field());
            t.setForeground(p.text());
            t.setGridColor(p.rule());
            t.setSelectionBackground(p.selection());
            t.setSelectionForeground(p.text());
            if (t.getTableHeader() != null) {
                t.getTableHeader().putClientProperty("FlatLaf.style", "background: " + surface + "; foreground: " + text
                        + "; separatorColor: " + border + "; bottomSeparatorColor: " + border);
            }
        } else if (root instanceof javax.swing.JTabbedPane tp) {
            tp.setOpaque(true);
            tp.setBackground(p.surface()); // the strip beside the tabs too, not the window's dark
            tp.putClientProperty("JTabbedPane.showTabSeparators", true); // each tab plainly apart (seen live 2026-12-05)
            // the chosen, hovered and focused tabs too: the dark theme's white words on a light tab could not be read
            tp.putClientProperty("FlatLaf.style", "background: " + surface + "; foreground: " + text + "; selectedBackground: "
                    + bg + "; selectedForeground: " + text + "; hoverColor: " + hover + "; hoverForeground: " + text
                    + "; focusColor: " + bg + "; focusForeground: " + text + "; underlineColor: " + DeckPalette.hex(p.accent())
                    + "; inactiveUnderlineColor: " + DeckPalette.hex(p.accent()) + "; contentAreaColor: " + border
                    + "; tabSeparatorColor: " + DeckPalette.hex(p.light() ? new java.awt.Color(0x9aa7b6) : new java.awt.Color(0x3a4659))
                    + "; disabledForeground: " + dim);
        } else if (root instanceof javax.swing.JScrollPane sp) {
            sp.setBackground(p.bg());
            sp.getViewport().setBackground(p.bg());
            for (String corner : new String[] {javax.swing.ScrollPaneConstants.UPPER_RIGHT_CORNER,
                javax.swing.ScrollPaneConstants.LOWER_RIGHT_CORNER}) {
                java.awt.Component c = sp.getCorner(corner);
                if (c != null) {
                    c.setBackground(p.surface());
                }
            }
        } else if (root instanceof javax.swing.JScrollBar sb) {
            sb.putClientProperty("FlatLaf.style", "track: " + bg + "; thumb: " + border + "; hoverThumbColor: " + dim
                    + "; hoverTrackColor: " + bg);
        } else if (root instanceof javax.swing.JViewport v) {
            if (v.getBackground() == null || v.getBackground() instanceof javax.swing.plaf.UIResource) {
                v.setBackground(p.bg());
            }
        } else if (root instanceof javax.swing.JToggleButton) {
            // DeckStyle.toggle paints its own choice colours
            root.setForeground(((javax.swing.JToggleButton) root).isSelected() ? p.text() : p.dim());
        } else if (root instanceof ConfigButton) {
            // drawn by paintBox
        } else if (root instanceof javax.swing.AbstractButton b) {
            b.putClientProperty("FlatLaf.style", "background: " + button + "; foreground: " + text + "; borderColor: " + control
                    + "; hoverBackground: " + hover + "; pressedBackground: " + sel + "; focusedBackground: " + button
                    + "; disabledBackground: " + button + "; disabledBorderColor: " + border);
        } else if (root instanceof javax.swing.JTextField tc) {
            tc.putClientProperty("FlatLaf.style", "background: " + field + "; foreground: " + text + "; borderColor: " + control
                    + "; caretColor: " + text);
        } else if (root instanceof javax.swing.text.JTextComponent tc) {
            // text areas and panes have no border colour to style (FlatLaf logged an error for it): colours only
            if (tc.getBackground() == null || tc.getBackground() instanceof javax.swing.plaf.UIResource) {
                tc.setBackground(p.field());
            }
            if (tc.getForeground() == null || tc.getForeground() instanceof javax.swing.plaf.UIResource) {
                tc.setForeground(p.text());
            }
        } else if (root instanceof javax.swing.JComboBox<?> cb) {
            cb.putClientProperty("FlatLaf.style", "background: " + field + "; foreground: " + text + "; buttonBackground: "
                    + field + "; buttonArrowColor: " + dim + "; borderColor: " + control + "; popupBackground: " + menu);
            // (no selection colours: FlatLaf's combo box has none to style and logged an error for them)
        } else if (root instanceof javax.swing.JLabel l) {
            if (l.getForeground() == null || l.getForeground() instanceof javax.swing.plaf.UIResource) {
                l.setForeground(p.text());
            }
            l.putClientProperty("FlatLaf.style", "disabledForeground: " + dim);
        } else if (root instanceof javax.swing.JPanel jp) {
            if (jp.getBackground() == null || jp.getBackground() instanceof javax.swing.plaf.UIResource) {
                jp.setBackground(p.bg());
            }
        }
        if (root instanceof java.awt.Container k) {
            for (java.awt.Component c : k.getComponents()) {
                apply(c);
            }
        }
    }

    /** A menu shown in the theme's colours (menus are made when asked for, so they are coloured then). */
    static void show(javax.swing.JPopupMenu m, java.awt.Component at, int x, int y) {
        DeckPalette p = DeckPalette.p();
        // a menu's own lighter ground and a clear border: over a table of the same colour it showed no edge on Windows
        m.putClientProperty("FlatLaf.style", "background: " + Theme.hex(Theme.MENU) + "; borderColor: "
                + Theme.hex(Theme.CONTROL_BORDER));
        colour(m, p);
        m.show(at, x, y);
    }

    private static void colour(java.awt.Container c, DeckPalette p) {
        java.awt.Component[] parts = c instanceof javax.swing.JMenu menu ? menu.getMenuComponents() : c.getComponents();
        for (java.awt.Component k : parts) {
            if (k instanceof javax.swing.JMenuItem it) {
                it.putClientProperty("FlatLaf.style", "background: " + Theme.hex(Theme.MENU) + "; foreground: "
                        + DeckPalette.hex(p.text()) + "; selectionBackground: " + DeckPalette.hex(p.selection())
                        + "; selectionForeground: " + DeckPalette.hex(p.text()));
                if (it instanceof javax.swing.JMenu sub) {
                    sub.getPopupMenu().putClientProperty("FlatLaf.style", "background: " + Theme.hex(Theme.MENU)
                            + "; borderColor: " + Theme.hex(Theme.CONTROL_BORDER));
                    colour(sub, p);
                }
            }
        }
    }

    /** A start or stop button big enough to hit: ▶ or ■ with the word. */
    static JButton bigButton() {
        JButton b = new JButton();
        b.setFocusable(false);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13f));
        b.putClientProperty("JComponent.minimumHeight", 28); // as wide as its words, never cut short («Sto…»)
        b.setMargin(new java.awt.Insets(2, 10, 2, 10));
        return b;
    }
}
