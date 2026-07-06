package novemberkilo.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class OptionTest {
    @Nested
    @DisplayName("insteadOfThrowing")
    class InsteadOfThrowing {
        @Test
        void insteadOfThrowing_supplierDoesNotThrow() {
            Supplier<Double> s = () -> 42.0;

            assertThat(Option.insteadOfThrowing(s, 137.0)).isEqualTo(42.0);
        }

        @Test
        void insteadOfThrowing_supplierThrows() {
            Supplier<Double> s = () -> { throw new NullPointerException(); };

            assertThat(Option.insteadOfThrowing(s, 137.0)).isEqualTo(137.0);
        }
    }

    @Nested
    @DisplayName("zeroWhen")
    class ZeroWhen {
        @Test
        void zeroWhenSadPath() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> Option.zeroWhen(true, null))
                    .withMessage("double supplier must not be null");
        }

        @Test
        void zeroWhenConditionIsTrue() {
            assertThat(Option.zeroWhen(true, () -> 42.0)).isEqualTo(0.0);
        }

        @Test
        void zeroWhenConditionIsFalse() {
            assertThat(Option.zeroWhen(false, () -> 42.0)).isEqualTo(42.0);
        }
    }

    @Nested
    @DisplayName("orElse")
    class OrElse {
        @Test
        void orElseHappyPath() {
            assertThat(Option.orElse(null, 42)).isEqualTo(42);
        }

        @Test
        void orElseSadPath() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> Option.orElse(42, null))
                    .withMessage("alternative must not be null");
        }

        @Test
        void orElseGetHappyPath() {
            assertThat(Option.orElseGet(null, () -> 42)).isEqualTo(42);
        }

        @Test
        void orElseGetSadPath() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> Option.orElseGet(42, null))
                    .withMessage("alternative supplier must not be null");
        }
    }
}
