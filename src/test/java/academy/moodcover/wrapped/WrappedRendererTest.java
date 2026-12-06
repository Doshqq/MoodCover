package academy.moodcover.wrapped;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import academy.moodcover.config.ConfigLoader;
import academy.moodcover.config.WrappedGradient;
import academy.moodcover.config.WrappedLayout;
import academy.moodcover.support.CliRunner;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@DisplayName("Wrapped / wrapped renderer")
class WrappedRendererTest {

    private static final int WIDTH = 96;
    private static final int HEIGHT = 128;
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Каждая форма даёт изображение нужного размера со светом и тёмным фоном")
    void everyShapeProducesLightAndDarkPixels() {
        for (WrappedLayout layout : new WrappedLayout[] {
            WrappedLayout.RIBBONS, WrappedLayout.RINGS, WrappedLayout.PORTAL, WrappedLayout.WAVES
        }) {
            BufferedImage image = new WrappedRenderer().render(config(layout, 42, 1));

            assertThat(image.getWidth()).isEqualTo(WIDTH);
            assertThat(image.getHeight()).isEqualTo(HEIGHT);
            assertThat(countBrightPixels(image))
                    .as("bright pixels for %s", layout)
                    .isGreaterThan(image.getWidth() * 3);
            assertThat(countDarkPixels(image)).as("dark pixels for %s", layout).isGreaterThan(image.getWidth() * 3);
        }
    }

    @Test
    @DisplayName("Одинаковые конфиг и seed дают одинаковый результат")
    void sameSeedProducesSameImage() {
        BufferedImage first = new WrappedRenderer().render(config(WrappedLayout.RIBBONS, 7, 1));
        BufferedImage second = new WrappedRenderer().render(config(WrappedLayout.RIBBONS, 7, 1));

        assertThat(pixels(first)).containsExactly(pixels(second));
    }

    @Test
    @DisplayName("Число потоков не меняет ни одного пикселя")
    void threadCountDoesNotChangePixels() {
        BufferedImage sequential = new WrappedRenderer().render(config(WrappedLayout.RINGS, 13, 1));
        BufferedImage parallel = new WrappedRenderer().render(config(WrappedLayout.RINGS, 13, 4));

        assertThat(pixels(parallel)).containsExactly(pixels(sequential));
    }

    @Test
    @DisplayName("Разный seed даёт разный кадр")
    void differentSeedProducesDifferentImage() {
        BufferedImage first = new WrappedRenderer().render(config(WrappedLayout.RIBBONS, 1, 1));
        BufferedImage second = new WrappedRenderer().render(config(WrappedLayout.RIBBONS, 2, 1));

        assertThat(pixels(first)).isNotEqualTo(pixels(second));
    }

    @Test
    @DisplayName("AUTO выбирает разные семейства для разных seed")
    void autoPicksDifferentLayouts() {
        var layouts = java.util.stream.LongStream.range(0, 8)
                .mapToObj(seed -> WrappedLayout.AUTO.resolve(seed))
                .collect(java.util.stream.Collectors.toSet());

        assertThat(layouts).hasSizeGreaterThan(2);
    }

    @Test
    @DisplayName("Старые имена форм остаются алиасами семейств")
    void oldShapeNamesAreAliases() {
        assertThat(WrappedLayout.fromName("aurora")).isEqualTo(WrappedLayout.RIBBONS);
        assertThat(WrappedLayout.fromName("arch")).isEqualTo(WrappedLayout.PORTAL);
        assertThat(WrappedLayout.fromName("wave")).isEqualTo(WrappedLayout.WAVES);
        assertThat(WrappedLayout.fromName("mixed")).isEqualTo(WrappedLayout.AUTO);
    }

    @Test
    @DisplayName("AUTO выбирает композицию по seed и тоже рендерится")
    void mixedShapeResolvesFromSeed() {
        BufferedImage image = new WrappedRenderer().render(config(WrappedLayout.AUTO, 9, 2));

        assertThat(countBrightPixels(image)).isGreaterThan(image.getWidth() * 3);
    }

    @Test
    @DisplayName("CLI создаёт PNG и печатает сводку wrapped")
    void cliRendersPng() {
        var result = CliRunner.run(
                tempDir,
                null,
                "wrapped",
                "--width",
                String.valueOf(WIDTH),
                "--height",
                String.valueOf(HEIGHT),
                "--seed",
                "7",
                "--threads",
                "2",
                "--composition",
                "rings",
                "--gradient",
                "lime",
                "--output",
                "wrapped.png");

        assertThat(result.exitCode()).as("%s", result).isZero();
        assertThat(tempDir.resolve("wrapped.png")).exists();
        assertThat(result.stdout())
                .contains("seed=7")
                .contains("wrapped: shape=RINGS")
                .contains("gradient=lime")
                .contains("threads=2");
    }

    @Test
    @DisplayName("Палитры читаются как core-to-edge материалы, а ice остаётся холодным")
    void paletteRampsAreColdOrWarmAsNamed() {
        assertThat(WrappedGradient.ICE.sampleChannel(1.0, 2)).isGreaterThan(WrappedGradient.ICE.sampleChannel(1.0, 0));
        assertThat(WrappedGradient.SPECTRAL.sampleChannel(1.0, 0))
                .isGreaterThan(WrappedGradient.SPECTRAL.sampleChannel(1.0, 2));
        assertThat(WrappedGradient.ICE.sampleChannel(0.0, 0)).isGreaterThan(WrappedGradient.ICE.sampleChannel(1.0, 0));
    }

