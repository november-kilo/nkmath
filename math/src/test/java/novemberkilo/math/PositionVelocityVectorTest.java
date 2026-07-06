package novemberkilo.math;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class PositionVelocityVectorTest {

    private static final double EPS = 1e-9;

    @Test
    void compactConstructorHandlesNullInputs() {
        var vector = new PositionVelocityVector(null, null);

        assertThat(vector.position()).isEqualTo(PositionVector.ZERO);
        assertThat(vector.velocity()).isEqualTo(VelocityVector.ZERO);
    }

    @Test
    void noRatesGivesStaticVectorOnXAxis() {
        var spherical = new Spherical(1.0, 0.0, 0.0);
        var input = new SphericalRateOfChange(spherical, 0.0, 0.0, 0.0);

        var result = PositionVelocityVector.from(input);

        assertThat(result.position().x()).isEqualTo(1.0);
        assertThat(result.position().y()).isEqualTo(0.0);
        assertThat(result.position().z()).isEqualTo(0.0);
        assertThat(result.velocity().x()).isEqualTo(0.0);
        assertThat(result.velocity().y()).isEqualTo(0.0);
        assertThat(result.velocity().z()).isEqualTo(0.0);
    }

    @Test
    void thetaRateProducesTangentialVelocity() {
        var spherical = new Spherical(1.0, 0.0, 0.0);
        var input = new SphericalRateOfChange(spherical, 0.0, 1.0, 0.0);

        var result = PositionVelocityVector.from(input);

        assertThat(result.position().x()).isEqualTo(1.0);
        assertThat(result.position().y()).isEqualTo(0.0);
        assertThat(result.position().z()).isEqualTo(0.0);
        assertThat(result.velocity().x()).isEqualTo(0.0);
        assertThat(result.velocity().y()).isEqualTo(1.0);
        assertThat(result.velocity().z()).isEqualTo(0.0);
    }

    @Test
    void radiusRateProducesRadialVelocity() {
        var spherical = new Spherical(1.0, 0.0, 0.0);
        var input = new SphericalRateOfChange(spherical, 2.0, 0.0, 0.0);

        var result = PositionVelocityVector.from(input);

        assertThat(result.position().x()).isEqualTo(1.0);
        assertThat(result.position().y()).isEqualTo(0.0);
        assertThat(result.position().z()).isEqualTo(0.0);
        assertThat(result.velocity().x()).isEqualTo(2.0);
        assertThat(result.velocity().y()).isEqualTo(0.0);
        assertThat(result.velocity().z()).isEqualTo(0.0);
    }

    @Test
    void combinedRatesProduceCombinedVelocity() {
        var spherical = new Spherical(1.0, 2.0, 3.0);
        var input = new SphericalRateOfChange(spherical, 6.0, 4.0, 5.0);

        var result = PositionVelocityVector.from(input);

        assertThat(result.position().x()).isCloseTo(0.411982245665683, within(EPS));
        assertThat(result.position().y()).isCloseTo(-0.9001976297355174, within(EPS));
        assertThat(result.position().z()).isCloseTo(0.1411200080598672, within(EPS));
        assertThat(result.velocity().x()).isCloseTo(6.366317217574273, within(EPS));
        assertThat(result.velocity().y()).isCloseTo(-4.394857096762657, within(EPS));
        assertThat(result.velocity().z()).isCloseTo(-4.103242434643024, within(EPS));
    }

    @Test
    void phiRateAtOffAxisPositionProducesVerticalVelocity() {
        var spherical = new Spherical(5.0, Math.atan2(4, 3), 0.0);
        var input = new SphericalRateOfChange(spherical, 0.0, 0.0, 1.0);

        var result = PositionVelocityVector.from(input);

        assertThat(result.position().x()).isCloseTo(3.0, within(EPS));
        assertThat(result.position().y()).isCloseTo(4.0, within(EPS));
        assertThat(result.position().z()).isCloseTo(0.0, within(EPS));
        assertThat(result.velocity().x()).isCloseTo(0.0, within(EPS));
        assertThat(result.velocity().y()).isCloseTo(0.0, within(EPS));
        assertThat(result.velocity().z()).isCloseTo(5.0, within(EPS));
    }

    @Test
    void rightAngleThetaPlacesPositionOnYAxis() {
        var spherical = new Spherical(2.0, Math.PI / 2, 0.0);
        var input = new SphericalRateOfChange(spherical, 0.0, 0.0, 0.0);

        var result = PositionVelocityVector.from(input);

        assertThat(result.position().x()).isCloseTo(0.0, within(EPS));
        assertThat(result.position().y()).isCloseTo(2.0, within(EPS));
        assertThat(result.position().z()).isCloseTo(0.0, within(EPS));
        assertThat(result.velocity().x()).isCloseTo(0.0, within(EPS));
        assertThat(result.velocity().y()).isCloseTo(0.0, within(EPS));
        assertThat(result.velocity().z()).isCloseTo(0.0, within(EPS));
    }

    @Test
    void poleReconstructionCannotRecoverHorizontalVelocity() {
        // φ=π/2 with td=pd=0 reconstructs velocity as (0,0,rd),
        // demonstrating the horizontal velocity info lost at the pole
        // stays lost on the way back
        // (matches SphericalRateOfChange's rule 2 "indeterminate")
        var spherical = new Spherical(5.0, 0.0, Math.PI / 2);
        var input = new SphericalRateOfChange(spherical, 3.0, 0.0, 0.0);

        var result = PositionVelocityVector.from(input);

        assertThat(result.position().x()).isCloseTo(0.0, within(EPS));
        assertThat(result.position().y()).isCloseTo(0.0, within(EPS));
        assertThat(result.position().z()).isCloseTo(5.0, within(EPS));
        assertThat(result.velocity().x()).isCloseTo(0.0, within(EPS));
        assertThat(result.velocity().y()).isCloseTo(0.0, within(EPS));
        assertThat(result.velocity().z()).isCloseTo(3.0, within(EPS));
    }
}
