package academy.moodcover.config;

import academy.moodcover.core.Affine;
import java.nio.file.Path;
import java.util.List;
import org.jspecify.annotations.Nullable;

public record CliOverrides(
        @Nullable Integer width,
        @Nullable Integer height,
        @Nullable Integer iterations,
        @Nullable Integer samples,
        @Nullable Integer threads,
        @Nullable Long seed,
        @Nullable Path output,
        @Nullable String preset,
        @Nullable String palette,
        @Nullable List<FunctionSpec> functions,
        @Nullable List<Affine> affineParams) {}
