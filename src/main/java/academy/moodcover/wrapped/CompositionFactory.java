package academy.moodcover.wrapped;

import academy.moodcover.config.WrappedLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

/**
 * Generates a composition of related ribbons from a seed.
 *
 * <p>A family only defines the visual grammar (free ribbons, arcs around a focus, a portal, waves); the actual count,
 * position, radius, span, thickness, color phase and echo offsets all come from the seed. The color palette stays the
 * same for the whole picture; the size of a ribbon changes which part of that palette is visible across its
 * cross-section.
 */
@SuppressWarnings("checkstyle:MagicNumber")
final class CompositionFactory {

    private static final double TAU = Math.PI * 2.0;
    private static final int MAX_RIBBONS = 8;
    private static final int MAX_SURFACES = 12;

    private CompositionFactory() {}

    static List<Ribbon> create(WrappedLayout layout, long seed, double aspect) {
        SplittableRandom random =
                new SplittableRandom(seed * 31L + layout.name().hashCode());
        List<Ribbon> ribbons = new ArrayList<>();
        double baseStart = random.nextDouble(0.0, 0.16);

        switch (layout) {
            case RIBBONS -> ribbonsComposition(random, aspect, baseStart, ribbons);
            case RINGS -> ringsComposition(random, aspect, baseStart, ribbons);
            case WHISPERS -> whisperComposition(random, aspect, ribbons);
            case PORTAL -> portalComposition(random, baseStart, ribbons);
            case WAVES -> wavesComposition(random, baseStart, ribbons);
            case BLOBS -> blobsComposition(random, aspect, baseStart, ribbons);
            case AUTO -> throw new IllegalArgumentException("AUTO must be resolved before generating a composition");
        }
        return List.copyOf(ribbons);
    }

    private static void ribbonsComposition(
            SplittableRandom random, double aspect, double baseStart, List<Ribbon> ribbons) {
        int count = random.nextInt(2, 4);
        for (int i = 0; i < count; i++) {
            if (random.nextDouble() < 0.28) {
                addArcFamily(random, aspect, baseStart, ribbons, i == 0);
            } else {
                addWaveFamily(random, baseStart, ribbons, i == 0);
            }
        }
    }

    private static void ringsComposition(
            SplittableRandom random, double aspect, double baseStart, List<Ribbon> ribbons) {
        double centerX = random.nextDouble(-aspect * 0.55, aspect * 0.55);
        double centerY = random.nextDouble(-0.30, 0.30);
        double radius = random.nextDouble(0.18, 0.32);

        int count = random.nextInt(3, 6);
        double gap = random.nextDouble(0.09, 0.16);
        double start = random.nextDouble(0.0, TAU);

        for (int i = 0; i < count && ribbons.size() < MAX_RIBBONS; i++) {
            double ringRadius = radius + i * gap * random.nextDouble(0.82, 1.18);
            double ringStart = start + random.nextDouble(-0.85, 0.85);
            double ringSpan = i == 0 ? TAU : random.nextDouble(0.55, 1.65 * Math.PI);
            double thickness = random.nextDouble(0.032, 0.072) * (i == 0 ? 1.15 : 0.90);
            double intensity = 0.98 * Math.pow(0.84, i);
            double color = colorStart(baseStart, random);
            ribbons.add(new ArcRibbon(
                    centerX + i * 0.007,
                    centerY + i * 0.006,
                    ringRadius,
                    ringStart,
                    ringSpan,
                    thickness,
                    intensity,
                    color,
                    1.0 - color));
        }

        if (random.nextDouble() < 0.55 && ribbons.size() < MAX_RIBBONS) {
            double secondX = (random.nextBoolean() ? 1.0 : -1.0) * random.nextDouble(aspect * 0.70, aspect * 1.70);
            double secondY = random.nextDouble(-0.70, 0.70);
            double secondRadius = random.nextDouble(0.35, 0.90);
            double color = colorStart(baseStart, random);
            ribbons.add(new ArcRibbon(
                    secondX,
                    secondY,
                    secondRadius,
                    random.nextDouble(0.0, TAU),
                    random.nextDouble(0.75, 1.55 * Math.PI),
                    random.nextDouble(0.035, 0.080),
                    random.nextDouble(0.50, 0.78),
                    color,
                    1.0 - color));
        }
    }

