package novemberkilo.math;

public record PositionVector(double x, double y, double z) implements Vector {
    public static final PositionVector ZERO = new PositionVector(0.0, 0.0, 0.0);
}
