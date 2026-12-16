package academy.moodcover.config;

import academy.moodcover.core.Rgb;
import java.util.Locale;
import java.util.SplittableRandom;

/**
 * Cross-section colour ramps for the wrapped renderer.
 *
 * <p>Position {@code 0} is the colour at the centre of a ribbon, position {@code 1} is the colour at its outer edge,
 * just before the light dissolves into the background. The ramps are therefore not cyclic hue wheels: each one reads as
 * a material edge, for example ice is near-white -> pale blue -> cyan -> blue -> deep navy.
 */
@SuppressWarnings("checkstyle:MagicNumber")
public final class WrappedGradient {

    private record Stop(double position, double r, double g, double b) {}

    private final String key;
    private final double[] positions;
    private final double[] red;
    private final double[] green;
    private final double[] blue;

    private WrappedGradient(String key, Stop... stops) {
        this.key = key;
        int size = stops.length;
        this.positions = new double[size];
        this.red = new double[size];
        this.green = new double[size];
        this.blue = new double[size];
        for (int i = 0; i < size; i++) {
            Stop stop = stops[i];
            positions[i] = stop.position();
            red[i] = stop.r();
            green[i] = stop.g();
            blue[i] = stop.b();
        }
        if (size < 2 || positions[0] != 0.0 || positions[size - 1] != 1.0) {
            throw new IllegalArgumentException("gradient " + key + " must start at 0 and end at 1");
        }
    }

    /** Pale blue core -> cyan -> green -> yellow -> orange -> red edge. */
    public static final WrappedGradient SPECTRAL = new WrappedGradient(
            "spectral",
            stop(0.00, 0xBFE9FF),
            stop(0.10, 0x35C8FF),
            stop(0.28, 0x30E0A0),
            stop(0.42, 0x9CE83C),
            stop(0.55, 0xF2E23A),
            stop(0.70, 0xFF8A12),
            stop(0.85, 0xFF3B1F),
            stop(1.00, 0xB3123A));

    /** Pale mint core -> green -> lime -> gold -> orange -> red -> deep violet edge. */
    public static final WrappedGradient AURORA = new WrappedGradient(
            "aurora",
            stop(0.00, 0xD8FFF4),
            stop(0.12, 0x35FFD0),
            stop(0.28, 0x35E37A),
            stop(0.42, 0xC6F24D),
            stop(0.55, 0xFFE066),
            stop(0.70, 0xFF8A3D),
            stop(0.84, 0xFF3D5A),
            stop(1.00, 0x6A1B9A));

    /** Near-white core -> pale lime -> lime -> teal -> blue -> deep navy edge. */
    public static final WrappedGradient LIME = new WrappedGradient(
            "lime",
            stop(0.00, 0xF4FFD9),
            stop(0.18, 0xD6F25A),
            stop(0.35, 0x9CE83C),
            stop(0.52, 0x35E37A),
            stop(0.68, 0x1E9E73),
            stop(0.84, 0x1B4A6B),
            stop(1.00, 0x101A33));

    /** Pale peach core -> gold -> orange -> red -> magenta -> deep maroon edge. */
    public static final WrappedGradient EMBER = new WrappedGradient(
            "ember",
            stop(0.00, 0xFFF0D6),
            stop(0.12, 0xFFC46A),
            stop(0.28, 0xFF8A18),
            stop(0.45, 0xFF3B1F),
            stop(0.62, 0xC2185B),
            stop(0.80, 0x6A1B9A),
            stop(1.00, 0x2A0710));

    /** Pale cyan core -> broad cobalt blue -> green -> lime -> orange -> red/brown edge. */
    public static final WrappedGradient COBALT = new WrappedGradient(
            "cobalt",
            stop(0.00, 0xE8F7FF),
            stop(0.06, 0xB8EFFF),
            stop(0.14, 0x5BC8FF),
            stop(0.26, 0x2E8BFF),
            stop(0.40, 0x1E5BFF),
            stop(0.52, 0x35E37A),
            stop(0.66, 0xC6F24D),
            stop(0.80, 0xFF8A12),
            stop(0.92, 0xC2185B),
            stop(1.00, 0x2A0710));

    /** Near-white core -> pale mint -> lime -> green -> blue-violet -> violet edge. */
    public static final WrappedGradient VIOLET = new WrappedGradient(
            "violet",
            stop(0.00, 0xE8FFFF),
            stop(0.10, 0x9CF2C0),
            stop(0.22, 0xB8E63A),
            stop(0.36, 0x5FBF3A),
            stop(0.50, 0x6A4DFF),
            stop(0.64, 0xB84DFF),
            stop(0.78, 0x6A1B9A),
            stop(1.00, 0x1A0A2E));

