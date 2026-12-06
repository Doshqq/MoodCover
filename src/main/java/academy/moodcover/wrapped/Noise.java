package academy.moodcover.wrapped;

/**
 * Deterministic two-dimensional gradient noise used by the renderer.
 *
 * <p>The renderer never draws primitives. Every pixel is a pure function of its coordinates and a seed, so the same
 * seed always produces the same light field and rendering is trivially thread-safe: workers write to disjoint rows.
 */
@SuppressWarnings("checkstyle:MagicNumber")
final class Noise {

    private static final int GRADIENT_MASK = 0xFF;
    private static final int GRADIENT_COUNT = 256;
    private static final double TWO_PI = Math.PI * 2.0;
    private static final double INVERSE_GRADIENT_COUNT = 1.0 / GRADIENT_COUNT;
    private static final double FADE_A = 6.0;
    private static final double FADE_B = 15.0;
    private static final double FADE_C = 10.0;
    private static final long HASH_X = 0x9E3779B97F4A7C15L;
    private static final long HASH_Y = 0xC2B2AE3D27D4EB4FL;
    private static final long HASH_MIX_A = 0xFF51AFD7ED558CCDL;
    private static final long HASH_MIX_B = 0xC4CEB9FE1A85EC53L;
    private static final int HASH_SHIFT = 33;
    private static final double FBM_START_AMPLITUDE = 0.5;
    private static final double FBM_START_FREQUENCY = 1.0;
    private static final double FBM_FREQUENCY_GAIN = 2.0;
    private static final double FBM_AMPLITUDE_GAIN = 0.5;

    private static final double[] GRADIENT_X = new double[GRADIENT_COUNT];
    private static final double[] GRADIENT_Y = new double[GRADIENT_COUNT];

    static {
        for (int i = 0; i < GRADIENT_COUNT; i++) {
            double angle = i * INVERSE_GRADIENT_COUNT * TWO_PI;
            GRADIENT_X[i] = Math.cos(angle);
            GRADIENT_Y[i] = Math.sin(angle);
        }
    }

    private final long seed;

    Noise(long seed) {
        this.seed = seed;
    }

    /** Value in roughly {@code [-1, 1]}. */
    double value(double x, double y) {
        int x0 = fastFloor(x);
        int y0 = fastFloor(y);
        double fx = x - x0;
        double fy = y - y0;
        double u = fade(fx);
        double v = fade(fy);

        double n00 = gradientDot(x0, y0, fx, fy);
        double n10 = gradientDot(x0 + 1, y0, fx - 1.0, fy);
        double n01 = gradientDot(x0, y0 + 1, fx, fy - 1.0);
        double n11 = gradientDot(x0 + 1, y0 + 1, fx - 1.0, fy - 1.0);

        double nx0 = lerp(n00, n10, u);
        double nx1 = lerp(n01, n11, u);
        return lerp(nx0, nx1, v) * 2.0;
    }

    /** Fractal Brownian motion in roughly {@code [-1, 1]}. */
    double fbm(double x, double y, int octaves) {
        double sum = 0.0;
        double normalization = 0.0;
        double amplitude = FBM_START_AMPLITUDE;
        double frequency = FBM_START_FREQUENCY;
        for (int octave = 0; octave < octaves; octave++) {
            sum += amplitude * value(x * frequency, y * frequency);
            normalization += amplitude;
            frequency *= FBM_FREQUENCY_GAIN;
            amplitude *= FBM_AMPLITUDE_GAIN;
        }
        return sum / normalization;
    }

    /** Deterministic hash in {@code [0, 1)} for grain and fine detail. */
    static double hash01(int x, int y, long salt) {
        long h = hash(x, y, salt);
        return (h >>> 11) * 0x1.0p-53;
    }

    private double gradientDot(int x, int y, double dx, double dy) {
        long h = hash(x, y, seed);
        int index = (int) (h & GRADIENT_MASK);
        return GRADIENT_X[index] * dx + GRADIENT_Y[index] * dy;
    }

    private static long hash(int x, int y, long salt) {
        long h = salt ^ (x * HASH_X) ^ (y * HASH_Y);
        h ^= h >>> HASH_SHIFT;
        h *= HASH_MIX_A;
        h ^= h >>> HASH_SHIFT;
        h *= HASH_MIX_B;
        h ^= h >>> HASH_SHIFT;
        return h;
    }

    private static int fastFloor(double value) {
        int truncated = (int) value;
        return value < truncated ? truncated - 1 : truncated;
    }

    private static double fade(double t) {
        return t * t * t * (t * (t * FADE_A - FADE_B) + FADE_C);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }
}
