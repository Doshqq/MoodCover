package academy.moodcover.config;

import academy.moodcover.core.Affine;
import academy.moodcover.core.Rgb;
import academy.moodcover.core.Transform;
import academy.moodcover.core.Variation;
import academy.moodcover.render.RenderConfig;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.random.RandomGenerator;

public record AppConfig(
        int width,
        int height,
        int iterations,
        int samples,
        int threads,
        long seed,
        Path output,
        Preset preset,
        Palette palette,
        List<FunctionSpec> functions,
        List<Affine> affineParams) {

    public AppConfig {
        requirePositive(width, "width");
        requirePositive(height, "height");
        requirePositive(iterations, "iterations");
        requirePositive(samples, "samples");
        requirePositive(threads, "threads");
        Objects.requireNonNull(output, "output");
        if (!output.toString().toLowerCase(Locale.ROOT).endsWith(".png")) {
            throw new IllegalArgumentException("output must end with .png: " + output);
        }
        Objects.requireNonNull(preset, "preset");
        Objects.requireNonNull(palette, "palette");
        Objects.requireNonNull(functions, "functions");
        functions = List.copyOf(functions);
        if (functions.isEmpty()) {
            throw new IllegalArgumentException("functions must not be empty");
        }
        Objects.requireNonNull(affineParams, "affineParams");
        affineParams = List.copyOf(affineParams);
    }

    public RenderConfig toRenderConfig(RandomGenerator random) {
        List<Transform> transforms = new ArrayList<>(functions.size());
        List<Rgb> colors = palette.colors();
        for (int i = 0; i < functions.size(); i++) {
            FunctionSpec spec = functions.get(i);
            Affine affine = affineParams.isEmpty()
                    ? Affine.randomContractive(random)
                    : affineParams.get(i % affineParams.size());
            transforms.add(new Transform(
                    spec.weightOrDefault(), affine, Variation.fromName(spec.name()), colors.get(i % colors.size())));
        }
        return new RenderConfig(width, height, samples, iterations, output, transforms);
    }

    private static void requirePositive(int value, String name) {
        if (value <= 0) {
            throw new IllegalArgumentException(name + " must be positive: " + value);
        }
    }
}
