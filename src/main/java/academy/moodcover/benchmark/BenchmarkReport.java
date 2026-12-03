package academy.moodcover.benchmark;

import academy.moodcover.config.AppConfig;
import academy.moodcover.render.RenderConfig;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

final class BenchmarkReport {

    private BenchmarkReport() {}

    static String render(AppConfig appConfig, RenderConfig config, List<BenchmarkRunner.Result> results) {
        StringBuilder report = new StringBuilder();
        report.append("# MoodCover benchmark\n\n");
        appendConfig(report, appConfig, config);
        report.append("\n| Threads | Time ms | Speedup |\n");
        report.append("| --- | ---: | ---: |\n");

        BenchmarkRunner.Result baseline = baseline(results);
        for (BenchmarkRunner.Result result : results) {
            report.append("| ")
                    .append(result.threads())
                    .append(" | ")
                    .append(TimeUnit.NANOSECONDS.toMillis(result.timeNanos()))
                    .append(" | ")
                    .append(speedup(baseline, result))
                    .append(" |\n");
        }

        report.append('\n');
        // future: can be refactored to displaying in md instead paths
        for (BenchmarkRunner.Result result : results) {
            report.append("PNG (threads=")
                    .append(result.threads())
                    .append("): ")
                    .append(result.png().toAbsolutePath())
                    .append('\n');
        }
        return report.toString();
    }

    private static void appendConfig(StringBuilder report, AppConfig appConfig, RenderConfig config) {
        report.append("- preset: ").append(appConfig.preset().key()).append('\n');
        report.append("- palette: ").append(appConfig.palette().key()).append('\n');
        report.append("- functions: ").append(appConfig.functions().size()).append('\n');
        report.append("- width: ").append(config.width()).append('\n');
        report.append("- height: ").append(config.height()).append('\n');
        report.append("- iterations: ").append(config.iterationCount()).append('\n');
        report.append("- samples: ").append(config.samples()).append('\n');
        report.append("- seed: ").append(appConfig.seed()).append('\n');
    }

    private static BenchmarkRunner.Result baseline(List<BenchmarkRunner.Result> results) {
        return results.stream()
                .filter(result -> result.threads() == 1)
                .findFirst()
                .orElse(results.getFirst());
    }

    private static String speedup(BenchmarkRunner.Result baseline, BenchmarkRunner.Result result) {
        long baselineNanos = Math.max(1, baseline.timeNanos());
        long resultNanos = Math.max(1, result.timeNanos());
        return String.format(Locale.ROOT, "%.2f", baselineNanos / (double) resultNanos);
    }
}
