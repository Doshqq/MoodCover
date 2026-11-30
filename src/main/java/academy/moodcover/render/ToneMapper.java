package academy.moodcover.render;

import academy.moodcover.core.Rgb;
import java.awt.image.BufferedImage;

final class ToneMapper {

    private static final double GAMMA = 2.2;
    private static final int BLACK = 0xFF000000;
    private static final int RED_SHIFT = 16;
    private static final int GREEN_SHIFT = 8;
    private static final int BYTE_MAX = 255;

    BufferedImage toImage(Histogram histogram) {
        int width = histogram.width();
        int height = histogram.height();
        int[] argb = new int[width * height];
        double logMax = Math.log1p(histogram.maxHits());

        for (int i = 0; i < argb.length; i++) {
            argb[i] = toArgb(histogram, i, logMax);
        }

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, width, height, argb, 0, width);
        return image;
    }

    private int toArgb(Histogram histogram, int index, double logMax) {
        int hits = histogram.hits(index);
        if (hits == 0) {
            return BLACK;
        }
        double brightness = Math.pow(Math.log1p(hits) / logMax, 1.0 / GAMMA);
        Rgb color = histogram.averageColor(index);
        return BLACK
                | toByte(color.r() * brightness) << RED_SHIFT
                | toByte(color.g() * brightness) << GREEN_SHIFT
                | toByte(color.b() * brightness);
    }

    private static int toByte(double channel) {
        return (int) Math.round(Math.clamp(channel, 0.0, 1.0) * BYTE_MAX);
    }
}
