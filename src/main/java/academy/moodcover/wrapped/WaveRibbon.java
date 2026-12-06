package academy.moodcover.wrapped;

@SuppressWarnings("checkstyle:MagicNumber")
record WaveRibbon(
        double base,
        double slope,
        double amplitudeA,
        double frequencyA,
        double phaseA,
        double amplitudeB,
        double frequencyB,
        double phaseB,
        double halfWidth,
        double intensity,
        double colorStart,
        double colorSpan)
        implements Ribbon {

    private static final double TAU = Math.PI * 2.0;

    @Override
    public double distance(double px, double py) {
        double centre = base
                + slope * px
                + amplitudeA * Math.sin(TAU * (frequencyA * px + phaseA))
                + amplitudeB * Math.sin(TAU * (frequencyB * px + phaseB));
        return Math.abs(py - centre) / Math.sqrt(1.0 + slope * slope);
    }
}
