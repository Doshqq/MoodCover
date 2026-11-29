package academy.moodcover.core;

import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

public final class TransformGenerator {

    private static final int MIN_TRANSFORMS = 3;
    private static final int MAX_TRANSFORMS = 5;
    private static final double MIN_WEIGHT = 0.1;

    private TransformGenerator() {}

    public static List<Transform> generate(RandomGenerator random) {
        int count = random.nextInt(MIN_TRANSFORMS, MAX_TRANSFORMS + 1);
        Variation[] variations = Variation.values();
        List<Transform> transforms = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            transforms.add(new Transform(
                    random.nextDouble(MIN_WEIGHT, 1.0),
                    Affine.randomContractive(random),
                    variations[random.nextInt(variations.length)],
                    Rgb.random(random)));
        }
        return transforms;
    }
}
