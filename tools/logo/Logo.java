import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Three original iBot logo drafts, 512 px, drawn from scratch. */
public class Logo {
    static final Color BG1 = new Color(0x0b1220), BG2 = new Color(0x16243a);
    static final Color SKY = new Color(0x38bdf8), BLUE = new Color(0x3a7bd5), WHITE = new Color(0xf1f5f9);

    public static void main(String[] a) throws Exception {
        File out = new File(a[0]);
        ImageIO.write(v1(), "png", new File(out, "logo-1.png"));
        ImageIO.write(v2(), "png", new File(out, "logo-2.png"));
        ImageIO.write(v3(), "png", new File(out, "logo-3.png"));
    }

    static Graphics2D g(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g;
    }

    static void tile(Graphics2D g, int s) {
        RoundRectangle2D r = new RoundRectangle2D.Double(16, 16, s - 32, s - 32, 110, 110);
        g.setPaint(new GradientPaint(0, 0, BG2, s, s, BG1));
        g.fill(r);
        g.setStroke(new BasicStroke(4));
        g.setColor(new Color(0x2a3a55));
        g.draw(r);
    }

    /** 1: a big «i» whose dot is a planet, an orbit ring round it. */
    static BufferedImage v1() {
        int s = 512;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = g(img);
        tile(g, s);
        // stem of the i
        g.setPaint(new GradientPaint(0, 230, WHITE, 0, 420, new Color(0xcbd5e1)));
        g.fill(new RoundRectangle2D.Double(226, 222, 60, 200, 30, 30));
        // the planet (dot)
        g.setPaint(new RadialGradientPaint(new Point2D.Double(240, 140), 70, new float[] {0f, 1f},
                new Color[] {new Color(0x7dd3fc), BLUE}));
        g.fill(new Ellipse2D.Double(206, 108, 100, 100));
        // the orbit ring, tilted, passing behind and in front
        AffineTransform t = g.getTransform();
        g.rotate(Math.toRadians(-22), 256, 158);
        g.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(SKY);
        g.draw(new Arc2D.Double(146, 128, 220, 60, 180, 180, Arc2D.OPEN));
        g.setColor(new Color(0x38bdf8, false));
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        g.draw(new Arc2D.Double(146, 128, 220, 60, 0, 180, Arc2D.OPEN));
        g.setComposite(AlphaComposite.SrcOver);
        g.setTransform(t);
        // a small moon on the ring
        g.setColor(WHITE);
        g.fill(new Ellipse2D.Double(352, 112, 22, 22));
        g.dispose();
        return img;
    }

    /** 2: the word «iBot» under an orbit with a little ship on it. */
    static BufferedImage v2() {
        int s = 512;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = g(img);
        tile(g, s);
        g.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0x2563eb));
        g.draw(new Ellipse2D.Double(76, 120, 360, 270));
        // the ship: an arrowhead on the orbit
        Path2D ship = new Path2D.Double();
        ship.moveTo(0, -22);
        ship.lineTo(16, 18);
        ship.lineTo(0, 9);
        ship.lineTo(-16, 18);
        ship.closePath();
        AffineTransform t = g.getTransform();
        g.translate(394, 170);
        g.rotate(Math.toRadians(52));
        g.setColor(SKY);
        g.fill(ship);
        g.setTransform(t);
        Font f = new Font("SansSerif", Font.BOLD, 132);
        g.setFont(f);
        FontMetrics m = g.getFontMetrics();
        String i = "i", bot = "Bot";
        int w = m.stringWidth(i) + m.stringWidth(bot);
        int x = (s - w) / 2, y = 300;
        g.setColor(SKY);
        g.drawString(i, x, y);
        g.setColor(WHITE);
        g.drawString(bot, x + m.stringWidth(i), y);
        g.dispose();
        return img;
    }

    /** 3: a round badge, «iB» monogram crossed by an orbit, a star. */
    static BufferedImage v3() {
        int s = 512;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = g(img);
        g.setPaint(new RadialGradientPaint(new Point2D.Double(200, 180), 320, new float[] {0f, 1f},
                new Color[] {BG2, BG1}));
        g.fill(new Ellipse2D.Double(20, 20, 472, 472));
        g.setStroke(new BasicStroke(10));
        g.setColor(BLUE);
        g.draw(new Ellipse2D.Double(20, 20, 472, 472));
        g.setFont(new Font("SansSerif", Font.BOLD, 230));
        FontMetrics m = g.getFontMetrics();
        int x = (s - m.stringWidth("iB")) / 2;
        g.setColor(WHITE);
        g.drawString("iB", x, 335);
        AffineTransform t = g.getTransform();
        g.rotate(Math.toRadians(-18), 256, 256);
        g.setStroke(new BasicStroke(9, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(SKY);
        g.draw(new Ellipse2D.Double(60, 205, 392, 110));
        g.setTransform(t);
        // a four-point star
        Path2D star = new Path2D.Double();
        double cx = 396, cy = 128;
        star.moveTo(cx, cy - 30);
        star.quadTo(cx + 5, cy - 5, cx + 30, cy);
        star.quadTo(cx + 5, cy + 5, cx, cy + 30);
        star.quadTo(cx - 5, cy + 5, cx - 30, cy);
        star.quadTo(cx - 5, cy - 5, cx, cy - 30);
        g.setColor(WHITE);
        g.fill(star);
        g.dispose();
        return img;
    }
}
