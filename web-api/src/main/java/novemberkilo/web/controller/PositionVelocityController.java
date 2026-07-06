package novemberkilo.web.controller;

import novemberkilo.math.PositionVector;
import novemberkilo.math.PositionVelocityVector;
import novemberkilo.web.context.ContextWrapper;

public class PositionVelocityController {
    private final ContextWrapper contextWrapper;

    public PositionVelocityController(ContextWrapper contextWrapper) {
        this.contextWrapper = contextWrapper;
    }

    public PositionVector getPositionFromSpherical() {
        return getPositionVelocityFromSphericalRateOfChange().position();
    }

    public PositionVelocityVector getPositionVelocityFromSphericalRateOfChange() {
        return PositionVelocityVector.from(contextWrapper.sphericalRateOfChange());
    }
}
