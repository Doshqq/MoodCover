package academy.moodcover.config;

import java.util.List;
import java.util.Locale;

public final class Preset {

    private static final List<FunctionSpec> CHILL_FUNCTIONS = List.of(
            new FunctionSpec("swirl", 1.0),
            new FunctionSpec("horseshoe", 0.8),
            new FunctionSpec("spherical", 0.6),
            new FunctionSpec("sinusoidal", 0.4));

    private static final List<FunctionSpec> ENERGY_FUNCTIONS = List.of(
            new FunctionSpec("horseshoe", 1.0),
            new FunctionSpec("swirl", 0.9),
            new FunctionSpec("spherical", 0.7),
            new FunctionSpec("sinusoidal", 0.5));

    private static final List<FunctionSpec> FOCUS_FUNCTIONS = List.of(
            new FunctionSpec("spherical", 1.0),
            new FunctionSpec("swirl", 0.8),
            new FunctionSpec("linear", 0.6),
            new FunctionSpec("sinusoidal", 0.4));

    private static final List<FunctionSpec> PARTY_FUNCTIONS = List.of(
            new FunctionSpec("horseshoe", 1.0),
            new FunctionSpec("swirl", 1.0),
            new FunctionSpec("spherical", 0.8),
            new FunctionSpec("sinusoidal", 0.6));

    public static final Preset CHILL = new Preset("chill", 1920, 1080, 2500, 10_000, Palette.WARM, CHILL_FUNCTIONS);
    public static final Preset ENERGY = new Preset("energy", 1600, 900, 4000, 12_000, Palette.NEON, ENERGY_FUNCTIONS);
    public static final Preset FOCUS = new Preset("focus", 1280, 720, 3000, 8_000, Palette.COLD, FOCUS_FUNCTIONS);
    public static final Preset PARTY = new Preset("party", 1920, 1080, 5000, 15_000, Palette.PASTEL, PARTY_FUNCTIONS);

    private static final Preset[] VALUES = {CHILL, ENERGY, FOCUS, PARTY};

    private final String key;
    private final int width;
    private final int height;
    private final int iterations;
    private final int samples;
    private final Palette palette;
    private final List<FunctionSpec> functions;

    private Preset(
            String key,
            int width,
            int height,
            int iterations,
            int samples,
            Palette palette,
            List<FunctionSpec> functions) {
        this.key = key;
        this.width = width;
        this.height = height;
        this.iterations = iterations;
        this.samples = samples;
        this.palette = palette;
        this.functions = List.copyOf(functions);
    }

    public String key() {
        return key;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int iterations() {
        return iterations;
    }

    public int samples() {
        return samples;
    }

    public Palette palette() {
        return palette;
    }

    public List<FunctionSpec> functions() {
        return functions;
    }

    public static Preset fromName(String name) {
        String normalized = name.trim().toLowerCase(Locale.ROOT);
        for (Preset preset : VALUES) {
            if (preset.key.equals(normalized)) {
                return preset;
            }
        }
        throw new IllegalArgumentException("unknown preset: " + name);
    }

    @Override
    public String toString() {
        return key;
    }
}
