import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.nio.*;
import java.nio.file.*;

public class pa extends JPanel {
    float[] L = new float[512], R = new float[512];
    volatile float energy, bright, width;
    volatile conf cfg = conf.load();
    final effect fx = new effect();

    pa(JFrame frame) {
        setDoubleBuffered(true);
        setBackground(cfg.bg);
        Thread.ofVirtual().start(() -> watch(frame));
        Thread.ofVirtual().start(this::audio);
    }

    void watch(JFrame frame) {
        long last = -1;
        while (true) {
            try {
                var p = conf.path();
                long m = Files.exists(p) ? Files.getLastModifiedTime(p).toMillis() : 0;
                if (m != last) {
                    last = m;
                    var next = conf.load();
                    cfg = next;
                    SwingUtilities.invokeLater(() -> {
                        setBackground(next.bg);
                        if (frame.getWidth() != next.size || frame.getHeight() != next.size)
                            frame.setSize(next.size, next.size);
                    });
                }
                Thread.sleep(500);
            } catch (Exception ignored) {}
        }
    }

    void audio() {
        try {
            var in = new ProcessBuilder("parec", "-d", "@DEFAULT_MONITOR@",
                    "--format=float32le", "--rate=44100", "--channels=2", "--latency-msec=12")
                    .start().getInputStream();
            byte[] buf = new byte[512 * 8];
            float sl = 0, sr = 0, pl = 0;
            while (in.readNBytes(buf, 0, buf.length) == buf.length) {
                var c = cfg;
                var bb = ByteBuffer.wrap(buf).order(ByteOrder.LITTLE_ENDIAN);
                float e = 0, d = 0, mid = 0, side = 0;
                float k = Math.min(0.32f, c.smooth + bright * 0.35f);
                for (int i = 0; i < 512; i++) {
                    float l = (float) Math.tanh(bb.getFloat() * c.gain);
                    float r = (float) Math.tanh(bb.getFloat() * c.gain);
                    e += l * l + r * r;
                    d += Math.abs(l - pl);
                    mid += Math.abs(l + r);
                    side += Math.abs(l - r);
                    pl = l;
                    sl += (l - sl) * k;
                    sr += (r - sr) * k;
                    float mix = 0.25f + k;
                    L[i] = L[i] * (1 - mix) + sl * mix;
                    R[i] = R[i] * (1 - mix) + sr * mix;
                }
                energy = energy * 0.78f + Math.min(1f, (float) Math.sqrt(e / 512) * 3.4f) * 0.22f;
                bright = bright * 0.80f + Math.min(1f, (d / 512) * 9.0f) * 0.20f;
                width = width * 0.86f + Math.min(1f, side / (mid + 1e-4f) * 1.4f) * 0.14f;
                repaint();
            }
        } catch (Exception ignored) {}
    }

    Path2D buildPath(conf c, double cx, double cy, double sc, int petals) {
        var path = new Path2D.Float();
        for (int i = 0; i < 494; i++) {
            double t = i / 494.0, a = 2.0 * Math.PI * t;
            double ring = 0.46 + 0.42 * (L[i] + R[i]);
            double rose = 0.42 + 0.54 * Math.cos(petals * a) * (L[i] - R[i + 18]);
            double x, y;
            switch (c.mode) {
                case "ring" -> { x = cx + Math.cos(a) * sc * ring; y = cy + Math.sin(a) * sc * ring; }
                case "rose" -> { x = cx + Math.cos(a) * sc * rose; y = cy + Math.sin(a) * sc * rose; }
                case "lissajous" -> {
                    x = cx + (L[i] * 0.8 + R[i + 18] * 0.35) * sc * 1.1;
                    y = cy + (R[i + 12] * 0.8 - L[i + 18] * 0.35) * sc * 1.1;
                }
                case "spiral" -> {
                    double sa = t * 6.0 * Math.PI + L[i] * 1.8, sr = sc * (0.10 + 0.72 * t + R[i + 18] * 0.22);
                    x = cx + Math.cos(sa) * sr; y = cy + Math.sin(sa) * sr;
                }
                case "square" -> {
                    double ca = Math.cos(a), sa = Math.sin(a), r = sc * (0.45 + 0.22 * (L[i] + R[i]));
                    x = cx + Math.signum(ca) * Math.pow(Math.abs(ca), 0.5) * r;
                    y = cy + Math.signum(sa) * Math.pow(Math.abs(sa), 0.5) * r;
                }
                default -> {
                    double r = sc * (ring * (1 - width) + rose * width);
                    x = cx + Math.cos(a) * r; y = cy + Math.sin(a) * r;
                }
            }
            if (i == 0) path.moveTo(x, y); else path.lineTo(x, y);
        }
        if (!c.mode.equals("lissajous") && !c.mode.equals("spiral")) path.closePath();
        return path;
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        var c = cfg;
        var g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        float dyn = (float) Math.sqrt(energy);
        double cx = getWidth() / 2.0, cy = getHeight() / 2.0;
        double sc = Math.min(cx, cy) * (0.84 + dyn * 0.34);
        var path = buildPath(c, cx, cy, sc, 3 + (int) (bright * 5));
        fx.render(g2, getWidth(), getHeight(), c, path, dyn, bright, width);
    }

    public static void main(String[] args) {
        var f = new JFrame("pa");
        f.setUndecorated(true);
        f.setDefaultCloseOperation(3);
        var p = new pa(f);
        f.setSize(p.cfg.size, p.cfg.size);
        f.add(p);
        f.setVisible(true);
    }
}

