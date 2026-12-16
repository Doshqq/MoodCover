package academy.moodcover.wrapped;

/**
 * A ribbon that is a smooth height surface around a center line.
 *
 * <p>Think of a relief map: every point has a height between 0 (flat background) and 1 (the highest crest), and the
 * color is a function of that height only. A tall ripple therefore climbs
 * higher up the palette (pale or amber crest) than a small one, whose crest stays on the green shell. The renderer
 * combines all surfaces of a composition into one height field, so neighboring ripples share their contour colours and
 * the valleys between them stay dark and violet.
 */
sealed interface FieldRibbon extends Ribbon permits WhisperRibbon {

    /**
     * Height of this surface at the point, 0..1.
     *
     * @param widthScale global softness multiplier applied to the width of the surface
     */
    double height(double px, double py, double widthScale);

    @Override
    default double intensity() {
        return 1.0;
    }

    @Override
    default double colorStart() {
        return 0.0;
    }

    @Override
    default double colorSpan() {
        return 1.0;
    }

    @Override
    default double distance(double px, double py) {
        return (1.0 - height(px, py, 1.0)) * halfWidth();
    }
}
