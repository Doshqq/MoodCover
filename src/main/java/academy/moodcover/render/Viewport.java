package academy.moodcover.render;

import academy.moodcover.core.Point;

public final class Viewport {

    private final int width;
    private final int height;
    private final double pixelsPerUnit;

    public Viewport(int width, int height) {
        this.width = width;
        this.height = height;
        this.pixelsPerUnit = height / 2.0;
    }

    public int indexOf(Point p) {
        double px = p.x() * pixelsPerUnit + width / 2.0;
        double py = p.y() * pixelsPerUnit + height / 2.0;
        if (px < 0 || px >= width || py < 0 || py >= height) {
            return -1;
        }
        return ((int) py) * width + (int) px;
    }
}
