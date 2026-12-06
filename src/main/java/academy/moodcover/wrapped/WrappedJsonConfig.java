package academy.moodcover.wrapped;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.jspecify.annotations.Nullable;

@JsonIgnoreProperties(ignoreUnknown = true)
public record WrappedJsonConfig(
        @Nullable Integer width,
        @Nullable Integer height,
        @Nullable Integer threads,
        @Nullable Long seed,
        @Nullable String output,
        @Nullable String shape,
        @Nullable String gradient,
        @Nullable Double grain,
        @Nullable Double glow,
        @Nullable Double softness,
        @Nullable Double warp,
        @Nullable Double dispersion,
        @Nullable Double vignette,
        @Nullable Double intensity) {

    public static WrappedJsonConfig empty() {
        return new WrappedJsonConfig(
                null, null, null, null, null, null, null, null, null, null, null, null, null, null);
    }
}
