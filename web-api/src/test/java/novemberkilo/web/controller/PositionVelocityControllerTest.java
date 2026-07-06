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

class PositionVelocityControllerTest {
    private PositionVelocityController controller;

    @BeforeEach
    public void runBeforeEachTest() {
        ContextWrapper contextWrapper = mock(ContextWrapper.class);
        SphericalRateOfChange sphericalRateOfChange = new SphericalRateOfChange(new Spherical(1.0, 2.0, 3.0), 6.0, 4.0, 5.0);
        when(contextWrapper.sphericalRateOfChange()).thenReturn(sphericalRateOfChange);

        controller = new PositionVelocityController(contextWrapper);
    }

    @Test
    void getPositionVelocityFromSphericalRateOfChange_returnsExpectedPositionVelocity() {
        var result = controller.getPositionVelocityFromSphericalRateOfChange();

        assertPosition(result.position());
        assertVelocity(result.velocity());
    }

    @Test
    void getPositionFromSpherical_returnsExpectedPosition() {
        var result = controller.getPositionFromSpherical();

        assertPosition(result);
    }

    private static void assertVelocity(VelocityVector result) {
        assertThat(result).satisfies(actual -> {
            assertThat(actual.x()).isCloseTo(6.366317217574273, within(TestHelper.EPS));
            assertThat(actual.y()).isCloseTo(-4.394857096762657, within(TestHelper.EPS));
            assertThat(actual.z()).isCloseTo(-4.103242434643024, within(TestHelper.EPS));
        });
    }

    private static void assertPosition(PositionVector result) {
        assertThat(result).satisfies(actual -> {
            assertThat(actual.x()).isCloseTo(0.411982245665683, within(TestHelper.EPS));
            assertThat(actual.y()).isCloseTo(-0.9001976297355174, within(TestHelper.EPS));
            assertThat(actual.z()).isCloseTo(0.1411200080598672, within(TestHelper.EPS));
        });
    }
}
