package academy.moodcover.benchmark;

import academy.moodcover.config.AppConfig;
import academy.moodcover.render.ImageSaver;
import academy.moodcover.render.RenderConfig;
import academy.moodcover.render.Renderer;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BenchmarkRunner {

    private static final Logger LOG = LoggerFactory.getLogger(BenchmarkRunner.class);

    private final Renderer renderer = new Renderer();

    public void run(AppConfig appConfig, List<Integer> threadCounts, Path reportPath) throws IOException {
        RenderConfig renderConfig = appConfig.toRenderConfig(new SplittableRandom(appConfig.seed()));
        renderer.render(renderConfig, new SplittableRandom(appConfig.seed()), 1);
        List<Result> results = new ArrayList<>(threadCounts.size());
        for (int threads : threadCounts) {
            results.add(renderOnce(appConfig, renderConfig, reportPath, threads));
        }
        writeReport(reportPath, BenchmarkReport.render(appConfig, renderConfig, results));
        LOG.info("Benchmark report written to {}", reportPath);
        System.out.println("benchmark -> " + reportPath);
    }

    private Result renderOnce(AppConfig appConfig, RenderConfig renderConfig, Path reportPath, int threads)
            throws IOException {
        long started = System.nanoTime();
        BufferedImage image = renderer.render(renderConfig, new SplittableRandom(appConfig.seed()), threads);
        long elapsed = System.nanoTime() - started;
        Path png = pngPath(reportPath, threads);
        ImageSaver.save(image, png);
        return new Result(threads, elapsed, png);
    }

    private static Path pngPath(Path reportPath, int threads) {
        String fileName = reportPath.getFileName().toString();
        int dot = fileName.lastIndexOf('.');
        String base = dot > 0 ? fileName.substring(0, dot) : fileName;
        return reportPath.resolveSibling(base + "-threads-" + threads + ".png");
    }

    private static void writeReport(Path reportPath, String report) throws IOException {
        Path parent = reportPath.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(reportPath, report);
    }

    record Result(int threads, long timeNanos, Path png) {}
}
