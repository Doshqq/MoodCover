package academy.moodcover.render;

import academy.moodcover.core.Transform;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public record RenderConfig(
        int width, int height, int samples, int iterationCount, Path output, List<Transform> transforms) {

    public RenderConfig {
        requirePositive(width, "width");
        requirePositive(height, "height");
        requirePositive(samples, "samples");
        requirePositive(iterationCount, "iterationCount");
        Objects.requireNonNull(output, "output");
        if (!output.toString().toLowerCase(Locale.ROOT).endsWith(".png")) {
            throw new IllegalArgumentException("output must end with .png: " + output);
        }
        Objects.requireNonNull(transforms, "transforms");
        if (transforms.isEmpty()) {
            throw new IllegalArgumentException("transforms must not be empty");
        }
        transforms = List.copyOf(transforms);
    }

    private static void requirePositive(int value, String name) {
        if (value <= 0) {
            throw new IllegalArgumentException(name + " must be positive: " + value);
        }
    }
}
