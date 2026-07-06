package novemberkilo.web.context;

import io.javalin.http.Context;
import novemberkilo.math.PositionVector;
import novemberkilo.math.Spherical;
import novemberkilo.math.SphericalRateOfChange;
import novemberkilo.math.VelocityVector;
import novemberkilo.util.Option;

import java.util.Objects;

public record ContextWrapper(Context context) {
    public ContextWrapper {
        Objects.requireNonNull(context, "context must not be null");
    }

    public PositionVector position() {
        double x = getDouble("px");
        double y = getDouble("py");
        double z = getDouble("pz");
        return new PositionVector(x, y, z);
    }

    public VelocityVector velocity() {
        double x = getDouble("vx");
        double y = getDouble("vy");
        double z = getDouble("vz");
        return new VelocityVector(x, y, z);
    }

    public SphericalRateOfChange sphericalRateOfChange() {
        var spherical = new Spherical(getDouble("radius"), getDouble("theta"), getDouble("phi"));
        double dr = getDouble("dradius");
        double dtheta = getDouble("dtheta");
        double dphi = getDouble("dphi");
        return new SphericalRateOfChange(spherical, dr, dtheta, dphi);
    }

    private double getDouble(String key) {
        return Option.insteadOfThrowing(
                () -> context.pathParamAsClass(key, Double.class).get(),
                0.0
        );
    }
}