    /** Near-white core -> pale blue -> cyan -> blue -> deep navy edge. */
    public static final WrappedGradient ICE = new WrappedGradient(
            "ice",
            stop(0.00, 0xE6FAFF),
            stop(0.10, 0xA8ECFF),
            stop(0.24, 0x55D7FF),
            stop(0.40, 0x2EAEFF),
            stop(0.58, 0x2E6BFF),
            stop(0.76, 0x283B9E),
            stop(1.00, 0x0B1233));

    /** Pale pink core -> rose -> magenta -> purple -> deep purple edge. */
    public static final WrappedGradient DUSK = new WrappedGradient(
            "dusk",
            stop(0.00, 0xFFE8D6),
            stop(0.14, 0xFFB38A),
            stop(0.30, 0xFF6B8A),
            stop(0.46, 0xC23D8F),
            stop(0.62, 0x7A2E8A),
            stop(0.80, 0x4A1B6A),
            stop(1.00, 0x1A0A2E));

    /** Pale pink core -> hot pink -> coral -> orange -> violet -> deep purple edge. */
    public static final WrappedGradient CANDY = new WrappedGradient(
            "candy",
            stop(0.00, 0xFFF0F8),
            stop(0.14, 0xFF9ED8),
            stop(0.30, 0xFF3D9A),
            stop(0.46, 0xFF5C6B),
            stop(0.62, 0xFF9E3D),
            stop(0.80, 0xB84DFF),
            stop(1.00, 0x3A0C4A));

    /** Amber crest -> pale mint -> olive green -> sky -> periwinkle -> violet -> dark. */
    public static final WrappedGradient SONAR = new WrappedGradient(
            "sonar",
            stop(0.00, 0xEECE83),
            stop(0.07, 0xFFBB47),
            stop(0.18, 0x9ECDA4),
            stop(0.32, 0x5C7828),
            stop(0.48, 0x7DADDE),
            stop(0.64, 0x5456D3),
            stop(0.80, 0x383184),
            stop(0.91, 0x24213D),
            stop(1.00, 0x14121F));

    /** Sentinel: the seed picks one concrete ramp for the whole composition. Never sampled directly. */
    public static final WrappedGradient AUTO = new WrappedGradient("auto", stop(0.0, 0x000000), stop(1.0, 0x000000));

    private static final WrappedGradient[] VALUES = {
        SPECTRAL, AURORA, LIME, EMBER, COBALT, VIOLET, ICE, DUSK, CANDY, SONAR
    };
    private static final WrappedGradient[] ALL = {
        AUTO, SPECTRAL, AURORA, LIME, EMBER, COBALT, VIOLET, ICE, DUSK, CANDY, SONAR
    };

    public String key() {
        return key;
    }

    public Rgb sample(double coordinate) {
        return new Rgb(sampleChannel(coordinate, 0), sampleChannel(coordinate, 1), sampleChannel(coordinate, 2));
    }

    /** Samples one channel of the core-to-edge ramp without allocating. */
    public double sampleChannel(double coordinate, int channel) {
        double t = Math.clamp(coordinate, 0.0, 1.0);
        int upper = 1;
        while (upper < positions.length - 1 && positions[upper] < t) {
            upper++;
        }
        int lower = upper - 1;
        double span = positions[upper] - positions[lower];
        double blend = span <= 0.0 ? 0.0 : (t - positions[lower]) / span;
        return switch (channel) {
            case 0 -> lerp(red[lower], red[upper], blend);
            case 1 -> lerp(green[lower], green[upper], blend);
            case 2 -> lerp(blue[lower], blue[upper], blend);
            default -> throw new IllegalArgumentException("channel must be 0, 1 or 2: " + channel);
        };
    }

    /** Resolves {@link #AUTO} to a concrete ramp chosen by the seed; concrete gradients return themselves. */
    public WrappedGradient resolve(long seed) {
        if (this != AUTO) {
            return this;
        }
        return VALUES[new SplittableRandom(seed).nextInt(VALUES.length)];
    }

    public static WrappedGradient fromName(String name) {
        String normalized = name.trim().toLowerCase(Locale.ROOT);
        for (WrappedGradient gradient : ALL) {
            if (gradient.key.equals(normalized)) {
                return gradient;
            }
        }
        throw new IllegalArgumentException("unknown wrapped gradient: " + name);
    }

    private static Stop stop(double position, int rgb) {
        double r = ((rgb >> 16) & 0xFF) / 255.0;
        double g = ((rgb >> 8) & 0xFF) / 255.0;
        double b = (rgb & 0xFF) / 255.0;
        return new Stop(position, toLinear(r), toLinear(g), toLinear(b));
    }

    private static double toLinear(double channel) {
        return channel <= 0.04045 ? channel / 12.92 : Math.pow((channel + 0.055) / 1.055, 2.4);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    @Override
    public String toString() {
        return key;
    }
}
