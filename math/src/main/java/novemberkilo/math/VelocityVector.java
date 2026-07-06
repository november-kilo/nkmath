package novemberkilo.math;

public record VelocityVector(double x, double y, double z) implements Vector{
    public static final VelocityVector ZERO = new VelocityVector(0.0, 0.0, 0.0);
}
