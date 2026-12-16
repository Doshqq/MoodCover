package academy.moodcover.cli;

import academy.moodcover.benchmark.BenchmarkRunner;
import academy.moodcover.config.AffineParser;
import academy.moodcover.config.AppConfig;
import academy.moodcover.config.CliOverrides;
import academy.moodcover.config.ConfigLoader;
import academy.moodcover.config.ConfigResolver;
import academy.moodcover.config.FunctionSpecParser;
import academy.moodcover.config.JsonConfig;
import academy.moodcover.render.ImageSaver;
import academy.moodcover.render.RenderConfig;
import academy.moodcover.render.Renderer;
import academy.moodcover.wrapped.WrappedConfig;
import academy.moodcover.wrapped.WrappedConfigFactory;
import academy.moodcover.wrapped.WrappedOverrides;
import academy.moodcover.wrapped.WrappedRenderer;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.ExitCode;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(name = "mood-cover", mixinStandardHelpOptions = true, version = "1.0.0")
public final class CommandLineArgs implements Callable<Integer> {

    private static final Logger LOG = LoggerFactory.getLogger(CommandLineArgs.class);
    private static final List<Integer> DEFAULT_BENCHMARK_THREADS = List.of(1, 2, 4, 8);

    @Spec
    private @Nullable CommandSpec spec;

    @Parameters(index = "0", arity = "0..1", description = "Режим: wrapped или benchmark")
    private @Nullable String mode;

    @Option(names = "--config", description = "Путь к JSON-конфигу")
    private @Nullable Path config;

    @Option(names = "--preset", description = "Пресет настроения: chill, energy, focus, party")
    private @Nullable String preset;

    @Option(names = "--palette", description = "Палитра: warm, cold, neon, pastel, mono")
    private @Nullable String palette;

    @Option(names = "--functions", description = "Трансформации вида swirl:1.0,horseshoe:0.8")
    private @Nullable String functions;

    @Option(names = "--affine-params", description = "Аффинные коэффициенты: a,b,c,d,e,f;... для каждой трансформации")
    private @Nullable String affineParams;

    @Option(
            names = {"--shape", "--composition"},
            description = "Композиция (wrapped): auto, ribbons, rings, whispers, portal, waves, blobs")
    private @Nullable String shape;

    @Option(
            names = "--gradient",
            description =
                    "Градиент (wrapped): auto, spectral, sonar, cobalt, violet, ice, aurora, lime, ember, dusk, candy")
    private @Nullable String gradient;

    @Option(names = "--grain", description = "Зерно (wrapped), 0..0.25")
    private @Nullable Double grain;

    @Option(names = "--glow", description = "Сила свечения (wrapped), 0..4")
    private @Nullable Double glow;

    @Option(names = "--softness", description = "Ширина и мягкость полос (wrapped), 0.25..4")
    private @Nullable Double softness;

    @Option(names = "--warp", description = "Искажение поля шумом (wrapped), 0..3")
    private @Nullable Double warp;

    @Option(names = "--dispersion", description = "Хроматическая дисперсия (wrapped), 0..3")
    private @Nullable Double dispersion;

    @Option(names = "--vignette", description = "Затемнение краёв (wrapped), 0..1")
    private @Nullable Double vignette;

    @Option(names = "--intensity", description = "Яркость (wrapped), 0.05..5")
    private @Nullable Double intensity;

    @Option(names = "--width", description = "Ширина изображения в пикселях")
    private @Nullable Integer width;

    @Option(names = "--height", description = "Высота изображения в пикселях")
    private @Nullable Integer height;

    @Option(names = "--iterations", description = "Число шагов каждой траектории")
    private @Nullable Integer iterations;

    @Option(names = "--samples", description = "Число независимых траекторий")
    private @Nullable Integer samples;

    @Option(names = "--threads", description = "Число потоков; в benchmark — список через запятую")
    private @Nullable String threads;

    @Option(names = "--seed", description = "Seed для воспроизводимой генерации")
    private @Nullable Long seed;

    @Option(names = "--output", description = "Путь к PNG-файлу; в benchmark — путь к отчёту")
    private @Nullable Path output;

