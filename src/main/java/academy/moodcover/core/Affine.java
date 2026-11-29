package academy.moodcover.core;

import java.util.random.RandomGenerator;

public record Affine(double a, double b, double c, double d, double e, double f) {

    public Point apply(Point p) {
        return new Point(a * p.x() + b * p.y() + c, d * p.x() + e * p.y() + f);
    }

    public static Affine randomContractive(RandomGenerator random) {
        while (true) {
            double a = randomCoefficient(random);
            double b = randomCoefficient(random);
            double d = randomCoefficient(random);
            double e = randomCoefficient(random);
            double det = a * e - b * d;
            boolean contractive =
                    a * a + d * d < 1 && b * b + e * e < 1 && a * a + b * b + d * d + e * e < 1 + det * det;
            if (contractive) {
                return new Affine(a, b, randomCoefficient(random), d, e, randomCoefficient(random));
            }
        }
    }

    private static double randomCoefficient(RandomGenerator random) {
        return random.nextDouble(-1.0, 1.0);
    }
}
