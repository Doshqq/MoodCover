package academy.moodcover.wrapped;

import java.util.List;

/**
 * Evaluates the warped coordinate field and exposes the generated ribbons of one composition. All ribbons are bent by
 * the same low-frequency domain warp, they feel like parts of one light field rather than unrelated stickers. The
 * composition itself is generated once per render from the seed.
 */
@SuppressWarnings("checkstyle:MagicNumber")
final class WrappedField {

    private static final double DOMAIN_WARP = 0.028;

    private final Noise noise;
    private final double aspect;
    private final double warp;
    private final List<Ribbon> ribbons;

    WrappedField(WrappedConfig config) {
        this.noise = new Noise(config.seed());
        this.aspect = config.width() / (double) config.height();
        this.warp = config.look().params().warp();
        this.ribbons = CompositionFactory.create(config.effectiveLayout(), config.seed(), aspect);
    }

    Sample sample(double nx, double ny) {
        double px = nx * aspect;
        double py = ny;

        double warpX = px + warp * DOMAIN_WARP * noise.fbm(px * 2.3 + 4.0, py * 2.3 - 7.0, 4);
        double warpY = py + warp * DOMAIN_WARP * noise.fbm(px * 2.1 + 11.0, py * 2.1 + 3.0, 4);

        double detail = noise.fbm(px * 1.3 + 11.7, py * 1.3 - 4.2, 4) * 0.5 + 0.5;
        double volume = 0.58 + 0.42 * Math.clamp(detail, 0.0, 1.0);
        double tint = noise.fbm(px * 2.6 + 3.1, py * 2.6 - 7.3, 3);
        return new Sample(warpX, warpY, volume, tint);
    }

    List<Ribbon> ribbons() {
        return ribbons;
    }

    /** Warped position plus the small-scale modulation shared by all ribbons. */
    record Sample(double px, double py, double volume, double tint) {}
}
