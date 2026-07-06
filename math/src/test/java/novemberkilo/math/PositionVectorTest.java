package novemberkilo.math;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PositionVectorTest {
    @Test
    void zeroConstant() {
        var vector = PositionVector.ZERO;

        assertThat(vector.x()).isEqualTo(0.0);
        assertThat(vector.y()).isEqualTo(0.0);
        assertThat(vector.z()).isEqualTo(0.0);
    }
}
