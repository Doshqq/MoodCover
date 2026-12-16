package academy.moodcover.wrapped;

import academy.moodcover.config.WrappedGradient;
import academy.moodcover.render.Parallel;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Renders the wrapped/wrapped look: a seed-generated composition of luminous ribbons on a dark, grainy field.
 *
 * <p>Each ribbon is shaded with a cross-section ramp rather than a color that runs along its length. The center of a
 * ribbon is a pale core, then the color moves through several spectral shells (cyan, green, yellow, orange, red) and
 * finally dissolves into the background. This is what gives the reference art its five-color "oil slick" edges.
 *
 * <p>Unlike the chaos-game renderer there is no histogram and no accumulation. Each pixel is evaluated independently,
 * so splitting rows across threads cannot change a single pixel. Rendering 1 thread or 8 threads produces byte-
 * identical images.
 */
@SuppressWarnings("checkstyle:MagicNumber")
public final class WrappedRenderer {

    private static final Logger LOG = LoggerFactory.getLogger(WrappedRenderer.class);

    private static final double EXPOSURE = 1.55;
    private static final double AMBIENT = 0.004;
    private static final double COLOR_TINT = 0.04;
    private static final double CHANNEL_SPREAD = 0.018;
    private static final double CORE_FRACTION_BASE = 0.52;
    private static final double CORE_FRACTION_THICKNESS = 2.8;
    private static final double DEPTH_REFERENCE = 0.08;
    private static final double DEPTH_MIN = 0.40;
    private static final double DEPTH_SKIP = 0.55;
    private static final double METAL_SIDE_SHIFT = 0.07;
    private static final double METAL_REFLECTION = 0.22;
    private static final double SURFACE_FLOOR = 0.05;
    private static final double SURFACE_FADE = 0.22;
    private static final double SURFACE_MIN = 1e-3;
    private static final double SURFACE_TINT = 1.6;
    private static final double SURFACE_DISPERSION = 0.5;
    private static final double VIGNETTE_X = 0.56;
    private static final double VIGNETTE_Y = 0.64;
    private static final double VIGNETTE_INNER = 0.30;
    private static final double VIGNETTE_OUTER = 1.15;
    private static final double GRAIN_SCALE = 0.55;
    private static final double BYTE_MAX = 255.0;
    private static final int RED_SHIFT = 16;
    private static final int GREEN_SHIFT = 8;
    private static final int CHANNELS = 3;
    private static final long GRAIN_SALT = 0x5DEECE66DL;
    private static final long CHROMA_SALT = 0x9E3779B97F4A7C15L;

