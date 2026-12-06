package academy.moodcover.wrapped;

import academy.moodcover.config.ConfigLoader;
import academy.moodcover.config.WrappedGradient;
import academy.moodcover.config.WrappedLayout;
import java.nio.file.Path;
import org.jspecify.annotations.Nullable;

public final class WrappedConfigFactory {

    private static final String DEFAULT_LAYOUT = "auto";
    private static final String DEFAULT_GRADIENT = "spectral";

    private WrappedConfigFactory() {}

    public static WrappedConfig resolve(WrappedOverrides cli, @Nullable Path configPath) {
        WrappedJsonConfig json =
                configPath == null ? WrappedJsonConfig.empty() : ConfigLoader.load(configPath, WrappedJsonConfig.class);
        WrappedParams defaults = WrappedParams.DEFAULT;

        WrappedLook look = new WrappedLook(
                WrappedLayout.fromName(text(cli.shape(), json.shape(), DEFAULT_LAYOUT)),
                WrappedGradient.fromName(text(cli.gradient(), json.gradient(), DEFAULT_GRADIENT)),
                new WrappedParams(
                        number(cli.grain(), json.grain(), defaults.grain()),
                        number(cli.glow(), json.glow(), defaults.glow()),
                        number(cli.softness(), json.softness(), defaults.softness()),
                        number(cli.warp(), json.warp(), defaults.warp()),
                        number(cli.dispersion(), json.dispersion(), defaults.dispersion()),
                        number(cli.vignette(), json.vignette(), defaults.vignette()),
                        number(cli.intensity(), json.intensity(), defaults.intensity())));

        return new WrappedConfig(
                integer(cli.width(), json.width(), WrappedConfig.DEFAULT_WIDTH),
                integer(cli.height(), json.height(), WrappedConfig.DEFAULT_HEIGHT),
                integer(cli.threads(), json.threads(), WrappedConfig.DEFAULT_THREADS),
                seed(cli.seed(), json.seed()),
                path(cli.output(), json.output()),
                look);
    }

    private static int integer(@Nullable Integer cli, @Nullable Integer json, int fallback) {
        if (cli != null) {
            return cli;
        }
        return json != null ? json : fallback;
    }

    private static long seed(@Nullable Long cli, @Nullable Long json) {
        if (cli != null) {
            return cli;
        }
        return json != null ? json : WrappedConfig.DEFAULT_SEED;
    }

    private static double number(@Nullable Double cli, @Nullable Double json, double fallback) {
        if (cli != null) {
            return cli;
        }
        return json != null ? json : fallback;
    }

    private static String text(@Nullable String cli, @Nullable String json, String fallback) {
        if (cli != null) {
            return cli;
        }
        return json != null ? json : fallback;
    }

    private static Path path(@Nullable Path cli, @Nullable String json) {
        if (cli != null) {
            return cli;
        }
        return json != null ? Path.of(json) : WrappedConfig.DEFAULT_OUTPUT;
    }
}
