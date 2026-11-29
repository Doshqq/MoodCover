package academy.moodcover.mandatory.mr1;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.data.Offset.offset;

import academy.moodcover.core.Affine;
import academy.moodcover.core.Point;
import academy.moodcover.core.Rgb;
import academy.moodcover.core.Transform;
import academy.moodcover.core.Variation;
import academy.moodcover.render.Renderer;
import academy.moodcover.render.RenderConfig;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.SplittableRandom;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Обязательные тесты: однопоточный рендерер. */
@DisplayName("MR1. Рендерер")
class RendererTest {

    private static final double TOLERANCE = 1e-12;

    @Test
    @DisplayName("Аффинное преобразование считается по формуле на известных числах")
    void affineTransformMatchesFormula() {
        Affine affine = new Affine(1.0, 2.0, 3.0, 4.0, 5.0, 6.0);

        assertPoint(affine.apply(new Point(7.0, 8.0)), 26.0, 74.0);
    }

    @Test
    @DisplayName("Каждая нелинейная трансформация даёт посчитанный вручную результат")
    void everyVariationMatchesExpectedPoint() {
        assertPoint(Variation.LINEAR.apply(new Point(0.5, -0.25)), 0.5, -0.25);
        assertPoint(Variation.SINUSOIDAL.apply(new Point(Math.PI / 2, 0.0)), 1.0, 0.0);
        assertPoint(Variation.SPHERICAL.apply(new Point(3.0, 4.0)), 0.12, 0.16);
        assertPoint(Variation.SWIRL.apply(new Point(Math.sqrt(Math.PI), 0.0)), 0.0, -Math.sqrt(Math.PI));
        assertPoint(Variation.HORSESHOE.apply(new Point(3.0, 4.0)), -1.4, 4.8);
    }

    @Test
    @DisplayName("PNG создаётся, не пуст и совпадает по размеру с конфигом")
    void pngIsCreatedWithConfiguredSize(@TempDir Path tempDir) throws IOException {
        RenderConfig config = config(tempDir.resolve("render.png"), 10, 8, 25, 60);
        BufferedImage image = new Renderer().render(config, new SplittableRandom(7));
        Path output = config.output();

        assertThat(ImageIO.write(image, "png", output.toFile())).isTrue();
        assertThat(Files.exists(output)).isTrue();
        assertThat(Files.size(output)).isGreaterThan(0);

        BufferedImage read = ImageIO.read(output.toFile());
        assertThat(read).isNotNull();
        assertThat(read.getWidth()).isEqualTo(config.width());
        assertThat(read.getHeight()).isEqualTo(config.height());
    }

    @Test
    @DisplayName("Одинаковый конфиг, seed и число потоков дают одинаковый результат")
    void sameInputsProduceSameImage() {
        BufferedImage first = render(42);
        BufferedImage second = render(42);

        assertThat(imagesDiffer(first, second)).isFalse();
    }

    @Test
    @DisplayName("Разный seed даёт разный результат")
    void differentSeedProducesDifferentImage() {
        BufferedImage first = render(1);
        BufferedImage second = render(2);

        assertThat(imagesDiffer(first, second)).isTrue();
    }

    private static BufferedImage render(long seed) {
        return new Renderer().render(renderConfig(), new SplittableRandom(seed));
    }

    private static RenderConfig renderConfig() {
        return config(Path.of("unused.png"), 32, 32, 60, 150);
    }

    private static RenderConfig config(Path output, int width, int height, int samples, int iterationCount) {
        return new RenderConfig(width, height, samples, iterationCount, output, transforms());
    }

    private static List<Transform> transforms() {
        return List.of(
                new Transform(1.0, new Affine(0.5, 0.0, 0.0, 0.0, 0.5, 0.0), Variation.SWIRL, new Rgb(1.0, 0.25, 0.25)),
                new Transform(
                        0.8, new Affine(-0.5, 0.0, 0.0, 0.0, -0.5, 0.0), Variation.HORSESHOE, new Rgb(0.25, 0.5, 1.0)));
    }

    private static void assertPoint(Point actual, double expectedX, double expectedY) {
        assertThat(actual.x()).isCloseTo(expectedX, offset(TOLERANCE));
        assertThat(actual.y()).isCloseTo(expectedY, offset(TOLERANCE));
    }

    private static boolean imagesDiffer(BufferedImage first, BufferedImage second) {
        if (first.getWidth() != second.getWidth() || first.getHeight() != second.getHeight()) {
            return true;
        }
        for (int y = 0; y < first.getHeight(); y++) {
            for (int x = 0; x < first.getWidth(); x++) {
                if (first.getRGB(x, y) != second.getRGB(x, y)) {
                    return true;
                }
            }
        }
        return false;
    }
}
