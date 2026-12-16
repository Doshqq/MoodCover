package academy.moodcover.wrapped;

/**
 * A ribbon that knows on which side of its center line a point lies. The sign makes asymmetric, tube-like shading
 * possible: a highlight shifted to one side, a dark side, a reflected band.
 */
sealed interface SignedRibbon extends Ribbon permits WaveRibbon {

    /** Distance to the center line; negative on one side and positive on the other. */
    double signedDistance(double px, double py);

    /** 0 = matte glowing band, 1 = fully metallic tube profile. */
    double metal();

    /** Position of the specular highlight across the tube. */
    double highlight();

    @Override
    default double distance(double px, double py) {
        return Math.abs(signedDistance(px, py));
    }
}
