package academy.moodcover.render;

import academy.moodcover.core.Point;
import academy.moodcover.core.Rgb;
import academy.moodcover.core.Transform;
import java.util.random.RandomGenerator;

final class ChaosGame {

    private static final int WARM_UP_STEPS = 20;

    private final TransformPicker picker;
    private final Viewport viewport;
    private final int iterationCount;

    ChaosGame(RenderConfig config) {
        this.picker = new TransformPicker(config.transforms());
        this.viewport = new Viewport(config.width(), config.height());
        this.iterationCount = config.iterationCount();
    }

    void play(RandomGenerator random, int samples, Histogram target) {
        for (int i = 0; i < samples; i++) {
            playSample(random, target);
        }
    }

    private void playSample(RandomGenerator random, Histogram target) {
        Point point = randomStart(random);
        Rgb color = Rgb.random(random);

        for (int step = -WARM_UP_STEPS; step < iterationCount; step++) {
            Transform transform = picker.pick(random);
            point = transform.apply(point);
            color = color.blend(transform.color());

            if (!point.isFinite()) {
                point = randomStart(random);
                continue;
            }
            if (step < 0) {
                continue;
            }
            int index = viewport.indexOf(point);
            if (index >= 0) {
                target.add(index, color);
            }
        }
    }

    private static Point randomStart(RandomGenerator random) {
        return new Point(random.nextDouble(-1.0, 1.0), random.nextDouble(-1.0, 1.0));
    }
}