    public BufferedImage render(WrappedConfig config) {
        long started = System.nanoTime();
        int width = config.width();
        int height = config.height();
        int[] pixels = new int[width * height];
        int workers = Math.min(config.threads(), height);

        if (workers <= 1) {
            renderRows(config, pixels, 0, height);
        } else {
            renderParallel(config, pixels, workers, height);
        }

        int blurRadius = blurRadius(config);
        if (blurRadius > 0) {
            boxBlur(pixels, width, height, blurRadius);
        }
        applyGrain(pixels, width, height, config.seed(), config.look().params().grain());

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, width, height, pixels, 0, width);
        LOG.info(
                "Rendered wrapped {}x{} in {} ms (layout={}, gradient={})",
                width,
                height,
                TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started),
                config.effectiveLayout(),
                config.effectiveGradient().key());
        return image;
    }

    private void renderParallel(WrappedConfig config, int[] pixels, int workers, int height) {
        Parallel.runEach(workers, worker -> {
            int from = height * worker / workers;
            int to = height * (worker + 1) / workers;
            renderRows(config, pixels, from, to);
        });
    }

    private static void renderRows(WrappedConfig config, int[] pixels, int from, int to) {
        ChunkShader shader = new ChunkShader(config);
        int width = config.width();
        for (int y = from; y < to; y++) {
            for (int x = 0; x < width; x++) {
                pixels[y * width + x] = shader.shade(x, y);
            }
        }
    }

    private static void applyGrain(int[] pixels, int width, int height, long seed, double grain) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int index = y * width + x;
                double noise = Noise.hash01(x, y, seed ^ GRAIN_SALT) * 2.0 - 1.0;
                double chroma = Noise.hash01(x, y, seed ^ CHROMA_SALT) * 2.0 - 1.0;
                int shift = (int) Math.round((noise + chroma * 0.25) * grain * GRAIN_SCALE * BYTE_MAX);
                int rgb = pixels[index];
                int red = Math.clamp(((rgb >> RED_SHIFT) & 0xFF) + shift, 0, 255);
                int green = Math.clamp(((rgb >> GREEN_SHIFT) & 0xFF) + shift, 0, 255);
                int blue = Math.clamp((rgb & 0xFF) + shift, 0, 255);
                pixels[index] = (red << RED_SHIFT) | (green << GREEN_SHIFT) | blue;
            }
        }
    }

    private static int blurRadius(WrappedConfig config) {
        double scale = config.height() / 1920.0;
        double radius = Math.max(0.0, config.look().params().softness() - 0.50) * 2.0 * scale;
        return (int) Math.round(radius);
    }

    private static void boxBlur(int[] pixels, int width, int height, int radius) {
        int[] horizontal = new int[pixels.length];
        for (int y = 0; y < height; y++) {
            int row = y * width;
            for (int x = 0; x < width; x++) {
                int red = 0;
                int green = 0;
                int blue = 0;
                int count = 0;
                for (int offset = -radius; offset <= radius; offset++) {
                    int sampleX = Math.clamp(x + offset, 0, width - 1);
                    int rgb = pixels[row + sampleX];
                    red += (rgb >> RED_SHIFT) & 0xFF;
                    green += (rgb >> GREEN_SHIFT) & 0xFF;
                    blue += rgb & 0xFF;
                    count++;
                }
                horizontal[row + x] = packBytes(red / count, green / count, blue / count);
            }
        }
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int red = 0;
                int green = 0;
                int blue = 0;
                int count = 0;
                for (int offset = -radius; offset <= radius; offset++) {
                    int sampleY = Math.clamp(y + offset, 0, height - 1);
                    int rgb = horizontal[sampleY * width + x];
                    red += (rgb >> RED_SHIFT) & 0xFF;
                    green += (rgb >> GREEN_SHIFT) & 0xFF;
                    blue += rgb & 0xFF;
                    count++;
                }
                pixels[y * width + x] = packBytes(red / count, green / count, blue / count);
            }
        }
    }

    private static int packBytes(int red, int green, int blue) {
        return (Math.clamp(red, 0, 255) << RED_SHIFT)
                | (Math.clamp(green, 0, 255) << GREEN_SHIFT)
                | Math.clamp(blue, 0, 255);
    }

    /** Per-worker shader state. Holds no shared mutable data, which is what makes the parallel render deterministic. */
    private static final class ChunkShader {

        private final int width;
        private final int height;
        private final WrappedParams params;
        private final WrappedGradient gradient;
        private final WrappedField field;
        private final List<Ribbon> ribbons;
        private final List<FieldRibbon> surfaces;
        private final double spread;
        private final double[] value = new double[CHANNELS];

        ChunkShader(WrappedConfig config) {
            this.width = config.width();
            this.height = config.height();
            this.params = config.look().params();
            this.gradient = config.effectiveGradient();
            this.field = new WrappedField(config);
            List<Ribbon> all = field.ribbons();
            this.ribbons = all.stream().filter(r -> !(r instanceof FieldRibbon)).toList();
            this.surfaces = all.stream()
                    .filter(FieldRibbon.class::isInstance)
                    .map(FieldRibbon.class::cast)
                    .toList();
            this.spread = params.dispersion() * CHANNEL_SPREAD;
        }

        int shade(int x, int y) {
            double nx = (x + 0.5) / width - 0.5;
            double ny = (y + 0.5) / height - 0.5;
            WrappedField.Sample sample = field.sample(nx, ny);

            value[0] = 0.0;
            value[1] = 0.0;
            value[2] = 0.0;
            double ribbonIntensity = sample.volume() * params.intensity();
            double tint = sample.tint() * COLOR_TINT;

            for (Ribbon ribbon : ribbons) {
                shadeRibbon(ribbon, sample, ribbonIntensity, tint);
            }
            if (!surfaces.isEmpty()) {
                shadeSurfaces(sample, ribbonIntensity, tint);
            }

            double ambient = AMBIENT * params.intensity() * (0.35 + 0.65 * sample.volume());
            double ambientTint = 0.18 + sample.tint() * 0.10;
            for (int channel = 0; channel < CHANNELS; channel++) {
                value[channel] += gradient.sampleChannel(ambientTint, channel) * ambient;
            }

            double vignette = vignette(nx, ny);
            return pack(display(value[0] * vignette), display(value[1] * vignette), display(value[2] * vignette));
        }

        private void shadeSurfaces(WrappedField.Sample sample, double ribbonIntensity, double tint) {
            double sum = 0.0;
            for (FieldRibbon surface : surfaces) {
                double h = surface.height(sample.px(), sample.py(), params.softness());
                sum += h * h * h;
            }
            double height = Math.min(1.0, Math.cbrt(sum));
            if (height < SURFACE_MIN) {
                return;
            }
            double light = smoothstep(SURFACE_FLOOR, SURFACE_FADE, height) * ribbonIntensity;
            for (int channel = 0; channel < CHANNELS; channel++) {
                double coordinate = 1.0 - height + tint * SURFACE_TINT + (channel - 1) * spread * SURFACE_DISPERSION;
                value[channel] += gradient.sampleChannel(Math.clamp(coordinate, 0.0, 1.0), channel) * light;
            }
        }

        private void shadeRibbon(Ribbon ribbon, WrappedField.Sample sample, double ribbonIntensity, double tint) {
            SignedRibbon signed = ribbon instanceof SignedRibbon s ? s : null;
            double signedDistance = signed != null
                    ? signed.signedDistance(sample.px(), sample.py())
                    : ribbon.distance(sample.px(), sample.py());
            double distance = Math.abs(signedDistance);
            double baseWidth = ribbon.halfWidth();
            double halfWidth = baseWidth * params.softness();
            double reach = ribbon.haloReach();
            if (!Double.isFinite(distance) || halfWidth <= 0.0 || distance > halfWidth * reach) {
                return;
            }

            double metal = signed != null ? signed.metal() : 0.0;
            double highlight = signed != null ? signed.highlight() : 0.0;

            double depth = Math.clamp(baseWidth / DEPTH_REFERENCE, DEPTH_MIN, 1.0);
            double skip = (1.0 - depth) * DEPTH_SKIP;

            double intensity = ribbonIntensity * ribbon.intensity();
            double coreFraction = Math.clamp(CORE_FRACTION_BASE - halfWidth * CORE_FRACTION_THICKNESS, 0.10, 0.50);
            for (int channel = 0; channel < CHANNELS; channel++) {
                double side = (signedDistance + (channel - 1) * spread) / halfWidth;
                double across = Math.abs(side);
                if (across > reach) {
                    continue;
                }
                double light = ribbonLight(across) * intensity * (1.0 - smoothstep(1.0, reach, across));
                double profile = Math.clamp((Math.min(across, 1.0) - coreFraction) / (1.0 - coreFraction), 0.0, 1.0);
                double shift = 0.0;
                if (metal > 0.0) {
                    double tube = metalProfile(Math.clamp(side, -1.0, 1.0), highlight);
                    profile += (tube - profile) * metal;
                    shift = side < 0.0 ? 0.0 : METAL_SIDE_SHIFT * metal;
                }
                double coordinate = Math.clamp(
                        ribbon.colorStart() + (skip + profile * (1.0 - skip)) * ribbon.colorSpan() + tint + shift,
                        0.0,
                        1.0);
                value[channel] += gradient.sampleChannel(coordinate, channel) * light;
            }
        }

        private static double metalProfile(double side, double highlight) {
            double rel = side - highlight;
            double e = rel < 0.0 ? -rel / (1.0 + highlight) : rel / (1.0 - highlight);
            e = Math.clamp(e, 0.0, 1.0);
            e = rel < 0.0 ? Math.pow(e, 0.72) : Math.pow(e, 1.40);
            double reflection = METAL_REFLECTION * Math.sin(2.0 * Math.PI * e * e) * (1.0 - e);
            return Math.clamp(e + reflection, 0.0, 1.0);
        }

        private double vignette(double nx, double ny) {
            double radius = Math.hypot(nx / VIGNETTE_X, ny / VIGNETTE_Y);
            double falloff = smoothstep(VIGNETTE_INNER, VIGNETTE_OUTER, radius);
            return 1.0 - params.vignette() * falloff;
        }

        private double display(double linear) {
            double exposed = 1.0 - Math.exp(-linear * EXPOSURE);
            return encode(exposed);
        }

        private double ribbonLight(double across) {
            double core = Math.exp(-Math.pow(across / 1.05, 6.0));
            double halo = 0.10 * params.glow() * Math.exp(-Math.pow(across / 1.70, 2.0));
            return core + halo;
        }

        private static int pack(double red, double green, double blue) {
            return (toByte(red) << RED_SHIFT) | (toByte(green) << GREEN_SHIFT) | toByte(blue);
        }

        private static int toByte(double value) {
            return (int) Math.round(Math.clamp(value, 0.0, 1.0) * BYTE_MAX);
        }

        private static double smoothstep(double edge0, double edge1, double value) {
            double t = Math.clamp((value - edge0) / (edge1 - edge0), 0.0, 1.0);
            return t * t * (3.0 - 2.0 * t);
        }

        private static double encode(double linear) {
            return linear <= 0.0031308 ? linear * 12.92 : 1.055 * Math.pow(linear, 1.0 / 2.4) - 0.055;
        }
    }
}
