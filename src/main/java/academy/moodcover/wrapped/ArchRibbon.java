package academy.moodcover.wrapped;

@SuppressWarnings("checkstyle:MagicNumber")
record ArchRibbon(
        double centerX,
        double centerY,
        double portalHalfWidth,
        double portalHalfHeight,
        double thickness,
        double intensity,
        double colorStart,
        double colorSpan)
        implements Ribbon {

    @Override
    public double distance(double px, double py) {
        double dx = Math.abs(px - centerX);
        double dy = Math.abs(py - centerY) - (portalHalfHeight - portalHalfWidth);
        double outside = Math.hypot(Math.max(dx, 0.0), Math.max(dy, 0.0));
        double inside = Math.min(Math.max(dx, dy), 0.0);
        double boundary = outside + inside - portalHalfWidth;
        return Math.abs(boundary);
    }

    @Override
    public double halfWidth() {
        return thickness;
    }
}
