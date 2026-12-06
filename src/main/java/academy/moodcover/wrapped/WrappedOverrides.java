package academy.moodcover.wrapped;

import java.nio.file.Path;
import org.jspecify.annotations.Nullable;

public record WrappedOverrides(
        @Nullable Integer width,
        @Nullable Integer height,
        @Nullable Integer threads,
        @Nullable Long seed,
        @Nullable Path output,
        @Nullable String shape,
        @Nullable String gradient,
        @Nullable Double grain,
        @Nullable Double glow,
        @Nullable Double softness,
        @Nullable Double warp,
        @Nullable Double dispersion,
        @Nullable Double vignette,
        @Nullable Double intensity) {}
