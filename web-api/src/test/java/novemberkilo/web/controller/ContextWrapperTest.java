package novemberkilo.web.controller;

import io.javalin.http.Context;
import novemberkilo.math.PositionVector;
import novemberkilo.math.Spherical;
import novemberkilo.math.SphericalRateOfChange;
import novemberkilo.math.VelocityVector;
import novemberkilo.web.TestHelper;
import novemberkilo.web.context.ContextWrapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.mockito.Mockito.mock;

class ContextWrapperTest {
    @Test
    void compactConstructorThrowsOnNullInput() {
        assertThatNullPointerException()
                .isThrownBy(() -> new ContextWrapper(null))
                .withMessage("context must not be null");
    }

    @Nested
    @DisplayName("position")
    class Position {
        @Test
        void positionHappyPath() {
            Context context = mock(Context.class);
            var wrapper = new ContextWrapper(context);
            double px = 1.0;
            double py = 2.0;
            double pz = 3.0;
            Map.of("px", px, "py", py, "pz", pz)
                    .forEach((k, v) -> TestHelper.stubDoublePathParam(context, k, v));


            assertThat(wrapper.position()).isEqualTo(new PositionVector(px, py, pz));
        }

        @Test
        void positionParameterIsMissing() {
            Context context = mock(Context.class);
            var wrapper = new ContextWrapper(context);
            double px = 1.0;
            Map.of("px", px).forEach((k, v) -> TestHelper.stubDoublePathParam(context, k, v));

            assertThat(wrapper.position()).isEqualTo(new PositionVector(px, 0.0, 0.0));
        }
    }

    @Nested
    @DisplayName("velocity")
    class Velocity {
        @Test
        void velocityHappyPath() {
            Context context = mock(Context.class);
            var wrapper = new ContextWrapper(context);
            double vx = 1.0;
            double vy = 2.0;
            double vz = 3.0;
            Map.of("vx", vx, "vy", vy, "vz", vz)
                    .forEach((k, v) -> TestHelper.stubDoublePathParam(context, k, v));


            assertThat(wrapper.velocity()).isEqualTo(new VelocityVector(vx, vy, vz));
        }

        @Test
        void velocityParameterIsMissing() {
            Context context = mock(Context.class);
            var wrapper = new ContextWrapper(context);
            double vx = 1.0;
            Map.of("vx", vx).forEach((k, v) -> TestHelper.stubDoublePathParam(context, k, v));

            assertThat(wrapper.velocity()).isEqualTo(new VelocityVector(vx, 0.0, 0.0));
        }
    }

    @Nested
    @DisplayName("spherical rate of change")
    class SphericalRateOfChangeTests {
        @Test
        void sphericalRateOfChangeHappyPath() {
            Context context = mock(Context.class);
            var wrapper = new ContextWrapper(context);
            double theta = 1.0;
            double phi = 2.0;
            double radius = 3.0;
            double dradius = 4.0;
            double dtheta = 5.0;
            double dphi = 6.0;
            Map.of("theta", theta, "phi", phi, "radius", radius, "dradius", dradius, "dtheta", dtheta, "dphi", dphi)
                    .forEach((k, v) -> TestHelper.stubDoublePathParam(context, k, v));
            Spherical spherical = new Spherical(radius, theta, phi);

            assertThat(wrapper.sphericalRateOfChange()).isEqualTo(new SphericalRateOfChange(spherical, dradius, dtheta, dphi));
        }

        @Test
        void sphericalRateOfChangeParameterIsMissing() {
            Context context = mock(Context.class);
            var wrapper = new ContextWrapper(context);
            double theta = 1.0;
            double phi = 2.0;
            double dphi = 3.0;
            Map.of("theta", theta, "phi", phi, "dphi", dphi).forEach((k, v) -> TestHelper.stubDoublePathParam(context, k, v));
            Spherical spherical = new Spherical(0.0, theta, phi);

            assertThat(wrapper.sphericalRateOfChange()).isEqualTo(new SphericalRateOfChange(spherical, 0.0, 0.0, dphi));
        }
    }
}
