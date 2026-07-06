package novemberkilo.math;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SphericalTest {
    @Test
    void zeroConstant() {
        var vector = Spherical.ZERO;

        assertThat(vector.radius()).isEqualTo(0.0);
        assertThat(vector.theta()).isEqualTo(0.0);
        assertThat(vector.phi()).isEqualTo(0.0);
    }
}
