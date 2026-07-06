package novemberkilo.math;

/**
 * Represents a vector in 3D space.
 * When looking top-down:
 * the x-axis points right, the y-axis points up, and the z-axis points out of the screen.
 */
public interface Vector {
    default double x() {
        return 0.0;
    }

    default double y() {
        return 0.0;
    }

    default double z() {
        return 0.0;
    }
}
