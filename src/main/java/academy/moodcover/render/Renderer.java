package academy.moodcover.render;

import java.awt.image.BufferedImage;
import java.util.random.RandomGenerator;

public final class Renderer {

    private final ToneMapper toneMapper = new ToneMapper();

    public BufferedImage render(RenderConfig config, RandomGenerator random) {
        Histogram histogram = new Histogram(config.width(), config.height());
        new ChaosGame(config).play(random, config.samples(), histogram);
        return toneMapper.toImage(histogram);
    }
}
