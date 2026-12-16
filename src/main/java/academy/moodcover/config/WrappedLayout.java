package academy.moodcover.config;

import java.util.Locale;

/**
 * Composition family. A family is not a fixed picture: every seed generates a new arrangement inside it (positions,
 * radii, spans, thicknesses, number of related ribbons).
 */
public enum WrappedLayout {
    /** Seed picks a family and then a random arrangement inside it. */
    AUTO,
    /** Two to four free ribbons/arcs placed at different parts of the frame. */
    RIBBONS,
    /** Concentric or offset arcs around a random focal point, not necessarily the centre. */
    RINGS,
    /** Soft nested arches mirrored around a center. Colored as a height map. */
    WHISPERS,
    /** A glowing portal outline with related echoes. */
    PORTAL,
    /** Two or three related horizontal waves framing negative space. */
    WAVES,
    /** One to multiple points with halos */
    BLOBS;

    public static WrappedLayout fromName(String name) {
        String normalized = name.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "auto", "mixed" -> AUTO;
            case "ribbons", "aurora" -> RIBBONS;
            case "rings" -> RINGS;
            case "whispers" -> WHISPERS;
            case "portal", "arch" -> PORTAL;
            case "waves", "wave" -> WAVES;
            case "blobs", "blob" -> BLOBS;
            default -> throw new IllegalArgumentException("unknown wrapped shape: " + name);
        };
    }

    public WrappedLayout resolve(long seed) {
        if (this != AUTO) {
            return this;
        }
        WrappedLayout[] catalogue = {RIBBONS, RIBBONS, RINGS, RINGS, WAVES, PORTAL, BLOBS, WHISPERS};
        return catalogue[Math.floorMod(seed, catalogue.length)];
    }
}
