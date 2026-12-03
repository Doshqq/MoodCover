package academy.moodcover.core;

import java.util.Locale;

public enum Variation {
    LINEAR {
        @Override
        public Point apply(Point p) {
            return p;
        }
    },

    SINUSOIDAL {
        @Override
        public Point apply(Point p) {
            return new Point(Math.sin(p.x()), Math.sin(p.y()));
        }
    },

    SPHERICAL {
        @Override
        public Point apply(Point p) {
            double r2 = squaredRadius(p);
            return new Point(p.x() / r2, p.y() / r2);
        }
    },

    SWIRL {
        @Override
        public Point apply(Point p) {
            double r2 = squaredRadius(p);
            double sin = Math.sin(r2);
            double cos = Math.cos(r2);
            return new Point(p.x() * sin - p.y() * cos, p.x() * cos + p.y() * sin);
        }
    },

    HORSESHOE {
        @Override
        public Point apply(Point p) {
            double r = Math.sqrt(squaredRadius(p));
            return new Point((p.x() - p.y()) * (p.x() + p.y()) / r, 2 * p.x() * p.y() / r);
        }
    };

    public abstract Point apply(Point p);

    public static Variation fromName(String name) {
        String normalized = name.trim().toLowerCase(Locale.ROOT);
        for (Variation variation : values()) {
            if (variation.name().toLowerCase(Locale.ROOT).equals(normalized)) {
                return variation;
            }
        }
        throw new IllegalArgumentException("unknown transformation: " + name);
    }

    private static final double MIN_SQUARED_RADIUS = 1e-12;

    private static double squaredRadius(Point p) {
        return Math.max(p.x() * p.x() + p.y() * p.y(), MIN_SQUARED_RADIUS);
    }
}