    @Test
    @DisplayName("AUTO-градиент детерминированно выбирается по seed")
    void autoGradientResolvesFromSeed() {
        assertThat(WrappedGradient.AUTO.resolve(7)).isSameAs(WrappedGradient.AUTO.resolve(7));
        assertThat(WrappedGradient.AUTO.resolve(7)).isNotSameAs(WrappedGradient.AUTO);
        assertThat(WrappedGradient.SPECTRAL.resolve(7)).isSameAs(WrappedGradient.SPECTRAL);
        assertThat(WrappedGradient.fromName("auto")).isSameAs(WrappedGradient.AUTO);
    }

    @Test
    @DisplayName("Разорванная дуга заканчивается круглым cap, а не клином")
    void arcHasRoundedCaps() {
        ArcRibbon arc = new ArcRibbon(0.0, 0.0, 0.5, 0.0, Math.PI / 2, 0.05, 1.0, 0.0, 1.0);

        double distanceToEnd = arc.distance(-0.1, 0.55);

        assertThat(distanceToEnd).isCloseTo(Math.hypot(0.1, 0.05), within(1e-9));
    }

    @Test
    @DisplayName("Неизвестная форма отклоняется с понятной ошибкой")
    void unknownShapeIsRejected() {
        var result = CliRunner.run(
                tempDir,
                null,
                "wrapped",
                "--shape",
                "spiral",
                "--width",
                "64",
                "--height",
                "96",
                "--output",
                "wrapped.png");

        assertThat(result.exitCode()).isNotZero();
        assertThat(result.stderr()).contains("unknown wrapped shape: spiral");
    }

    @Test
    @DisplayName("Выход за диапазон параметра отклоняется")
    void outOfRangeParameterIsRejected() {
        var result = CliRunner.run(
                tempDir, null, "wrapped", "--grain", "5", "--width", "64", "--height", "96", "--output", "wrapped.png");

        assertThat(result.exitCode()).isNotZero();
        assertThat(result.stderr()).contains("grain");
    }

    @Test
    @DisplayName("JSON-конфиг читается, а CLI важнее JSON")
    void jsonConfigIsReadAndCliWins() {
        Path config = tempDir.resolve("wrapped.json");
        writeJson(
                config,
                Map.ofEntries(
                        Map.entry("width", WIDTH),
                        Map.entry("height", HEIGHT),
                        Map.entry("seed", 3),
                        Map.entry("threads", 2),
                        Map.entry("shape", "rings"),
                        Map.entry("gradient", "lime"),
                        Map.entry("output", "wrapped.png")));

        var result = CliRunner.run(
                tempDir, null, "wrapped", "--config", config.toString(), "--threads", "4", "--shape", "portal");

        assertThat(result.exitCode()).as("%s", result).isZero();
        assertThat(tempDir.resolve("wrapped.png")).exists();
        assertThat(result.stdout())
                .contains("seed=3")
                .contains("shape=PORTAL")
                .contains("gradient=lime")
                .contains("threads=4");
    }

    @Test
    @DisplayName("Пример config/wrapped.example.json читается и задаёт wrapped-кадр")
    void exampleConfigIsValid() {
        WrappedJsonConfig json = ConfigLoader.load(Path.of("config", "wrapped.example.json"), WrappedJsonConfig.class);

        assertThat(json.width()).isEqualTo(1080);
        assertThat(json.height()).isEqualTo(1920);
        assertThat(json.shape()).isEqualTo("auto");
        assertThat(json.gradient()).isEqualTo("spectral");
    }

    @Test
    @DisplayName("Невалидный JSON wrapped-конфига отклоняется")
    void invalidJsonIsRejected() throws IOException {
        Path config = tempDir.resolve("broken.json");
        Files.writeString(config, "{ \"width\": ");

        var result = CliRunner.run(tempDir, null, "wrapped", "--config", config.toString());

        assertThat(result.exitCode()).isNotZero();
        assertThat(result.stderr()).contains("JSON config");
    }

    private static WrappedConfig config(WrappedLayout layout, long seed, int threads) {
        return new WrappedConfig(
                WIDTH,
                HEIGHT,
                threads,
                seed,
                Path.of("unused.png"),
                new WrappedLook(layout, WrappedGradient.SPECTRAL, WrappedParams.DEFAULT));
    }

    private static int[] pixels(BufferedImage image) {
        return image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
    }

    private static long countBrightPixels(BufferedImage image) {
        long count = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (luminance(image.getRGB(x, y)) > 270) {
                    count++;
                }
            }
        }
        return count;
    }

    private static long countDarkPixels(BufferedImage image) {
        long count = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (luminance(image.getRGB(x, y)) < 45) {
                    count++;
                }
            }
        }
        return count;
    }

    private static int luminance(int rgb) {
        return ((rgb >> 16) & 0xFF) + ((rgb >> 8) & 0xFF) + (rgb & 0xFF);
    }

    private static void writeJson(Path path, Object value) {
        try {
            MAPPER.writeValue(path.toFile(), value);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось записать " + path, e);
        }
    }
}
