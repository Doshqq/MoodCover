package academy.moodcover.render;

import java.awt.image.BufferedImage;
import java.util.concurrent.TimeUnit;
import java.util.random.RandomGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Renderer {

    private static final Logger LOG = LoggerFactory.getLogger(Renderer.class);

    private final ToneMapper toneMapper = new ToneMapper();

    public BufferedImage render(RenderConfig config, RandomGenerator random) {
        Histogram histogram = new Histogram(config.width(), config.height());

        long started = System.nanoTime();
        new ChaosGame(config).play(random, config.samples(), histogram);
        long chaosDone = System.nanoTime();
        BufferedImage image = toneMapper.toImage(histogram);
        long finished = System.nanoTime();

        LOG.info(
                "Rendered {}x{} in {} ms (chaos {} ms, tone {} ms)",
                config.width(),
                config.height(),
                TimeUnit.NANOSECONDS.toMillis(finished - started),
                TimeUnit.NANOSECONDS.toMillis(chaosDone - started),
                TimeUnit.NANOSECONDS.toMillis(finished - chaosDone));
        return image;
    }
}