    private static void whisperComposition(SplittableRandom random, double aspect, List<Ribbon> ribbons) {
        boolean mirrored = random.nextDouble() < 0.80;
        int count = random.nextInt(3, 6);
        double outer = random.nextDouble(0.40, 0.52);
        double inner = outer * random.nextDouble(0.34, 0.46);
        double stretch = random.nextDouble(0.95, 1.35);
        double sigma = random.nextDouble(0.52, 0.68);
        double tilt = random.nextDouble(-0.10, 0.10);
        double asymmetry = random.nextDouble(0.22, 0.45);
        double centerX = random.nextDouble(-0.05, 0.05) * aspect;
        double centerY = mirrored ? random.nextDouble(-0.04, 0.04) : random.nextDouble(0.05, 0.30);
        double thin = random.nextDouble(0.020, 0.030);
        double thick = random.nextDouble(0.050, 0.066);
        double peakLow = random.nextDouble(0.64, 0.72);
        double peakHigh = random.nextDouble(0.76, 0.88);
        int perStep = mirrored ? 2 : 1;

        for (int i = 0; i < count && ribbons.size() + perStep <= MAX_SURFACES; i++) {
            double k = (double) i / (count - 1);
            double radius = inner + (outer - inner) * k;
            double arc = sigma * (0.72 + 0.50 * k) * random.nextDouble(0.92, 1.08);
            double width = (thin + (thick - thin) * Math.pow(k, 1.3)) * random.nextDouble(0.92, 1.08);
            double peak = peakLow + (peakHigh - peakLow) * Math.pow(k, 0.85);
            double x = centerX + random.nextDouble(-0.004, 0.004);

            ribbons.add(new WhisperRibbon(
                    x, centerY, radius * stretch, radius, -Math.PI / 2.0 + tilt, arc, width, peak, asymmetry));
            if (mirrored) {
                ribbons.add(new WhisperRibbon(
                        x, centerY, radius * stretch, radius, Math.PI / 2.0 - tilt, arc, width, peak, asymmetry));
            }
        }
    }

    private static void portalComposition(SplittableRandom random, double baseStart, List<Ribbon> ribbons) {
        double centerX = random.nextDouble(-0.14, 0.14);
        double centerY = random.nextDouble(0.02, 0.24);
        double portalHalfWidth = random.nextDouble(0.17, 0.26);
        double portalHalfHeight = random.nextDouble(0.40, 0.58);
        int echoes = random.nextInt(1, 3);

        for (int i = 0; i <= echoes && ribbons.size() < MAX_RIBBONS; i++) {
            double halfWidth = portalHalfWidth + i * 0.045;
            double halfHeight = portalHalfHeight + i * 0.05;
            double thickness = random.nextDouble(0.020, 0.042) * (i == 0 ? 1.15 : 0.75);
            double intensity = Math.pow(0.52, i);
            double color = colorStart(baseStart, random);
            ribbons.add(
                    new ArchRibbon(centerX, centerY, halfWidth, halfHeight, thickness, intensity, color, 1.0 - color));
        }

        if (random.nextDouble() < 0.20) {
            addWaveFamily(random, baseStart, ribbons, false);
        }
    }

