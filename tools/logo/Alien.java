import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** iBot logo drafts on the old program's motif (a green alien head), drawn from scratch, 512 px. */
public class Alien {
    static final Color BG1 = new Color(0x0b1220), BG2 = new Color(0x16243a), WHITE = new Color(0xf1f5f9);
    static final Color G1 = new Color(0x86efac), G2 = new Color(0x16a34a), G3 = new Color(0x14532d);

    public static void main(String[] a) throws Exception {
        File out = new File(a[0]);
        if (a.length > 1) { // the program's icons: the head at each size, drawn at that size, and the manager's logo
            for (int size : new int[] {16, 20, 24, 32, 40, 48, 64, 96, 128, 256, 512}) {
                BufferedImage big = head(false);
                BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = g(img);
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g.drawImage(big.getScaledInstance(size, size, Image.SCALE_AREA_AVERAGING), 0, 0, null);
                g.dispose();
                ImageIO.write(img, "png", new File(a[1], "icon-" + size + ".png"));
            }
            ImageIO.write(word(), "png", new File(a[1], "logo.png"));
            return;
        }
        ImageIO.write(head(false), "png", new File(out, "alien-1.png"));
        ImageIO.write(head(true), "png", new File(out, "alien-2.png"));
        ImageIO.write(word(), "png", new File(out, "alien-3.png"));
    }

    static Graphics2D g(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g;
    }

    /** The head: wide round top, narrow chin, two big slanted black eyes with a light glint. */
    static void drawHead(Graphics2D g, double cx, double cy, double size) {
        double w = size, h = size * 1.12;
        Path2D head = new Path2D.Double();
        head.moveTo(cx, cy - h * 0.5);
        head.curveTo(cx + w * 0.62, cy - h * 0.5, cx + w * 0.62, cy + h * 0.05, cx + w * 0.30, cy + h * 0.30);
        head.curveTo(cx + w * 0.14, cy + h * 0.44, cx + w * 0.07, cy + h * 0.5, cx, cy + h * 0.5);
        head.curveTo(cx - w * 0.07, cy + h * 0.5, cx - w * 0.14, cy + h * 0.44, cx - w * 0.30, cy + h * 0.30);
        head.curveTo(cx - w * 0.62, cy + h * 0.05, cx - w * 0.62, cy - h * 0.5, cx, cy - h * 0.5);
        head.closePath();
        g.setPaint(new RadialGradientPaint(new Point2D.Double(cx - w * 0.15, cy - h * 0.25), (float) (w * 0.8),
                new float[] {0f, 0.6f, 1f}, new Color[] {G1, G2, G3}));
        g.fill(head);
        g.setStroke(new BasicStroke((float) (size * 0.02)));
        g.setColor(new Color(0x0f3d22));
        g.draw(head);
        for (int side = -1; side <= 1; side += 2) {
            AffineTransform t = g.getTransform();
            g.translate(cx + side * w * 0.2, cy + h * 0.02);
            g.rotate(Math.toRadians(-side * 30));
            Ellipse2D eye = new Ellipse2D.Double(-w * 0.17, -w * 0.085, w * 0.34, w * 0.17);
            g.setColor(new Color(0x05070a));
            g.fill(eye);
            g.setColor(new Color(255, 255, 255, 170));
            g.fill(new Ellipse2D.Double(-w * 0.07, -w * 0.06, w * 0.07, w * 0.04));
            g.setTransform(t);
        }
    }

    static void tile(Graphics2D g, int s) {
        RoundRectangle2D r = new RoundRectangle2D.Double(16, 16, s - 32, s - 32, 110, 110);
        g.setPaint(new GradientPaint(0, 0, BG2, s, s, BG1));
        g.fill(r);
        g.setStroke(new BasicStroke(4));
        g.setColor(new Color(0x2a3a55));
        g.draw(r);
    }

    /** 1: the head alone on the dark tile; 2: the same with a green glow ring. */
    static BufferedImage head(boolean ring) {
        int s = 512;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = g(img);
        tile(g, s);
        if (ring) {
            g.setPaint(new RadialGradientPaint(new Point2D.Double(256, 256), 230, new float[] {0.55f, 1f},
                    new Color[] {new Color(34, 197, 94, 90), new Color(34, 197, 94, 0)}));
            g.fill(new Ellipse2D.Double(26, 26, 460, 460));
            g.setStroke(new BasicStroke(8));
            g.setColor(new Color(0x22c55e));
            g.draw(new Ellipse2D.Double(70, 70, 372, 372));
        }
        drawHead(g, 256, 262, ring ? 250 : 300);
        g.dispose();
        return img;
    }

    /** 3: the head over the word «iBot». */
    static BufferedImage word() {
        int s = 512;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = g(img);
        tile(g, s);
        drawHead(g, 256, 190, 220);
        g.setFont(new Font("SansSerif", Font.BOLD, 120));
        FontMetrics m = g.getFontMetrics();
        int x = (s - m.stringWidth("iBot")) / 2;
        g.setColor(new Color(0x4ade80));
        g.drawString("i", x, 440);
        g.setColor(WHITE);
        g.drawString("Bot", x + m.stringWidth("i"), 440);
        g.dispose();
        return img;
    }
}
