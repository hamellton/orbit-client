package orbit.app.gui;

import java.awt.AWTEvent;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Taskbar;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * The program's icon and logo (iBot, user's choice 2026-12-04, docs/RENAME-IBOT.md): the green alien head on every window,
 * in the Dock and on the Windows taskbar; the head over «iBot» in the account manager. Drawn by {@code tools/logo/Alien.java}.
 */
public final class AppIcon {

    public static final String NAME = "iBot";
    private static final int[] SIZES = {16, 20, 24, 32, 40, 48, 64, 96, 128, 256, 512};
    private static List<Image> icons;

    private AppIcon() {
    }

    /** The head at every size there is (the window system picks the one it needs). */
    public static synchronized List<Image> icons() {
        if (icons == null) {
            List<Image> out = new ArrayList<>();
            for (int s : SIZES) {
                Image i = read("/orbit/app/icon/icon-" + s + ".png");
                if (i != null) {
                    out.add(i);
                }
            }
            icons = List.copyOf(out);
        }
        return icons;
    }

    /** The head beside «iBot» («i» green), as high as a button: the manager's brand; {@code null} without the icon. */
    public static javax.swing.JLabel brand() {
        // every size a screen's scaling may want (100 % — 24, 150 % — 40 or so, 200 % — 48): drawn sharp, not stretched
        // (live 2026-12-04 on the Windows laptop: a 24 px picture stretched by the scaling looked pixelated)
        List<Image> variants = new ArrayList<>();
        for (int s : new int[] {24, 32, 40, 48, 64, 96}) {
            Image i = read("/orbit/app/icon/icon-" + s + ".png");
            if (i != null) {
                variants.add(i);
            }
        }
        if (variants.isEmpty()) {
            return null;
        }
        Image head = new java.awt.image.BaseMultiResolutionImage(variants.toArray(new Image[0]));
        javax.swing.JLabel l = new javax.swing.JLabel("<html><b><font color='#4ade80'>i</font>Bot</b></html>",
                new ImageIcon(head) {
                    @Override
                    public int getIconWidth() {
                        return 24;
                    }

                    @Override
                    public int getIconHeight() {
                        return 24;
                    }

                    @Override
                    public synchronized void paintIcon(java.awt.Component c, java.awt.Graphics g, int x, int y) {
                        java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                        g2.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                                java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                        g2.drawImage(head, x, y, 24, 24, c);
                        g2.dispose();
                    }
                }, javax.swing.SwingConstants.LEFT);
        l.setFont(l.getFont().deriveFont(java.awt.Font.BOLD, l.getFont().getSize2D() + 3f));
        l.setIconTextGap(6);
        l.setToolTipText(NAME);
        return l;
    }

    /** The iBot head alone, {@code size} pixels, sharp at any screen scale (the brand's pictures); {@code null} none. */
    public static javax.swing.Icon head(int size) {
        List<Image> variants = new ArrayList<>();
        for (int s : new int[] {24, 32, 40, 48, 64, 96, 128}) {
            Image i = read("/orbit/app/icon/icon-" + s + ".png");
            if (i != null) {
                variants.add(i);
            }
        }
        if (variants.isEmpty()) {
            return null;
        }
        Image head = new java.awt.image.BaseMultiResolutionImage(variants.toArray(new Image[0]));
        return new javax.swing.Icon() {
            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }

            @Override
            public void paintIcon(java.awt.Component c, java.awt.Graphics g, int x, int y) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g2.drawImage(head, x, y, size, size, c);
                g2.dispose();
            }
        };
    }

    /** The manager's logo (the head over «iBot»), this many pixels high; {@code null} when it cannot be read. */
    public static ImageIcon logo(int height) {
        Image i = read("/orbit/app/icon/logo.png");
        return i == null ? null : new ImageIcon(i.getScaledInstance(height, height, Image.SCALE_SMOOTH));
    }

    /**
     * Once at start: the Dock / taskbar icon, and the icon on every window when it opens (one listener for all the windows
     * the program makes). Nothing without a screen.
     */
    public static void install() {
        if (GraphicsEnvironment.isHeadless() || icons().isEmpty()) {
            return;
        }
        if (Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
            try {
                Taskbar.getTaskbar().setIconImage(icons().getLast());
            } catch (UnsupportedOperationException | SecurityException e) {
                // the platform keeps its own icon
            }
        }
        Toolkit.getDefaultToolkit().addAWTEventListener(e -> {
            if (e.getID() == WindowEvent.WINDOW_OPENED && e.getSource() instanceof Window w && w.getIconImages().isEmpty()) {
                w.setIconImages(icons());
            }
        }, AWTEvent.WINDOW_EVENT_MASK);
    }

    private static Image read(String path) {
        try (var in = AppIcon.class.getResourceAsStream(path)) {
            return in == null ? null : ImageIO.read(in);
        } catch (java.io.IOException e) {
            return null;
        }
    }
}
