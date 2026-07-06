package novemberkilo.web.controller;

import novemberkilo.math.PositionVector;
import novemberkilo.math.Spherical;
import novemberkilo.math.SphericalRateOfChange;
import novemberkilo.math.VelocityVector;
import novemberkilo.web.TestHelper;
import novemberkilo.web.context.ContextWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SphericalControllerTest {
    private SphericalController controller;

    @BeforeEach
    public void runBeforeEachTest() {
        ContextWrapper contextWrapper = mock(ContextWrapper.class);
        PositionVector position = new PositionVector(1.0, 2.0, 3.0);
        VelocityVector velocity = new VelocityVector(4.0, 5.0, 6.0);
        when(contextWrapper.position()).thenReturn(position);
        when(contextWrapper.velocity()).thenReturn(velocity);

        controller = new SphericalController(contextWrapper);
    }

    @Test
    void getSphericalRateOfChangeFromPositionVelocity_returnsExpectedSphericalRateOfChange() {
        var result = controller.getSphericalRateOfChangeFromPositionVelocity();

        assertCoordinates(result.coordinates());
        assertRatesOfChange(result);
    }

    @Test
    void getSphericalFromPosition_returnsExpectedSpherical() {
        var result = controller.getSphericalFromPosition();

        assertCoordinates(result);
    }

    private static void assertCoordinates(Spherical result) {
        assertThat(result).satisfies(actual -> {
            assertThat(actual.theta()).isCloseTo(1.1071487177940904, within(TestHelper.EPS));
            assertThat(actual.phi()).isCloseTo(0.9302740141154721, within(TestHelper.EPS));
            assertThat(actual.radius()).isCloseTo(3.7416573867739413, within(TestHelper.EPS));
        });
    }

    private static void assertRatesOfChange(SphericalRateOfChange result) {
        assertThat(result).satisfies(actual -> {
            assertThat(actual.theta()).isCloseTo(-0.6, within(TestHelper.EPS));
            assertThat(actual.phi()).isCloseTo(-0.3833259389999639, within(TestHelper.EPS));
            assertThat(actual.radius()).isCloseTo(8.55235974119758, within(TestHelper.EPS));
        });
    }
}
