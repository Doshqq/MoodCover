package academy.moodcover.render;

import academy.moodcover.core.Transform;
import java.util.List;
import java.util.random.RandomGenerator;

final class TransformPicker {

    private final List<Transform> transforms;
    private final double[] cumulativeWeights;

    TransformPicker(List<Transform> transforms) {
        this.transforms = List.copyOf(transforms);
        this.cumulativeWeights = new double[transforms.size()];
        double sum = 0;
        for (int i = 0; i < cumulativeWeights.length; i++) {
            sum += transforms.get(i).weight();
            cumulativeWeights[i] = sum;
        }
    }

    Transform pick(RandomGenerator random) {
        double target = random.nextDouble() * cumulativeWeights[cumulativeWeights.length - 1];
        for (int i = 0; i < cumulativeWeights.length; i++) {
            if (target < cumulativeWeights[i]) {
                return transforms.get(i);
            }
        }
        return transforms.getLast();
    }
}
