package novemberkilo.web;

import io.javalin.http.Context;
import io.javalin.validation.Validator;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestHelper {
    private TestHelper() {}

    public static double EPS = 1e-9;

    public static void stubDoublePathParam(Context context, String key, double value) {
        Validator<Double> validator = mockValidator(value);
        when(context.pathParamAsClass(key, Double.class)).thenReturn(validator);
    }

    @SuppressWarnings("unchecked")
    private static <T> Validator<T> mockValidator(T value) {
        Validator<T> validator = mock(Validator.class);
        when(validator.get()).thenReturn(value);
        return validator;
    }
}
