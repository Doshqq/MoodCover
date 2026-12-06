package academy.moodcover.wrapped;

record LinearRgb(double r, double g, double b) {

    double channel(int index) {
        return switch (index) {
            case 0 -> r;
            case 1 -> g;
            case 2 -> b;
            default -> throw new IllegalArgumentException("channel must be 0, 1 or 2: " + index);
        };
    }
}
