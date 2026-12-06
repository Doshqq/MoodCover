package academy.moodcover.core;

import java.util.random.RandomGenerator;

public record Rgb(double r, double g, double b) {

    public static Rgb random(RandomGenerator random) {
        return new Rgb(random.nextDouble(), random.nextDouble(), random.nextDouble());
    }

    public Rgb blend(Rgb other) {
        return new Rgb((r + other.r) / 2, (g + other.g) / 2, (b + other.b) / 2);
    }

    public double channel(int index) {
        return switch (index) {
            case 0 -> r;
            case 1 -> g;
            case 2 -> b;
            default -> throw new IllegalArgumentException("channel must be 0, 1 or 2: " + index);
        };
    }
}
