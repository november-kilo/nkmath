package novemberkilo.util;

import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

public final class Option {
    private Option() {}

    /**
     * If the value supplier throws an exception, return the alternative value.
     * @param valueSupplier the value supplier
     * @param alternative the alternative value
     * @return the value or the alternative value
     * @param <T> the type of the value
     */
    public static <T> T insteadOfThrowing(Supplier<T> valueSupplier, T alternative) {
        try {
            return valueSupplier.get();
        } catch (Exception e) {
            return alternative;
        }
    }

    /**
     * If the condition is true, return 0.0, otherwise return the value supplied by the double supplier.
     * @param condition the condition
     * @param doubleSupplier the double supplier
     * @return the value or 0.0
     */
    public static double zeroWhen(boolean condition, DoubleSupplier doubleSupplier) {
        if (doubleSupplier == null) {
            throw new IllegalArgumentException("double supplier must not be null");
        }

        return condition ? 0.0 : doubleSupplier.getAsDouble();
    }

    /**
     * If the value is null, return the alternative value.
     * @param value the value
     * @param alternative the alternative value
     * @return the value or the alternative value
     * @param <T> the type of the value
     */
    public static <T> T orElse(T value, T alternative) {
        if (alternative == null) {
            throw new IllegalArgumentException("alternative must not be null");
        }

        return value != null ? value : alternative;
    }

    /**
     * If the value is null, return the value supplied by the alternative supplier.
     * @param value the value
     * @param alternative the alternative supplier
     * @return the value or the alternative value
     * @param <T> the type of the value
     */
    public static <T> T orElseGet(T value, Supplier<T> alternative) {
        if (alternative == null) {
            throw new IllegalArgumentException("alternative supplier must not be null");
        }
        return value != null ? value : alternative.get();
    }
}
