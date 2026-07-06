package novemberkilo.math;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CartesianVectorTest {
    private final CartesianVector cartesianVector = new CartesianVector(2.0, 4.0, 6.0);
    private final CartesianVector other = new CartesianVector(3.0, 5.0, 7.0);

    @Test
    void zeroConstantIsCorrect() {
        var vector = CartesianVector.ZERO;

        assertThat(vector.x()).isEqualTo(0.0);
        assertThat(vector.y()).isEqualTo(0.0);
        assertThat(vector.z()).isEqualTo(0.0);
    }

    @Test
    void squaredXyRadiusReturnsCorrectDoubleValue() {
        assertThat(cartesianVector.squaredXyRadius()).isEqualTo(20.0);
    }

    @Test
    void xyRadiusReturnsCorrectDoubleValue() {
        assertThat(cartesianVector.xyRadius()).isEqualTo(Math.sqrt(20.0));
    }

    @Test
    void squaredRadiusIncludesThirdComponent() {
        assertThat(cartesianVector.squaredRadius()).isEqualTo(56.0);
    }

    @Test
    void modulusReturnsCorrectDoubleValue() {
        assertThat(cartesianVector.modulus()).isEqualTo(Math.sqrt(56.0));
    }

    @Test
    void dotXyReturnsCorrectDoubleValue() {
        assertThat(cartesianVector.dotXy(other)).isEqualTo(26.0);
    }

    @Test
    void dotReturnsCorrectDoubleValue() {
        assertThat(cartesianVector.dot(other)).isEqualTo(68.0);
    }
}
