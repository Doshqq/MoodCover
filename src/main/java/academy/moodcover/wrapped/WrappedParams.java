package academy.moodcover.wrapped;

@SuppressWarnings("checkstyle:MagicNumber")
public record WrappedParams(
        double grain, double glow, double softness, double warp, double dispersion, double vignette, double intensity) {

    public static final WrappedParams DEFAULT = new WrappedParams(0.235, 1.25, 1.15, 0.15, 0.22, 0.40, 1.25);

    public WrappedParams {
        requireRange(grain, 0.0, 0.25, "grain");
        requireRange(glow, 0.0, 4.0, "glow");
        requireRange(softness, 0.25, 4.0, "softness");
        requireRange(warp, 0.0, 3.0, "warp");
        requireRange(dispersion, 0.0, 3.0, "dispersion");
        requireRange(vignette, 0.0, 1.0, "vignette");
        requireRange(intensity, 0.05, 5.0, "intensity");
    }

    private static void requireRange(double value, double min, double max, String name) {
        if (!Double.isFinite(value) || value < min || value > max) {
            throw new IllegalArgumentException(name + " must be in [" + min + ", " + max + "]: " + value);
        }
    }
}
