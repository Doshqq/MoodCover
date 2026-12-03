package academy.moodcover.render;

import academy.moodcover.core.Rgb;

public final class Histogram {

    private final int width;
    private final int height;
    private final int[] hits;
    private final double[] red;
    private final double[] green;
    private final double[] blue;

    public Histogram(int width, int height) {
        this.width = width;
        this.height = height;
        int size = width * height;
        this.hits = new int[size];
        this.red = new double[size];
        this.green = new double[size];
        this.blue = new double[size];
    }

    public void add(int index, Rgb color) {
        hits[index]++;
        red[index] += color.r();
        green[index] += color.g();
        blue[index] += color.b();
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int hits(int index) {
        return hits[index];
    }

    public Rgb averageColor(int index) {
        int n = hits[index];
        return new Rgb(red[index] / n, green[index] / n, blue[index] / n);
    }

    void addAll(Histogram other) {
        if (other.width != width || other.height != height) {
            throw new IllegalArgumentException("Cannot merge histograms of different sizes");
        }
        for (int i = 0; i < hits.length; i++) {
            hits[i] += other.hits[i];
            red[i] += other.red[i];
            green[i] += other.green[i];
            blue[i] += other.blue[i];
        }
    }

    public int maxHits() {
        int max = 0;
        for (int h : hits) {
            max = Math.max(max, h);
        }
        return max;
    }
}
