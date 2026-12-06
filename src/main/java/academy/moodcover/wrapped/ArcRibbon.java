package academy.moodcover.wrapped;

@SuppressWarnings("checkstyle:MagicNumber")
record ArcRibbon(
        double centerX,
        double centerY,
        double radius,
        double startAngle,
        double span,
        double halfWidth,
        double intensity,
        double colorStart,
        double colorSpan)
        implements Ribbon {

    private static final double TAU = Math.PI * 2.0;
    private static final double FULL_CIRCLE = TAU - 1e-6;

    @Override
    public double distance(double px, double py) {
        double dx = px - centerX;
        double dy = py - centerY;
        double radial = Math.abs(Math.hypot(dx, dy) - radius);
        if (span >= FULL_CIRCLE) {
            return radial;
        }

        double delta = wrap(Math.atan2(dy, dx) - startAngle);
        if (delta <= span) {
            return radial;
        }

        double startX = centerX + radius * Math.cos(startAngle);
        double startY = centerY + radius * Math.sin(startAngle);
        double endAngle = startAngle + span;
        double endX = centerX + radius * Math.cos(endAngle);
        double endY = centerY + radius * Math.sin(endAngle);
        double toStart = Math.hypot(px - startX, py - startY);
        double toEnd = Math.hypot(px - endX, py - endY);
        return Math.min(toStart, toEnd);
    }

    private static double wrap(double angle) {
        double wrapped = angle % TAU;
        return wrapped < 0.0 ? wrapped + TAU : wrapped;
    }
}
