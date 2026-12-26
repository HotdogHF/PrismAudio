import java.awt.Color;
import java.nio.file.*;

public class conf {
    String mode = "auto";
    float gain = 2.6f, smooth = 0.08f, hueBase = 0.52f, hueShift = 0.38f, sat = 0.85f;
    Color bg = new Color(14, 16, 22);
    int size = 520, trails = 8;
    boolean echo = true, bloom = true;

    static Path path() {
        return Path.of(System.getProperty("user.home"), ".config/pa/pa.conf");
    }

    static conf load() {
        var c = new conf();
        try {
            if (!Files.exists(path())) return c;
            for (var raw : Files.readAllLines(path())) {
                var line = raw.trim();
                if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) continue;
                var kv = line.split("=", 2);
                String k = kv[0].trim(), v = kv[1].trim();
                switch (k) {
                    case "mode" -> c.mode = v.toLowerCase();
                    case "gain" -> c.gain = Float.parseFloat(v);
                    case "smooth" -> c.smooth = Float.parseFloat(v);
                    case "hue_base" -> c.hueBase = Float.parseFloat(v);
                    case "hue_shift" -> c.hueShift = Float.parseFloat(v);
                    case "sat" -> c.sat = Math.max(0f, Math.min(1f, Float.parseFloat(v)));
                    case "bg" -> c.bg = Color.decode(v);
                    case "size" -> c.size = Math.max(180, Integer.parseInt(v));
                    case "trails" -> c.trails = Math.max(1, Integer.parseInt(v));
                    case "echo" -> c.echo = Boolean.parseBoolean(v);
                    case "bloom" -> c.bloom = Boolean.parseBoolean(v);
                }
            }
        } catch (Exception ignored) {}
        return c;
    }
}