    @Override
    public Integer call() {
        try {
            if (mode != null && !isBenchmark() && !isWrapped()) {
                throw usageError("unknown mode: " + mode);
            }
            if (isWrapped()) {
                return wrapped();
            }
            if (isBenchmark()) {
                return benchmark();
            }
            AppConfig appConfig = resolveConfig(true);
            SplittableRandom random = new SplittableRandom(appConfig.seed());
            RenderConfig renderConfig = appConfig.toRenderConfig(random);

            BufferedImage image = new Renderer().render(renderConfig, random, appConfig.threads());
            ImageSaver.save(image, renderConfig.output());
            printSummary(appConfig, renderConfig);
            return ExitCode.OK;
        } catch (IllegalArgumentException e) {
            String message = e.getMessage();
            throw usageError(message != null ? message : "Invalid configuration");
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            return ExitCode.SOFTWARE;
        }
    }

    private boolean isBenchmark() {
        return "benchmark".equalsIgnoreCase(mode);
    }

    private boolean isWrapped() {
        return "wrapped".equalsIgnoreCase(mode);
    }

    private Integer wrapped() throws IOException {
        WrappedOverrides overrides = new WrappedOverrides(
                width,
                height,
                parseThreads(threads),
                seed,
                output,
                shape,
                gradient,
                grain,
                glow,
                softness,
                warp,
                dispersion,
                vignette,
                intensity);
        WrappedConfig wrapped = WrappedConfigFactory.resolve(overrides, config);
        BufferedImage image = new WrappedRenderer().render(wrapped);
        ImageSaver.save(image, wrapped.output());
        printWrappedSummary(wrapped);
        return ExitCode.OK;
    }

    private static void printWrappedSummary(WrappedConfig config) {
        System.out.println("seed=" + config.seed() + " -> " + config.output());
        System.out.println("wrapped: shape=" + config.effectiveLayout()
                + ", gradient=" + config.effectiveGradient().key()
                + ", width=" + config.width()
                + ", height=" + config.height()
                + ", threads=" + config.threads()
                + ", grain=" + config.look().params().grain()
                + ", glow=" + config.look().params().glow()
                + ", softness=" + config.look().params().softness()
                + ", warp=" + config.look().params().warp()
                + ", dispersion=" + config.look().params().dispersion()
                + ", vignette=" + config.look().params().vignette()
                + ", intensity=" + config.look().params().intensity());
    }

    private Integer benchmark() throws IOException {
        List<Integer> threadCounts = parseThreadCounts(threads);
        AppConfig appConfig = resolveConfig(false);
        Path reportPath = output == null ? Path.of("benchmark.md") : output;
        new BenchmarkRunner().run(appConfig, threadCounts, reportPath);
        return ExitCode.OK;
    }

    private AppConfig resolveConfig(boolean useRenderOptions) {
        CliOverrides cli = new CliOverrides(
                width,
                height,
                iterations,
                samples,
                useRenderOptions ? parseThreads(threads) : null,
                seed,
                useRenderOptions ? output : null,
                preset,
                palette,
                functions == null ? null : FunctionSpecParser.parse(functions),
                affineParams == null ? null : AffineParser.parse(affineParams));
        JsonConfig json = config == null ? JsonConfig.empty() : ConfigLoader.load(config);
        return ConfigResolver.resolve(cli, json);
    }

    private @Nullable Integer parseThreads(@Nullable String value) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("threads must be an integer: " + value, e);
        }
    }

    private List<Integer> parseThreadCounts(@Nullable String value) {
        if (value == null) {
            return DEFAULT_BENCHMARK_THREADS;
        }
        List<Integer> counts = new ArrayList<>();
        for (String token : value.split(",")) {
            String trimmed = token.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("benchmark threads must be positive integers: " + value);
            }
            int count;
            try {
                count = Integer.parseInt(trimmed);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("benchmark threads must be positive integers: " + value, e);
            }
            if (count <= 0) {
                throw new IllegalArgumentException("benchmark threads must be positive: " + count);
            }
            counts.add(count);
        }
        return List.copyOf(counts);
    }

    private void printSummary(AppConfig appConfig, RenderConfig renderConfig) {
        LOG.info("Generated {}", renderConfig.output());
        System.out.println("seed=" + appConfig.seed() + " -> " + renderConfig.output());
        System.out.println("effective: width=" + renderConfig.width()
                + ", height=" + renderConfig.height()
                + ", iterations=" + renderConfig.iterationCount()
                + ", samples=" + renderConfig.samples()
                + ", threads=" + appConfig.threads()
                + ", preset=" + appConfig.preset().key()
                + ", palette=" + appConfig.palette().key()
                + ", functions=" + appConfig.functions().size());
    }

    private ParameterException usageError(String message) {
        if (spec == null) {
            return new ParameterException(new CommandLine(this), message);
        }
        return new ParameterException(spec.commandLine(), message);
    }
}
