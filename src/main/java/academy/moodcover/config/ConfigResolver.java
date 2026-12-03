package academy.moodcover.config;

import academy.moodcover.core.Affine;
import java.nio.file.Path;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class ConfigResolver {

    private static final int DEFAULT_THREADS = 1;
    private static final long DEFAULT_SEED = 5L;
    private static final Path DEFAULT_OUTPUT = Path.of("result.png");
    private static final Preset DEFAULT_PRESET = Preset.CHILL;

    private ConfigResolver() {}

    public static AppConfig resolve(CliOverrides cli, JsonConfig json) {
        Preset preset = preset(cli.preset(), json.preset());
        Palette palette = palette(cli.palette(), json.palette(), preset);
        List<FunctionSpec> functions = functions(cli.functions(), json.functions(), preset);
        List<Affine> affineParams = affineParams(cli.affineParams(), json.affineParams());

        return new AppConfig(
                integer(cli.width(), json.width(), preset.width()),
                integer(cli.height(), json.height(), preset.height()),
                integer(cli.iterations(), json.iterations(), preset.iterations()),
                integer(cli.samples(), json.samples(), preset.samples()),
                integer(cli.threads(), json.threads(), DEFAULT_THREADS),
                seed(cli.seed(), json.seed()),
                output(cli.output(), json.output()),
                preset,
                palette,
                functions,
                affineParams);
    }

    private static Preset preset(@Nullable String cli, @Nullable String json) {
        if (cli != null) {
            return Preset.fromName(cli);
        }
        if (json != null) {
            return Preset.fromName(json);
        }
        return DEFAULT_PRESET;
    }

    private static Palette palette(@Nullable String cli, @Nullable String json, Preset preset) {
        if (cli != null) {
            return Palette.fromName(cli);
        }
        if (json != null) {
            return Palette.fromName(json);
        }
        return preset.palette();
    }

    private static List<FunctionSpec> functions(
            @Nullable List<FunctionSpec> cli, @Nullable List<FunctionSpec> json, Preset preset) {
        if (cli != null) {
            return cli;
        }
        if (json != null) {
            return json;
        }
        return preset.functions();
    }

    private static List<Affine> affineParams(@Nullable List<Affine> cli, @Nullable List<Affine> json) {
        if (cli != null) {
            return cli;
        }
        if (json != null) {
            return json;
        }
        return List.of();
    }

    private static int integer(@Nullable Integer cli, @Nullable Integer json, int fallback) {
        if (cli != null) {
            return cli;
        }
        if (json != null) {
            return json;
        }
        return fallback;
    }

    private static long seed(@Nullable Long cli, @Nullable Long json) {
        if (cli != null) {
            return cli;
        }
        if (json != null) {
            return json;
        }
        return DEFAULT_SEED;
    }

    private static Path output(@Nullable Path cli, @Nullable String json) {
        if (cli != null) {
            return cli;
        }
        if (json != null) {
            return Path.of(json);
        }
        return DEFAULT_OUTPUT;
    }
}
