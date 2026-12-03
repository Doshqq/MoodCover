package academy.moodcover.config;

import java.util.ArrayList;
import java.util.List;

public final class FunctionSpecParser {

    private FunctionSpecParser() {}

    public static List<FunctionSpec> parse(String value) {
        if (value.isBlank()) {
            return List.of();
        }
        List<FunctionSpec> result = new ArrayList<>();
        for (String token : value.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                result.add(parseOne(trimmed));
            }
        }
        return List.copyOf(result);
    }

    private static FunctionSpec parseOne(String token) {
        int colon = token.indexOf(':');
        if (colon < 0) {
            return new FunctionSpec(token, null);
        }
        String name = token.substring(0, colon).trim();
        String weightText = token.substring(colon + 1).trim();
        try {
            return new FunctionSpec(name, Double.valueOf(weightText));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("invalid function weight in '" + token + "'", e);
        }
    }
}
