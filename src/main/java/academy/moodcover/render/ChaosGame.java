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
        PointAndColor state = new PointAndColor(randomStart(random), Rgb.random(random));

        for (int step = -WARM_UP_STEPS; step < iterationCount; step++) {
            state = playStep(random, target, step, state);
        }
    }

    private PointAndColor playStep(RandomGenerator random, Histogram target, int step, PointAndColor state) {
        Transform transform = picker.pick(random);
        Point point = transform.apply(state.point());
        Rgb color = state.color().blend(transform.color());

        if (!point.isFinite()) {
            return new PointAndColor(randomStart(random), color);
        }
        if (step >= 0) {
            int index = viewport.indexOf(point);
            if (index >= 0) {
                target.add(index, color);
            }
        }
        return new PointAndColor(point, color);
    }

    private record PointAndColor(Point point, Rgb color) {}

    private static Point randomStart(RandomGenerator random) {
        return new Point(random.nextDouble(-1.0, 1.0), random.nextDouble(-1.0, 1.0));
    }
}
