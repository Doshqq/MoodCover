package academy.moodcover.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FunctionSpec(String name, @Nullable Double weight) {

    public FunctionSpec {
        name = Objects.requireNonNull(name, "name").trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("function name must not be blank");
        }
    }

    public double weightOrDefault() {
        return weight != null ? weight : 1.0;
    }
}
