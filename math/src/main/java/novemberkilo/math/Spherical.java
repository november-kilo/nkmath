package novemberkilo.math;

public record Spherical(double radius, double theta, double phi) {
    public static final Spherical ZERO = new Spherical(0.0, 0.0, 0.0);
}
