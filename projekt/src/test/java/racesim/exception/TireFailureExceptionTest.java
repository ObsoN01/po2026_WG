package racesim.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy jednostkowe dla klasy TireFailureException.
 */
class TireFailureExceptionTest {

    @Test
    @DisplayName("TireFailureException może zostać utworzony z komunikatem")
    void shouldCreateWithMessage() {
        TireFailureException ex = new TireFailureException("Opona zniszczona na 75% zużycia");
        assertEquals("Opona zniszczona na 75% zużycia", ex.getMessage());
    }

    @Test
    @DisplayName("TireFailureException dziedziczy po RaceException")
    void shouldBeRaceException() {
        TireFailureException ex = new TireFailureException();
        assertTrue(ex instanceof RaceException);
    }

    @Test
    @DisplayName("TireFailureException może zostać utworzony z przyczyną")
    void shouldSupportCause() {
        ArithmeticException cause = new ArithmeticException("dzielenie przez zero");
        TireFailureException ex = new TireFailureException("awaria", cause);
        assertEquals("awaria", ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    @Test
    @DisplayName("TireFailureException może zostać utworzony domyślnie")
    void shouldCreateDefault() {
        TireFailureException ex = new TireFailureException();
        assertNotNull(ex);
    }

    @Test
    @DisplayName("TireFailureException zachowuje się jak RuntimeException")
    void shouldBeRuntimeException() {
        TireFailureException ex = new TireFailureException("zużyta opona");
        assertTrue(ex instanceof RuntimeException);
    }
}