package academy.moodcover.mandatory.mr3;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.core.Affine;
import academy.moodcover.core.Rgb;
import academy.moodcover.core.Transform;
import academy.moodcover.core.Variation;
import academy.moodcover.render.RenderConfig;
import academy.moodcover.render.Renderer;
import academy.moodcover.support.CliRunner;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.SplittableRandom;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Обязательные тесты: многопоточность и benchmark. */
@DisplayName("MR3. Многопоточность и benchmark")
class MultithreadingTest {

    @TempDir
    Path tempDir;

    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    @DisplayName("Рендер на {0} потоках завершается успешно и даёт непустое изображение")
    void multithreadedRenderProducesNonEmptyImage(int threads) throws IOException {
        var result = CliRunner.run(
                tempDir,
                null,
                "--width",
                "16",
                "--height",
                "16",
                "--iterations",
                "30",
                "--samples",
                "40",
                "--seed",
                "7",
                "--threads",
                String.valueOf(threads),
                "--output",
                "result.png");

        assertThat(result.exitCode()).as("%s", result).isZero();
        Path output = tempDir.resolve("result.png");
        assertThat(output).exists();
        assertThat(Files.size(output)).isGreaterThan(0);
        assertThat(result.stdout()).contains("threads=" + threads);
    }

    @Test
    @DisplayName("Многопоточный рендер не приводит к исключениям конкурентного доступа")
    void noConcurrencyExceptions() {
        RenderConfig config = config(Path.of("unused.png"));

        for (int i = 0; i < 3; i++) {
            BufferedImage image = new Renderer().render(config, new SplittableRandom(11), 4);
            assertThat(image).isNotNull();
        }
    }

    @Test
    @DisplayName("Одинаковые конфиг, seed и число потоков дают одинаковый результат")
    void resultIsReproducibleForFixedThreadCount() {
        RenderConfig config = config(Path.of("unused.png"));

        BufferedImage first = new Renderer().render(config, new SplittableRandom(42), 4);
        BufferedImage second = new Renderer().render(config, new SplittableRandom(42), 4);

        assertThat(imagesDiffer(first, second)).isFalse();
    }

    @Test
    @DisplayName("Benchmark-отчёт содержит строки для 1, 2, 4 и 8 потоков со временем и speedup")
    void benchmarkReportHasAllThreadCounts() throws IOException {
        var result = CliRunner.run(
                tempDir,
                null,
                "benchmark",
                "--width",
                "16",
                "--height",
                "16",
                "--iterations",
                "30",
                "--samples",
                "40",
                "--seed",
                "7",
                "--threads",
                "1,2,4,8",
                "--output",
                "benchmark.md");

        assertThat(result.exitCode()).as("%s", result).isZero();
        Path report = tempDir.resolve("benchmark.md");
        assertThat(report).exists();
        String content = Files.readString(report);
        assertThat(content)
                .contains("| Threads | Time ms | Speedup |")
                .contains("| 1 |")
                .contains("| 2 |")
                .contains("| 4 |")
                .contains("| 8 |")
                .contains("seed: 7")
                .contains("PNG (threads=1)");
    }

    private static RenderConfig config(Path output) {
        return new RenderConfig(16, 16, 80, 120, output, transforms());
    }

    private static List<Transform> transforms() {
        return List.of(
                new Transform(1.0, new Affine(0.5, 0.0, 0.0, 0.0, 0.5, 0.0), Variation.SWIRL, new Rgb(1.0, 0.25, 0.25)),
                new Transform(
                        0.8, new Affine(-0.5, 0.0, 0.0, 0.0, -0.5, 0.0), Variation.HORSESHOE, new Rgb(0.25, 0.5, 1.0)));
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
