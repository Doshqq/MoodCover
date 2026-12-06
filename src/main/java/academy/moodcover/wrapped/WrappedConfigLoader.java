package academy.moodcover.wrapped;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public final class WrappedConfigLoader {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private WrappedConfigLoader() {}

    public static WrappedJsonConfig load(Path path) {
        Objects.requireNonNull(path, "path");
        try {
            return MAPPER.readValue(Files.readString(path), WrappedJsonConfig.class);
        } catch (IOException e) {
            throw new IllegalArgumentException("cannot read JSON config " + path + ": " + e.getMessage(), e);
        }
    }
}
