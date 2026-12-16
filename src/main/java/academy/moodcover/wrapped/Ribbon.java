package academy.moodcover.wrapped;

/**
 * One luminous ribbon of a composition.
 *
 * <p>All geometries share the same contract: given a point in height-normalised, aspect-corrected coordinates, return
 * the absolute distance to the ribbon centre line (or a large value where the ribbon does not exist). The renderer
 * turns that distance into a cross-section ramp: pale core, several spectral shells, then background.
 */
sealed interface Ribbon permits ArcRibbon, ArchRibbon, BlobRibbon, SignedRibbon, FieldRibbon {

    double HALO_REACH = 1.55;

    double distance(double px, double py);

    double halfWidth();

    double intensity();

    double colorStart();

    double colorSpan();

    default double haloReach() {
        return HALO_REACH;
    }
}
