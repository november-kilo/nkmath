package novemberkilo.math;

/**
 * Represents a vector in 3D space.
 * <p>
 *     This record began as a capture of the intermediate calculations implemented
 *     in the original SOFA source code.
 *     But it can be used for general purposes.
 * </p>
 */
public record CartesianVector(double x, double y, double z) implements Vector {
    public static final CartesianVector ZERO = new CartesianVector(0.0, 0.0, 0.0);

    public double squaredXyRadius() {
        return x * x + y * y;
    }

    public double squaredRadius() {
        return squaredXyRadius() + z * z;
    }

    public double xyRadius() {
        return Math.sqrt(squaredXyRadius());
    }

    public double modulus() {
        return Math.sqrt(squaredRadius());
    }

    public double dotXy(CartesianVector other) {
        return x * other.x + y * other.y;
    }

    public double dot(CartesianVector other) {
        return dotXy(other) + z * other.z;
    }
}
