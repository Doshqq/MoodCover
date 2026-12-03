package academy.moodcover.config;

import academy.moodcover.core.Affine;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AffineParser {

    private static final Pattern AFFINE_PATTERN = Pattern.compile("^\\s*(?<a>[^,]+),\\s*(?<b>[^,]+),\\s*(?<c>[^,]+),"
            + "\\s*(?<d>[^,]+),\\s*(?<e>[^,]+),\\s*(?<f>[^,]+)\\s*$");

    private AffineParser() {}

    public static List<Affine> parse(String value) {
        if (value.isBlank()) {
            return List.of();
        }
        List<Affine> result = new ArrayList<>();
        for (String group : value.split(";")) {
            String trimmed = group.trim();
            if (!trimmed.isEmpty()) {
                result.add(parseOne(trimmed));
            }
        }
        return List.copyOf(result);
    }

    private static Affine parseOne(String group) {
        Matcher matcher = AFFINE_PATTERN.matcher(group);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("affine-params must contain six numbers per transform: " + group);
        }
        return new Affine(
                coefficient("a", matcher.group("a"), group),
                coefficient("b", matcher.group("b"), group),
                coefficient("c", matcher.group("c"), group),
                coefficient("d", matcher.group("d"), group),
                coefficient("e", matcher.group("e"), group),
                coefficient("f", matcher.group("f"), group));
    }

    private static double coefficient(String name, String text, String group) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("invalid affine-params number '" + name + "' in '" + group + "'", e);
        }
    }
}
