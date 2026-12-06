package academy.moodcover.wrapped;

import academy.moodcover.config.WrappedGradient;
import academy.moodcover.config.WrappedLayout;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;

public record WrappedConfig(int width, int height, int threads, long seed, Path output, WrappedLook look) {

    public static final int DEFAULT_WIDTH = 1080;
    public static final int DEFAULT_HEIGHT = 1920;
    public static final int DEFAULT_THREADS = 1;
    public static final long DEFAULT_SEED = 5L;
    public static final Path DEFAULT_OUTPUT = Path.of("wrapped.png");

    public WrappedConfig {
        requirePositive(width, "width");
        requirePositive(height, "height");
        requirePositive(threads, "threads");
        Objects.requireNonNull(output, "output");
        if (!output.toString().toLowerCase(Locale.ROOT).endsWith(".png")) {
            throw new IllegalArgumentException("output must end with .png: " + output);
        }
        Objects.requireNonNull(look, "look");
    }

    public static WrappedConfig defaults() {
        return new WrappedConfig(
                DEFAULT_WIDTH, DEFAULT_HEIGHT, DEFAULT_THREADS, DEFAULT_SEED, DEFAULT_OUTPUT, WrappedLook.DEFAULT);
    }

    public WrappedLayout effectiveLayout() {
        return look.layout().resolve(seed);
    }

    public WrappedGradient effectiveGradient() {
        return look.gradient().resolve(seed);
    }

    private static void requirePositive(int value, String name) {
        if (value <= 0) {
            throw new IllegalArgumentException(name + " must be positive: " + value);
        }
    }
}
