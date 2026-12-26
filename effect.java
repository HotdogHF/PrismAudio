import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayDeque;

public class effect {
    record Trail(Path2D path, Color color, float stroke) {}

    final ArrayDeque<Trail> trails = new ArrayDeque<>();
    float phase = 0f;

    static Color hsb(float h, float s, float b) {
        h %= 1.0f;
        return Color.getHSBColor(h < 0 ? h + 1f : h, clamp01(s), clamp01(b));
    }

    static float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    static void stroke(Graphics2D g2, Path2D p, Color c, int a, float w) {
        g2.setColor(alpha(c, a));
        g2.setStroke(new BasicStroke(w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(p);
    }

    void render(Graphics2D g2, int w, int h, conf c, Path2D path,
                float dyn, float bright, float width) {
        double cx = w / 2.0, cy = h / 2.0, base = Math.min(cx, cy);
        phase += 0.004f + dyn * 0.014f;

        float hue = c.hueBase - bright * c.hueShift;
        var main = hsb(hue, c.sat, 0.82f + dyn * 0.18f);
        var accent = hsb(hue + 0.11f, c.sat * 0.9f, 0.95f);
        var deep = hsb(hue - 0.06f, c.sat * 1.08f, 0.55f);

        float glowR = (float) (base * (0.95 + dyn * 0.35));
        g2.setPaint(new RadialGradientPaint(
                (float) cx, (float) cy, glowR,
                new float[]{0f, 0.45f, 1f},
                new Color[]{alpha(deep, (int) (34 + dyn * 48)),
                            alpha(main, (int) (14 + dyn * 22)),
                            alpha(c.bg, 0)}
        ));
        g2.fillRect(0, 0, w, h);

        double dialR = base * 0.80;
        g2.setStroke(new BasicStroke(0.75f));
        g2.setColor(alpha(main, 26));
        g2.draw(new Ellipse2D.Double(cx - dialR, cy - dialR, dialR * 2, dialR * 2));
        for (int i = 0; i < 72; i++) {
            double ang = i * (2.0 * Math.PI / 72.0) + phase * 0.25;
            boolean major = (i % 6 == 0);
            double r0 = dialR + (major ? -5.0 : -2.0);
            double r1 = dialR + (major ? 4.0 + dyn * 4.0 : 1.5);
            g2.setColor(alpha(major ? accent : main, major ? (int) (55 + dyn * 60) : 22));
            g2.draw(new Line2D.Double(cx + Math.cos(ang) * r0, cy + Math.sin(ang) * r0,
                                      cx + Math.cos(ang) * r1, cy + Math.sin(ang) * r1));
        }

        trails.addLast(new Trail(path, main, 1.6f + dyn * 1.8f));
        while (trails.size() > Math.max(1, c.trails + (int) ((1 - dyn) * 4))) trails.removeFirst();

        int idx = 0, n = trails.size();
        for (var t : trails) {
            float k = (float) (++idx) / n;
            double z = 1.0 + (n - idx) * 0.012;
            if (z > 3.2) continue;
            var old = g2.getTransform();
            g2.translate(cx, cy);
            g2.rotate((n - idx) * 0.018 * (0.4 + width));
            g2.scale(z, z);
            g2.translate(-cx, -cy);
            stroke(g2, t.path, t.color, (int) (k * k * 210), t.stroke);
            g2.setTransform(old);
        }

        if (c.echo) {
            var old = g2.getTransform();
            g2.translate(cx, cy);
            g2.rotate(Math.PI + bright * 1.2);
            double inner = 0.45 + (1 - dyn) * 0.2;
            g2.scale(inner, inner);
            g2.translate(-cx, -cy);
            stroke(g2, path, accent, 115, 1.3f);
            g2.setTransform(old);
        }

        if (dyn > 0.12f) {
            double shift = 1.2 + dyn * 2.8;
            var old = g2.getTransform();
            g2.translate(-shift, 0);
            stroke(g2, path, hsb(hue - 0.08f, 0.95f, 1f), (int) (65 * dyn), 1.4f);
            g2.setTransform(old);
            g2.translate(shift, 0);
            stroke(g2, path, hsb(hue + 0.12f, 0.95f, 1f), (int) (65 * dyn), 1.4f);
            g2.setTransform(old);
        }

        if (c.bloom) {
            stroke(g2, path, deep, 22, 22f);
            stroke(g2, path, main, 42, 11f);
            stroke(g2, path, accent, 95, 4.5f);
        }
        float gx = (float) (Math.cos(phase) * base * 0.6);
        float gy = (float) (Math.sin(phase) * base * 0.6);
        g2.setPaint(new GradientPaint(
                (float) cx - gx, (float) cy - gy, new Color(255, 248, 235, 245),
                (float) cx + gx, (float) cy + gy, alpha(accent, 245)
        ));
        g2.setStroke(new BasicStroke(1.65f + dyn * 0.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(path);

        g2.setStroke(new BasicStroke(1.0f));
        g2.setColor(alpha(accent, 42));
        g2.drawRect(0, 0, w - 1, h - 1);
    }
}

