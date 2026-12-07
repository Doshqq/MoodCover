package academy.moodcover.wrapped;

/**
 * A soft, organic glowing blob. Unlike ribbons a blob is a closed island: its color ramps outward from a bright core
 * through the full spectral gradient to a dark edge. Blobs placed close together naturally blend into connected light
 * clouds because their halos overlap.
 *
 * <p>The outline is an ellipse modulated by two low integer-frequency sine waves around its perimeter.
 * The frequencies are integers so the wobble is continuous across the ±π seam.
 */
record BlobRibbon(
        double centerX,
        double centerY,
        double radiusX,
        double radiusY,
        double rotation,
        double wobble1,
        double wobbleFreq1,
        double wobblePhase1,
        double wobble2,
        double wobbleFreq2,
        double wobblePhase2,
        double intensity,
        double colorStart,
        double colorSpan)
        implements Ribbon {

    private static final double BLOB_HALO_REACH = 2.8;

    @Override
    public double distance(double px, double py) {
        double dx = px - centerX;
        double dy = py - centerY;
        double cos = Math.cos(rotation);
        double sin = Math.sin(rotation);
        double lx = (dx * cos + dy * sin) / radiusX;
        double ly = (-dx * sin + dy * cos) / radiusY;
        double r = Math.hypot(lx, ly);
        double angle = Math.atan2(ly, lx);
        double modulation = 1.0
                + wobble1 * Math.sin(wobbleFreq1 * angle + wobblePhase1)
                + wobble2 * Math.sin(wobbleFreq2 * angle + wobblePhase2);
        return r / modulation;
    }

    @Override
    public double halfWidth() {
        return 1.0;
    }

    @Override
    public double haloReach() {
        return BLOB_HALO_REACH;
    }
}
