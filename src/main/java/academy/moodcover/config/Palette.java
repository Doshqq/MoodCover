package academy.moodcover.config;

import academy.moodcover.core.Rgb;
import java.util.List;
import java.util.Locale;

public final class Palette {

    public static final Palette WARM = new Palette(
            "warm",
            List.of(
                    new Rgb(1.0, 0.45, 0.15),
                    new Rgb(1.0, 0.75, 0.25),
                    new Rgb(0.95, 0.35, 0.45),
                    new Rgb(0.9, 0.6, 0.2)));

    public static final Palette COLD = new Palette(
            "cold",
            List.of(
                    new Rgb(0.15, 0.45, 1.0),
                    new Rgb(0.25, 0.75, 1.0),
                    new Rgb(0.35, 0.55, 0.95),
                    new Rgb(0.2, 0.6, 0.9)));

    public static final Palette NEON = new Palette(
            "neon",
            List.of(new Rgb(1.0, 0.1, 0.9), new Rgb(0.1, 1.0, 0.6), new Rgb(0.2, 0.4, 1.0), new Rgb(1.0, 0.9, 0.1)));

    public static final Palette PASTEL = new Palette(
            "pastel",
            List.of(
                    new Rgb(1.0, 0.75, 0.8),
                    new Rgb(0.75, 0.9, 1.0),
                    new Rgb(0.8, 1.0, 0.85),
                    new Rgb(1.0, 0.9, 0.75)));

    public static final Palette MONO = new Palette(
            "mono",
            List.of(
                    new Rgb(0.95, 0.95, 0.95),
                    new Rgb(0.75, 0.75, 0.75),
                    new Rgb(0.55, 0.55, 0.55),
                    new Rgb(0.35, 0.35, 0.35)));

    private static final Palette[] VALUES = {WARM, COLD, NEON, PASTEL, MONO};

    private final String key;
    private final List<Rgb> colors;

    private Palette(String key, List<Rgb> colors) {
        this.key = key;
        this.colors = List.copyOf(colors);
    }

    public String key() {
        return key;
    }

    public List<Rgb> colors() {
        return colors;
    }

    public static Palette fromName(String name) {
        String normalized = name.trim().toLowerCase(Locale.ROOT);
        for (Palette palette : VALUES) {
            if (palette.key.equals(normalized)) {
                return palette;
            }
        }
        throw new IllegalArgumentException("unknown palette: " + name);
    }

    @Override
    public String toString() {
        return key;
    }
}
