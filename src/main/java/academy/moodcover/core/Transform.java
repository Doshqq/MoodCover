package academy.moodcover.core;

import java.util.Objects;

public record Transform(double weight, Affine affine, Variation variation, Rgb color) {

    public Transform {
        if (!(weight > 0) || !Double.isFinite(weight)) {
            throw new IllegalArgumentException("weight must be positive and finite: " + weight);
        }
        Objects.requireNonNull(affine, "affine");
        Objects.requireNonNull(variation, "variation");
        Objects.requireNonNull(color, "color");
    }

    public Point apply(Point p) {
        return variation.apply(affine.apply(p));
    }
}
