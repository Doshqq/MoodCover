package academy.moodcover.render;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.random.RandomGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Renderer {

    private static final Logger LOG = LoggerFactory.getLogger(Renderer.class);

    private final ToneMapper toneMapper = new ToneMapper();

    public BufferedImage render(RenderConfig config, RandomGenerator random) {
        return render(config, random, 1);
    }

    public BufferedImage render(RenderConfig config, RandomGenerator random, int threads) {
        requirePositive(threads, "threads");
        int workers = Math.min(threads, config.samples());
        if (workers <= 1) {
            return renderSequential(config, random);
        }
        return renderParallel(config, random, workers);
    }

    private BufferedImage renderSequential(RenderConfig config, RandomGenerator random) {
        long started = System.nanoTime();
        Histogram histogram = renderChunk(config, random, config.samples());
        long chaosDone = System.nanoTime();
        BufferedImage image = toneMapper.toImage(histogram);
        long finished = System.nanoTime();
        logRender(config, finished - started, chaosDone - started, finished - chaosDone);
        return image;
    }

    private BufferedImage renderParallel(RenderConfig config, RandomGenerator random, int workers) {
        long started = System.nanoTime();
        Histogram merged = new Histogram(config.width(), config.height());
        List<Future<Histogram>> futures = new ArrayList<>(workers);
        try (ExecutorService executor = Executors.newFixedThreadPool(workers)) {
            for (int i = 0; i < workers; i++) {
                int samples = samplesForWorker(config.samples(), workers, i);
                long seed = random.nextLong();
                futures.add(executor.submit(() -> renderChunk(config, new SplittableRandom(seed), samples)));
            }
            for (Future<Histogram> future : futures) {
                merged.addAll(await(future));
            }
        }
        long chaosDone = System.nanoTime();
        BufferedImage image = toneMapper.toImage(merged);
        long finished = System.nanoTime();
        logRender(config, finished - started, chaosDone - started, finished - chaosDone);
        return image;
    }

    private Histogram renderChunk(RenderConfig config, RandomGenerator random, int samples) {
        Histogram histogram = new Histogram(config.width(), config.height());
        new ChaosGame(config).play(random, samples, histogram);
        return histogram;
    }

    private static int samplesForWorker(int samples, int workers, int index) {
        int base = samples / workers;
        int remainder = samples % workers;
        return base + (index < remainder ? 1 : 0);
    }

    private static Histogram await(Future<Histogram> future) {
        try {
            return future.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Render interrupted", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Render worker failed", e.getCause());
        }
    }

    private void logRender(RenderConfig config, long totalNanos, long chaosNanos, long toneNanos) {
        LOG.info(
                "Rendered {}x{} in {} ms (chaos {} ms, tone {} ms)",
                config.width(),
                config.height(),
                TimeUnit.NANOSECONDS.toMillis(totalNanos),
                TimeUnit.NANOSECONDS.toMillis(chaosNanos),
                TimeUnit.NANOSECONDS.toMillis(toneNanos));
    }

    private static void requirePositive(int value, String name) {
        if (value <= 0) {
            throw new IllegalArgumentException(name + " must be positive: " + value);
        }
    }
}
