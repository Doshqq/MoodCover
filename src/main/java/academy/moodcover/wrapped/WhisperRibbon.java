package academy.moodcover.wrapped;

@SuppressWarnings("checkstyle:MagicNumber")
record WhisperRibbon(
        double centerX,
        double centerY,
        double radiusX,
        double radiusY,
        double centerAngle,
        double sigma,
        double halfWidth,
        double peak,
        double asymmetry)
        implements FieldRibbon {

    private static final double TAU = Math.PI * 2.0;
    private static final double END_SHARPNESS = 2.4;
    private static final double MAX_ALONG = 2.3;
    private static final double MAX_ACROSS = 4.0;
    private static final double LENS_MIN = 0.50;
    private static final double LENS_FALLOFF = 0.85;
    private static final double CORE_IN = 0.30;
    private static final double CORE_OUT = 1.05;
    private static final double CORE_WEIGHT = 0.58;
    private static final double TAIL_WIDTH = 2.1;
    private static final double HOLLOW_IN = 0.30;
    private static final double HOLLOW_OUT = 0.80;

    @Override
    public double height(double px, double py, double widthScale) {
        double nx = (px - centerX) / radiusX;
        double ny = (py - centerY) / radiusY;
        double r = Math.hypot(nx, ny);
        if (r < 1e-9) {
            return 0.0;
        }

        double along = Math.abs(wrapSigned(Math.atan2(ny, nx) - centerAngle)) / sigma;
        if (along > MAX_ALONG) {
            return 0.0;
        }
        double gradient = Math.hypot(nx / radiusX, ny / radiusY) / r;
        double distance = (r - 1.0) / gradient;
        double hollow = smoothstep(HOLLOW_IN, HOLLOW_OUT, r);
        if (hollow <= 0.0) {
            return 0.0;
        }

        double crest = Math.exp(-Math.pow(along, END_SHARPNESS));
        double lens = LENS_MIN + (1.0 - LENS_MIN) * Math.exp(-along * along * LENS_FALLOFF);
        double width = halfWidth * widthScale * lens;
        double x = distance / width;
        if (Math.abs(x) > MAX_ACROSS) {
            return 0.0;
        }

        double a = x >= 0.0 ? x / (1.0 + asymmetry) : -x / (1.0 - asymmetry);
        double plateau = 1.0 - smoothstep(CORE_IN, CORE_OUT, a);
        double rim = Math.exp(-(a / TAIL_WIDTH) * (a / TAIL_WIDTH));
        return peak * crest * hollow * (CORE_WEIGHT * plateau + (1.0 - CORE_WEIGHT) * rim);
    }

    private static double wrapSigned(double angle) {
        double wrapped = (angle + Math.PI) % TAU;
        return (wrapped < 0.0 ? wrapped + TAU : wrapped) - Math.PI;
    }

    private static double smoothstep(double edge0, double edge1, double value) {
        double t = Math.clamp((value - edge0) / (edge1 - edge0), 0.0, 1.0);
        return t * t * (3.0 - 2.0 * t);
    }
}