    private static void wavesComposition(SplittableRandom random, double baseStart, List<Ribbon> ribbons) {
        double sharedSlope = random.nextDouble(-0.42, 0.42);
        boolean mirror = random.nextDouble() < 0.50;
        boolean metallic = random.nextDouble() < 0.55;
        double sharedHighlight = random.nextDouble(-0.30, 0.30);

        double[] bases;
        if (mirror) {
            bases = random.nextBoolean()
                    ? new double[] {random.nextDouble(0.10, 0.22)}
                    : new double[] {random.nextDouble(0.10, 0.20), random.nextDouble(0.28, 0.42)};
        } else {
            int count = random.nextInt(2, 4);
            bases = count == 2
                    ? new double[] {random.nextDouble(-0.36, -0.12), random.nextDouble(0.12, 0.36)}
                    : new double[] {
                        random.nextDouble(-0.36, -0.14), random.nextDouble(-0.04, 0.04), random.nextDouble(0.14, 0.36)
                    };
        }

        for (int i = 0; i < bases.length && ribbons.size() < MAX_RIBBONS; i++) {
            double thickness = metallic ? random.nextDouble(0.085, 0.160) : random.nextDouble(0.065, 0.135);
            double intensity = 0.72 + random.nextDouble(0.0, 0.3);
            double color = colorStart(baseStart, random);
            double slope = mirror ? sharedSlope : sharedSlope + random.nextDouble(-0.10, 0.10);
            double metal = metallic ? random.nextDouble(0.60, 1.0) : 0.0;
            double highlight = mirror ? sharedHighlight : sharedHighlight + random.nextDouble(-0.08, 0.08);
            WaveRibbon wave = new WaveRibbon(
                    bases[i],
                    slope,
                    random.nextDouble(0.030, 0.090),
                    random.nextDouble(0.70, 1.60),
                    random.nextDouble(0.0, 1.0),
                    random.nextDouble(0.006, 0.028),
                    random.nextDouble(1.60, 2.80),
                    random.nextDouble(0.0, 1.0),
                    thickness,
                    intensity,
                    color,
                    1.0 - color,
                    metal,
                    highlight);
            ribbons.add(wave);
            if (mirror && ribbons.size() < MAX_RIBBONS) {
                ribbons.add(wave.mirrored());
            }
        }
    }

    private static void blobsComposition(
            SplittableRandom random, double aspect, double baseStart, List<Ribbon> ribbons) {
        int clusters = random.nextInt(1, 3);
        double sharedIntensity = 0.85 + random.nextDouble(0.0, 0.15);
        double colorBase = Math.clamp(baseStart * 0.4, 0.0, 0.08);

        for (int c = 0; c < clusters && ribbons.size() < MAX_RIBBONS; c++) {
            double anchorX = random.nextDouble(-aspect * 0.55, aspect * 0.55);
            double anchorY = random.nextDouble(-0.48, 0.36);

            int members = random.nextInt(2, 4);
            double prevX = anchorX;
            double prevY = anchorY;

            for (int m = 0; m < members && ribbons.size() < MAX_RIBBONS; m++) {
                double x;
                double y;
                if (m == 0) {
                    x = anchorX;
                    y = anchorY;
                } else {
                    double step = random.nextDouble(0.20, 0.34);
                    double dir = random.nextDouble(0.0, TAU);
                    x = prevX + Math.cos(dir) * step;
                    y = prevY + Math.sin(dir) * step;
                }

                double baseRadius = random.nextDouble(0.14, 0.24) * (m == 0 ? 1.0 : random.nextDouble(0.72, 0.92));
                double stretch = random.nextDouble(0.70, 1.90);
                double radiusX = baseRadius * Math.sqrt(stretch);
                double radiusY = baseRadius / Math.sqrt(stretch);
                double intensity = sharedIntensity * (m == 0 ? 1.0 : random.nextDouble(0.75, 0.92));
                double color = Math.clamp(colorBase + random.nextDouble(-0.02, 0.05), 0.0, 0.10);

                ribbons.add(new BlobRibbon(
                        x,
                        y,
                        radiusX,
                        radiusY,
                        random.nextDouble(0.0, TAU),
                        random.nextDouble(0.06, 0.12),
                        1.0,
                        random.nextDouble(0.0, TAU),
                        random.nextDouble(0.015, 0.035),
                        2.0,
                        random.nextDouble(0.0, TAU),
                        intensity,
                        color,
                        1.0 - color));

                prevX = x;
                prevY = y;
            }
        }

        if (random.nextDouble() < 0.50) {
            addBlobSatellites(random, aspect, sharedIntensity, ribbons);
        }
    }

    private static void addBlobSatellites(
            SplittableRandom random, double aspect, double sharedIntensity, List<Ribbon> ribbons) {
        int satellites = random.nextInt(1, 3);
        for (int i = 0; i < satellites && ribbons.size() < MAX_RIBBONS; i++) {
            double baseRadius = random.nextDouble(0.045, 0.10);
            double stretch = random.nextDouble(0.80, 1.60);
            double radiusX = baseRadius * Math.sqrt(stretch);
            double radiusY = baseRadius / Math.sqrt(stretch);
            ribbons.add(new BlobRibbon(
                    random.nextDouble(-aspect * 0.60, aspect * 0.60),
                    random.nextDouble(-0.55, 0.45),
                    radiusX,
                    radiusY,
                    random.nextDouble(0.0, TAU),
                    random.nextDouble(0.04, 0.08),
                    1.0,
                    random.nextDouble(0.0, TAU),
                    random.nextDouble(0.01, 0.03),
                    2.0,
                    random.nextDouble(0.0, TAU),
                    sharedIntensity * 0.70,
                    0.0,
                    1.0));
        }
    }

