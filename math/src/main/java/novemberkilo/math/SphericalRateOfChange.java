package novemberkilo.math;

import novemberkilo.util.Option;

/**
 * Represents the rate of change of spherical coordinates.
 *
 * @param coordinates the spherical coordinates
 * @param radius      the rate of change of radius
 * @param theta       the rate of change of theta
 * @param phi         the rate of change of phi
 */
public record SphericalRateOfChange( // this is a weird shape
                                     Spherical coordinates,
                                     double radius,
                                     double theta,
                                     double phi
) {
    /**
     * Validates the coordinates and sets them to zero if null.
     */
    public SphericalRateOfChange {
        coordinates = Option.orElse(coordinates, Spherical.ZERO);
    }

    /**
     * <p>
     *     Converts position and velocity vectors to spherical coordinates
     *     and their rates of change.
     *     This implmentation is based on the SOFA function {@code iauPv2s},
     *     and follows the rules of that function.
     * </p>
     * <p>
     *     Rules:
     *     <ol>
     *         <li>
     *             If the position part of pv is null, theta, phi, td, and pd
     *             are indeterminate.  This is handled by extrapolating the
     *             position through unit time by using the velocity part of
     *             pv.  This moves the origin without changing the direction
     *             of the velocity component.  If the position and velocity
     *             components of pv are both null, zeroes are returned for all
     *             six results.
     *         </li>
     *         <li>
     *             If the position is a pole, theta, td, and pd are indeterminate.
     *             In such cases zeroes are returned for all three.
     *         </li>
     *     </ol>
     * </p>
     *
     * @param pv the position and velocity vector
     * @return the spherical coordinates and rates of change
     */
    public static SphericalRateOfChange from(PositionVelocityVector pv) {
        double x = pv.position().x();
        double y = pv.position().y();
        double z = pv.position().z();
        double xd = pv.velocity().x();
        double yd = pv.velocity().y();
        double zd = pv.velocity().z();

        SphericalState state = computeSpherical(x, y, z, xd, yd, zd);
        Spherical spherical = new Spherical(state.radius(), state.theta(), state.phi());
        return new SphericalRateOfChange(spherical, state.radiusRate(), state.thetaRate(), state.phiRate());
    }

    private static SphericalState computeSpherical(double x, double y, double z, double xd, double yd, double zd) {
        CartesianVector position = new CartesianVector(x, y, z);
        CartesianVector velocity = new CartesianVector(xd, yd, zd);
        double radius = position.modulus();

        /* If the position is the null vector, extrapolate through unit time using the velocity. */
        CartesianVector effectivePosition = radius == 0.0 ? velocity : position;

        double xyRadius = effectivePosition.xyRadius();
        boolean atPole = effectivePosition.squaredXyRadius() == 0.0;

        double theta = Option.zeroWhen(atPole, () -> Math.atan2(effectivePosition.y(), effectivePosition.x()));
        double phi = Option.zeroWhen(atPole && effectivePosition.z() == 0.0, () -> Math.atan2(effectivePosition.z(), xyRadius));
        double thetaRate = Option.zeroWhen(atPole, () -> thetaRate(effectivePosition, velocity));
        double phiRate = Option.zeroWhen(atPole, () -> phiRate(effectivePosition, velocity, xyRadius));
        double radiusRate = radiusRate(effectivePosition, velocity);

        return new SphericalState(theta, phi, radius, thetaRate, phiRate, radiusRate);
    }

    private static double thetaRate(CartesianVector position, CartesianVector velocity) {
        return (position.x() * velocity.y() - position.y() * velocity.x()) / position.squaredXyRadius();
    }

    private static double phiRate(CartesianVector position, CartesianVector velocity, double xyRadius) {
        double positionVelocityDotXy = position.dotXy(velocity);
        return (velocity.z() * position.squaredXyRadius() - position.z() * positionVelocityDotXy)
                / (position.squaredRadius() * xyRadius);
    }

    private static double radiusRate(CartesianVector position, CartesianVector velocity) {
        double modulus = position.modulus();
        return Option.zeroWhen(modulus == 0.0, () -> position.dot(velocity) / modulus);
    }

    private record SphericalState(
            double theta,
            double phi,
            double radius,
            double thetaRate,
            double phiRate,
            double radiusRate
    ) {}
}
