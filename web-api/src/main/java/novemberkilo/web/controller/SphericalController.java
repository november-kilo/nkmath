package novemberkilo.web.controller;

import novemberkilo.math.PositionVelocityVector;
import novemberkilo.math.Spherical;
import novemberkilo.math.SphericalRateOfChange;
import novemberkilo.web.context.ContextWrapper;

public class SphericalController {
    private final ContextWrapper contextWrapper;

    public SphericalController(ContextWrapper contextWrapper) {
        this.contextWrapper = contextWrapper;
    }

    public Spherical getSphericalFromPosition() {
        return getSphericalRateOfChangeFromPositionVelocity().coordinates();
    }

    public SphericalRateOfChange getSphericalRateOfChangeFromPositionVelocity() {
        return SphericalRateOfChange.from(new PositionVelocityVector(
                contextWrapper.position(),
                contextWrapper.velocity()
        ));
    }
}
