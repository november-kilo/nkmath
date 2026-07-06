package novemberkilo.math;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class SphericalRateOfChangeTest {
    private static final double EPS = 1e-9;

    @Test
    void compactConstructorHandlesNullInputs() {
        var sphericalRateOfChange = new SphericalRateOfChange(null, 0.0, 0.0, 0.0);

        assertThat(sphericalRateOfChange.coordinates().theta()).isEqualTo(0.0);
        assertThat(sphericalRateOfChange.coordinates().phi()).isEqualTo(0.0);
        assertThat(sphericalRateOfChange.coordinates().radius()).isEqualTo(0.0);
        assertThat(sphericalRateOfChange.theta()).isEqualTo(0.0);
        assertThat(sphericalRateOfChange.phi()).isEqualTo(0.0);
        assertThat(sphericalRateOfChange.radius()).isEqualTo(0.0);
    }

    @Test
    void staticPositionHasZeroRates() {
        // zero velocity → zero rates
        var vector = new PositionVelocityVector(
                new PositionVector(3.0, 4.0, 0.0),
                new VelocityVector(0.0, 0.0, 0.0));

        var result = SphericalRateOfChange.from(vector);

        assertThat(result.coordinates().theta()).isCloseTo(Math.atan2(4, 3), within(EPS));
        assertThat(result.coordinates().phi()).isEqualTo(0.0);
        assertThat(result.coordinates().radius()).isEqualTo(5.0);
        assertThat(result.theta()).isEqualTo(0.0);
        assertThat(result.phi()).isEqualTo(0.0);
        assertThat(result.radius()).isEqualTo(0.0);
    }

    @Nested
    @DisplayName("isolated rates")
    // isolate rate terms using axis-aligned inputs to get exact integers
    class IsolatedRates {
        @Test
        void verticalVelocityAtEquatorIsolatesPhiRate() {
            var vector = new PositionVelocityVector(
                    new PositionVector(3.0, 4.0, 0.0),
                    new VelocityVector(0.0, 0.0, 5.0));

            var result = SphericalRateOfChange.from(vector);

            assertThat(result.coordinates().theta()).isCloseTo(Math.atan2(4, 3), within(EPS));
            assertThat(result.coordinates().phi()).isEqualTo(0.0);
            assertThat(result.coordinates().radius()).isEqualTo(5.0);
            assertThat(result.theta()).isEqualTo(0.0);
            assertThat(result.phi()).isEqualTo(1.0);
            assertThat(result.radius()).isEqualTo(0.0);
        }

        @Test
        void tangentialVelocityIsolatesThetaRate() {
            var vector = new PositionVelocityVector(
                    new PositionVector(1.0, 0.0, 0.0),
                    new VelocityVector(0.0, 1.0, 0.0));

            var result = SphericalRateOfChange.from(vector);

            assertThat(result.coordinates().theta()).isEqualTo(0.0);
            assertThat(result.coordinates().phi()).isEqualTo(0.0);
            assertThat(result.coordinates().radius()).isEqualTo(1.0);
            assertThat(result.theta()).isEqualTo(1.0);
            assertThat(result.phi()).isEqualTo(0.0);
            assertThat(result.radius()).isEqualTo(0.0);
        }

        @Test
        void radialVelocityIsolatesRadiusRate() {
            var vector = new PositionVelocityVector(
                    new PositionVector(1.0, 0.0, 0.0),
                    new VelocityVector(2.0, 0.0, 0.0));

            var result = SphericalRateOfChange.from(vector);

            assertThat(result.coordinates().theta()).isEqualTo(0.0);
            assertThat(result.coordinates().phi()).isEqualTo(0.0);
            assertThat(result.coordinates().radius()).isEqualTo(1.0);
            assertThat(result.theta()).isEqualTo(0.0);
            assertThat(result.phi()).isEqualTo(0.0);
            assertThat(result.radius()).isEqualTo(2.0);
        }

        @Test
        void combinedVelocityProducesAllThreeRatesTogether() {
            // same idea as the others, but all velocity terms are non-zero at once
            var vector = new PositionVelocityVector(
                    new PositionVector(1.0, 0.0, 0.0),
                    new VelocityVector(2.0, 1.0, 3.0));

            var result = SphericalRateOfChange.from(vector);

            assertThat(result.coordinates().theta()).isEqualTo(0.0);
            assertThat(result.coordinates().phi()).isEqualTo(0.0);
            assertThat(result.coordinates().radius()).isEqualTo(1.0);
            assertThat(result.theta()).isEqualTo(1.0);
            assertThat(result.phi()).isEqualTo(3.0);
            assertThat(result.radius()).isEqualTo(2.0);
        }
    }

    @Nested
    @DisplayName("rule 2")
    // pole → theta/td/pd zeroed, phi still computed as ±π/2
    class Rule2 {
        @Test
        void poleWithPositiveZGivesZeroThetaTdAndPd() {
            var vector = new PositionVelocityVector(
                    new PositionVector(0.0, 0.0, 5.0),
                    new VelocityVector(1.0, 2.0, 3.0));

            var result = SphericalRateOfChange.from(vector);

            assertThat(result.coordinates().theta()).isEqualTo(0.0);
            assertThat(result.coordinates().phi()).isCloseTo(Math.PI / 2, within(EPS));
            assertThat(result.coordinates().radius()).isEqualTo(5.0);
            assertThat(result.theta()).isEqualTo(0.0);
            assertThat(result.phi()).isEqualTo(0.0);
            assertThat(result.radius()).isEqualTo(3.0);
        }

        @Test
        void poleWithNegativeZGivesNegativePhiAndNegativeRadiusRate() {
            var vector = new PositionVelocityVector(
                    new PositionVector(0.0, 0.0, -5.0),
                    new VelocityVector(1.0, 2.0, 3.0));

            var result = SphericalRateOfChange.from(vector);

            assertThat(result.coordinates().theta()).isEqualTo(0.0);
            assertThat(result.coordinates().phi()).isCloseTo(-Math.PI / 2, within(EPS));
            assertThat(result.coordinates().radius()).isEqualTo(5.0);
            assertThat(result.theta()).isEqualTo(0.0);
            assertThat(result.phi()).isEqualTo(0.0);
            assertThat(result.radius()).isEqualTo(-3.0);
        }
    }

    @Nested
    @DisplayName("rule 1")
    class Rule1 {
        @Test
        void nullPositionExtrapolatesThroughVelocity() {
            var vector = new PositionVelocityVector(
                    new PositionVector(0.0, 0.0, 0.0),
                    new VelocityVector(3.0, 4.0, 5.0));

            var result = SphericalRateOfChange.from(vector);

            assertThat(result.coordinates().theta()).isCloseTo(Math.atan2(4, 3), within(EPS));
            assertThat(result.coordinates().phi()).isCloseTo(Math.atan2(5, 5), within(EPS));
            assertThat(result.coordinates().radius()).isEqualTo(0.0);
            assertThat(result.theta()).isEqualTo(0.0);
            assertThat(result.phi()).isEqualTo(0.0);
            assertThat(result.radius()).isCloseTo(Math.sqrt(50), within(EPS));
        }

        @Test
        void nullPositionAndVelocityGivesAllZeroes() {
            var vector = new PositionVelocityVector(
                    new PositionVector(0.0, 0.0, 0.0),
                    new VelocityVector(0.0, 0.0, 0.0));

            var result = SphericalRateOfChange.from(vector);

            assertThat(result.coordinates().theta()).isEqualTo(0.0);
            assertThat(result.coordinates().phi()).isEqualTo(0.0);
            assertThat(result.coordinates().radius()).isEqualTo(0.0);
            assertThat(result.theta()).isEqualTo(0.0);
            assertThat(result.phi()).isEqualTo(0.0);
            assertThat(result.radius()).isEqualTo(0.0);
        }
    }
}
