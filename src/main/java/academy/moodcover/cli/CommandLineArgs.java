package academy.moodcover.cli;

import academy.moodcover.config.AffineParser;
import academy.moodcover.config.AppConfig;
import academy.moodcover.config.CliOverrides;
import academy.moodcover.config.ConfigLoader;
import academy.moodcover.config.ConfigResolver;
import academy.moodcover.config.FunctionSpecParser;
import academy.moodcover.config.JsonConfig;
import academy.moodcover.render.RenderConfig;
import academy.moodcover.render.Renderer;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.SplittableRandom;
import java.util.concurrent.Callable;
import javax.imageio.ImageIO;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.ExitCode;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Spec;

@Command(name = "mood-cover", mixinStandardHelpOptions = true, version = "1.0.0")
public final class CommandLineArgs implements Callable<Integer> {

    private static final Logger LOG = LoggerFactory.getLogger(CommandLineArgs.class);

    @Spec
    private @Nullable CommandSpec spec;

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

    @Option(names = "--width", description = "Ширина изображения в пикселях")
    private @Nullable Integer width;

    @Option(names = "--height", description = "Высота изображения в пикселях")
    private @Nullable Integer height;

    @Option(names = "--iterations", description = "Число шагов каждой траектории")
    private @Nullable Integer iterations;

    @Option(names = "--samples", description = "Число независимых траекторий")
    private @Nullable Integer samples;

    @Option(names = "--threads", description = "Число потоков рендеринга")
    private @Nullable Integer threads;

    @Option(names = "--seed", description = "Seed для воспроизводимой генерации")
    private @Nullable Long seed;

    @Option(names = "--output", description = "Путь к PNG-файлу")
    private @Nullable Path output;

    @Override
    public Integer call() {
        try {
            AppConfig appConfig = resolveConfig();
            SplittableRandom random = new SplittableRandom(appConfig.seed());
            RenderConfig renderConfig = appConfig.toRenderConfig(random);

            BufferedImage image = new Renderer().render(renderConfig, random);
            save(image, renderConfig.output());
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

    private AppConfig resolveConfig() {
        CliOverrides cli = new CliOverrides(
                width,
                height,
                iterations,
                samples,
                threads,
                seed,
                output,
                preset,
                palette,
                functions == null ? null : FunctionSpecParser.parse(functions),
                affineParams == null ? null : AffineParser.parse(affineParams));
        JsonConfig json = config == null ? JsonConfig.empty() : ConfigLoader.load(config);
        return ConfigResolver.resolve(cli, json);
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

    private void save(BufferedImage image, Path output) throws IOException {
        Path parent = output.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        if (!ImageIO.write(image, "png", output.toFile())) {
            throw new IOException("No PNG writer available");
        }
    }

    private ParameterException usageError(String message) {
        if (spec == null) {
            return new ParameterException(new CommandLine(this), message);
        }
        return new ParameterException(spec.commandLine(), message);
    }
}
