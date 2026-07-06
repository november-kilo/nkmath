package novemberkilo.math;

import novemberkilo.util.Option;

public record PositionVelocityVector(
        PositionVector position,
        VelocityVector velocity
) {
    public PositionVelocityVector {
        position = Option.orElse(position, PositionVector.ZERO);
        velocity = Option.orElse(velocity, VelocityVector.ZERO);
    }

    /**
     * Converts spherical coordinates and rates of change to position and velocity vectors.
     *
     * @param sphericalRateOfChange the spherical coordinates and rates of change
     * @return the position and velocity vector
     */
    public static PositionVelocityVector from(SphericalRateOfChange sphericalRateOfChange) {
        double theta = sphericalRateOfChange.coordinates().theta();
        double phi = sphericalRateOfChange.coordinates().phi();
        double radius = sphericalRateOfChange.coordinates().radius();
        double thetaRate = sphericalRateOfChange.theta();
        double phiRate = sphericalRateOfChange.phi();
        double radiusRate = sphericalRateOfChange.radius();

        CartesianVector position = toPosition(theta, phi, radius);
        CartesianVector velocity = toVelocity(theta, phi, radius, thetaRate, phiRate, radiusRate, position);

        return new PositionVelocityVector(
                new PositionVector(position.x(), position.y(), position.z()),
                new VelocityVector(velocity.x(), velocity.y(), velocity.z())
        );
    }

    private static CartesianVector toPosition(double theta, double phi, double radius) {
        double xyRadius = radius * Math.cos(phi);
        return new CartesianVector(
                xyRadius * Math.cos(theta),
                xyRadius * Math.sin(theta),
                radius * Math.sin(phi)
        );
    }

    private static CartesianVector toVelocity(
            double theta, double phi, double radius,
            double thetaRate, double phiRate, double radiusRate,
            CartesianVector position
    ) {
        double cosPhi = Math.cos(phi);
        double sinPhi = Math.sin(phi);

        double xyRadiusRate = radiusRate * cosPhi - radius * phiRate * sinPhi;
        double zRate = radius * phiRate * cosPhi + radiusRate * sinPhi;

        double x = xyRadiusRate * Math.cos(theta) - position.y() * thetaRate;
        double y = xyRadiusRate * Math.sin(theta) + position.x() * thetaRate;

        return new CartesianVector(x, y, zRate);
    }
}
