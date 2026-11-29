package academy.moodcover.cli;

import academy.moodcover.core.TransformGenerator;
import academy.moodcover.render.RenderConfig;
import academy.moodcover.render.Renderer;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.SplittableRandom;
import java.util.concurrent.Callable;
import java.util.concurrent.ThreadLocalRandom;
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

    private static final int DEFAULT_WIDTH = 1920;
    private static final int DEFAULT_HEIGHT = 1080;
    private static final int DEFAULT_ITERATIONS = 2500;
    private static final int DEFAULT_SAMPLES = 10_000;
    private static final String DEFAULT_OUTPUT = "result.png";

    @Spec
    private @Nullable CommandSpec spec;

    @Option(names = "--width", defaultValue = "1920", description = "Ширина изображения в пикселях")
    private int width = DEFAULT_WIDTH;

    @Option(names = "--height", defaultValue = "1080", description = "Высота изображения в пикселях")
    private int height = DEFAULT_HEIGHT;

    @Option(names = "--iterations", defaultValue = "2500", description = "Число шагов каждой траектории")
    private int iterationCount = DEFAULT_ITERATIONS;

    @Option(names = "--samples", defaultValue = "10000", description = "Число независимых траекторий")
    private int samples = DEFAULT_SAMPLES;

    @Option(names = "--seed", description = "Seed для воспроизводимой генерации")
    private @Nullable Long seed;

    @Option(names = "--output", defaultValue = "result.png", description = "Путь к PNG-файлу")
    private Path output = Path.of(DEFAULT_OUTPUT);

    @Override
    public Integer call() {
        long actualSeed = seed != null ? seed : ThreadLocalRandom.current().nextLong();
        SplittableRandom random = new SplittableRandom(actualSeed);

        RenderConfig config;
        try {
            config = new RenderConfig(
                    width, height, samples, iterationCount, output, TransformGenerator.generate(random));
        } catch (IllegalArgumentException e) {
            String message = e.getMessage();
            throw usageError(message != null ? message : "Invalid render configuration");
        }

        try {
            BufferedImage image = new Renderer().render(config, random);
            save(image, config.output());
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            return ExitCode.SOFTWARE;
        }

        LOG.info("Generated {}", config.output());
        System.out.println("seed=" + actualSeed + " -> " + config.output());
        return ExitCode.OK;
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
