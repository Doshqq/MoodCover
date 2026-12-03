package academy.moodcover.config;

import academy.moodcover.core.Affine;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import org.jspecify.annotations.Nullable;

@JsonIgnoreProperties(ignoreUnknown = true)
public record JsonConfig(
        @Nullable Integer width,
        @Nullable Integer height,
        @Nullable Integer iterations,
        @Nullable Integer samples,
        @Nullable Integer threads,
        @Nullable Long seed,
        @Nullable String output,
        @Nullable String preset,
        @Nullable String palette,
        @Nullable List<FunctionSpec> functions,
        @Nullable List<Affine> affineParams) {

    public static JsonConfig empty() {
        return new JsonConfig(null, null, null, null, null, null, null, null, null, null, null);
    }
}