    private static void addArcFamily(
            SplittableRandom random, double aspect, double baseStart, List<Ribbon> ribbons, boolean dominant) {
        double targetX = random.nextDouble(-aspect * 0.44, aspect * 0.44);
        double targetY = random.nextDouble(-0.44, 0.44);
        double radius = random.nextDouble(0.45, 1.50);
        double direction = random.nextDouble(0.0, TAU);
        double centerX = targetX - radius * Math.cos(direction);
        double centerY = targetY - radius * Math.sin(direction);
        double span = random.nextDouble(1.65, TAU);
        double start = direction - span * random.nextDouble(0.20, 0.80);
        double thickness = thickness(random, dominant);
        double intensity = dominant ? 1.0 : random.nextDouble(0.62, 0.88);
        double color = colorStart(baseStart, random);
        double colorSpan = 1.0 - color;
        ribbons.add(new ArcRibbon(centerX, centerY, radius, start, span, thickness, intensity, color, colorSpan));

        int echoes = random.nextInt(0, 2);
        for (int echo = 1; echo <= echoes && ribbons.size() < MAX_RIBBONS; echo++) {
            double sign = random.nextBoolean() ? 1.0 : -1.0;
            double echoRadius = radius + sign * echo * random.nextDouble(0.075, 0.155);
            if (echoRadius <= 0.05) {
                continue;
            }
            ribbons.add(new ArcRibbon(
                    centerX, centerY, echoRadius, start, span, thickness * 0.60, intensity * 0.48, color, colorSpan));
        }
    }

    private static void addWaveFamily(
            SplittableRandom random, double baseStart, List<Ribbon> ribbons, boolean dominant) {
        double base = random.nextDouble(-0.34, 0.34);
        double slope = random.nextDouble(-0.55, 0.55);
        double amplitudeA = random.nextDouble(0.030, 0.10);
        double frequencyA = random.nextDouble(0.70, 1.60);
        double phaseA = random.nextDouble(0.0, 1.0);
        double amplitudeB = random.nextDouble(0.006, 0.030);
        double frequencyB = random.nextDouble(1.60, 2.80);
        double phaseB = random.nextDouble(0.0, 1.0);
        double thickness = thickness(random, dominant);
        double intensity = dominant ? 1.0 : random.nextDouble(0.62, 0.88);
        double color = colorStart(baseStart, random);
        double colorSpan = 1.0 - color;
        double metal = random.nextDouble() < 0.25 ? random.nextDouble(0.4, 0.9) : 0.0;
        double highlight = random.nextDouble(-0.30, 0.30);

        ribbons.add(new WaveRibbon(
                base,
                slope,
                amplitudeA,
                frequencyA,
                phaseA,
                amplitudeB,
                frequencyB,
                phaseB,
                thickness,
                intensity,
                color,
                colorSpan,
                metal,
                highlight));

        if (random.nextDouble() < 0.55 && ribbons.size() < MAX_RIBBONS) {
            double echoBase = base + (random.nextBoolean() ? 1.0 : -1.0) * random.nextDouble(0.09, 0.17);
            ribbons.add(new WaveRibbon(
                    echoBase,
                    slope,
                    amplitudeA,
                    frequencyA,
                    phaseA,
                    amplitudeB,
                    frequencyB,
                    phaseB,
                    thickness * 0.62,
                    intensity * 0.42,
                    color,
                    colorSpan,
                    metal * 0.5,
                    highlight));
        }
    }

    private static double thickness(SplittableRandom random, boolean dominant) {
        double base = dominant ? random.nextDouble(0.050, 0.110) : random.nextDouble(0.026, 0.078);
        if (!dominant && random.nextDouble() < 0.18) {
            base *= 1.45;
        }
        return base;
    }

    private static double colorStart(double baseStart, SplittableRandom random) {
        return Math.clamp(baseStart + random.nextDouble(-0.04, 0.08), 0.0, 0.28);
    }
}
