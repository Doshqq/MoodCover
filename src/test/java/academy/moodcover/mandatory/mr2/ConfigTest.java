package academy.moodcover.mandatory.mr2;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.support.CliRunner;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@DisplayName("MR2. Конфигурация")
class ConfigTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @ParameterizedTest(name = "{0} = 0 отклоняется")
    @MethodSource("nonPositiveOptions")
    @DisplayName("Значение <= 0 для \"{0}\" отклоняется")
    void nonPositiveNumbersAreRejected(String option) {
        var result = CliRunner.run(option, "0", "--output", "result.png");

        assertThat(result.exitCode()).isNotZero();
        assertThat(result.stderr()).contains(option.substring(2));
    }

    private static Stream<Arguments> nonPositiveOptions() {
        return Stream.of(
                Arguments.of("--width"),
                Arguments.of("--height"),
                Arguments.of("--iterations"),
                Arguments.of("--threads"));
    }

    @Test
    @DisplayName("Пустой список трансформаций отклоняется")
    void emptyFunctionListIsRejected() {
        var result = CliRunner.run(
                "--functions=",
                "--width",
                "8",
                "--height",
                "8",
                "--iterations",
                "5",
                "--samples",
                "2",
                "--seed",
                "1",
                "--output",
                "result.png");

        assertThat(result.exitCode()).isNotZero();
        assertThat(result.stderr()).contains("functions must not be empty");
    }

    @Test
    @DisplayName("Неизвестная трансформация отклоняется с понятным сообщением")
    void unknownFunctionIsRejected() {
        var result = CliRunner.run(
                "--functions", "spiral:1.0",
                "--width", "8",
                "--height", "8",
                "--iterations", "5",
                "--samples", "2",
                "--seed", "1",
                "--output", "result.png");

        assertThat(result.exitCode()).isNotZero();
        assertThat(result.stderr()).contains("unknown transformation: spiral");
    }

    @Test
    @DisplayName("Файл вывода без расширения .png отклоняется")
    void outputWithoutPngExtensionIsRejected() {
        var result = CliRunner.run(
                "--width", "8",
                "--height", "8",
                "--iterations", "5",
                "--samples", "2",
                "--seed", "1",
                "--output", "result.txt");

        assertThat(result.exitCode()).isNotZero();
        assertThat(result.stderr()).contains(".png");
    }

    @Test
    @DisplayName("Параметры читаются из JSON-конфига")
    void parametersAreReadFromJson(@TempDir Path tempDir) {
        Path config = tempDir.resolve("config.json");
        writeJsonObject(
                config,
                Map.ofEntries(
                        Map.entry("width", 8),
                        Map.entry("height", 8),
                        Map.entry("iterations", 5),
                        Map.entry("samples", 2),
                        Map.entry("threads", 1),
                        Map.entry("seed", 7),
                        Map.entry("output", "result.png"),
                        Map.entry("preset", "chill"),
                        Map.entry("palette", "warm"),
                        Map.entry("functions", List.of(Map.<String, Object>of("name", "linear", "weight", 1.0))),
                        Map.entry(
                                "affineParams",
                                List.of(Map.of("a", 0.5, "b", 0.0, "c", 0.0, "d", 0.0, "e", 0.5, "f", 0.0)))));

        var result = CliRunner.run(tempDir, null, "--config", config.toString());

        assertThat(result.exitCode()).as("%s", result).isZero();
        assertThat(tempDir.resolve("result.png")).exists();
        assertThat(result.stdout())
                .contains("seed=7")
                .contains("threads=1")
                .contains("preset=chill")
                .contains("palette=warm");
    }

    @Test
    @DisplayName("Невалидный JSON отклоняется")
    void invalidJsonIsRejected(@TempDir Path tempDir) {
        Path config = tempDir.resolve("broken.json");
        writeJson(config, "{ \"width\": ");

        var result = CliRunner.run(tempDir, null, "--config", config.toString());

        assertThat(result.exitCode()).isNotZero();
        assertThat(result.stderr()).contains("JSON config");
    }

    @Test
    @DisplayName("Пропущенные в конфиге поля заполняются значениями по умолчанию")
    void defaultsFillTheGaps(@TempDir Path tempDir) {
        Path config = tempDir.resolve("partial.json");
        writeJsonObject(
                config,
                Map.of(
                        "width", 8,
                        "height", 8,
                        "iterations", 5,
                        "samples", 2,
                        "output", "result.png"));

        var result = CliRunner.run(tempDir, null, "--config", config.toString());

        assertThat(result.exitCode()).as("%s", result).isZero();
        assertThat(tempDir.resolve("result.png")).exists();
        assertThat(result.stdout())
                .contains("seed=5")
                .contains("threads=1")
                .contains("preset=chill")
                .contains("palette=warm")
                .contains("functions=4");
    }

    @Test
    @DisplayName("CLI важнее конфига: JSON threads=2 плюс --threads 4 дают 4")
    void cliOverridesJson(@TempDir Path tempDir) {
        Path config = tempDir.resolve("override.json");
        writeJsonObject(
                config,
                Map.of(
                        "width", 8,
                        "height", 8,
                        "iterations", 5,
                        "samples", 2,
                        "threads", 2,
                        "seed", 3,
                        "output", "result.png",
                        "functions", List.of(Map.<String, Object>of("name", "linear", "weight", 1.0)),
                        "affineParams", List.of(Map.of("a", 0.5, "b", 0.0, "c", 0.0, "d", 0.0, "e", 0.5, "f", 0.0))));

        var result = CliRunner.run(tempDir, null, "--config", config.toString(), "--threads", "4");

        assertThat(result.exitCode()).as("%s", result).isZero();
        assertThat(result.stdout()).contains("threads=4").contains("seed=3");
    }

    @Test
    @DisplayName("Пресет и палитра применяются из CLI")
    void presetAndPaletteOverrideDefaults() {
        var result = CliRunner.run(
                "--preset", "energy",
                "--palette", "mono",
                "--width", "8",
                "--height", "8",
                "--iterations", "5",
                "--samples", "2",
                "--seed", "1",
                "--output", "result.png");

        assertThat(result.exitCode()).as("%s", result).isZero();
        assertThat(result.stdout()).contains("preset=energy").contains("palette=mono");
    }

    private static void writeJsonObject(Path path, Object value) {
        try {
            MAPPER.writeValue(path.toFile(), value);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось записать " + path, e);
        }
    }

    private static void writeJson(Path path, String content) {
        try {
            Files.writeString(path, content);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось записать " + path, e);
        }
    }
}
