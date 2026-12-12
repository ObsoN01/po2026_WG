package racesim.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy jednostkowe dla klasy bazowej RaceException.
 */
class RaceExceptionTest {

    @Test
    @DisplayName("RaceException może zostać utworzony z komunikatem")
    void shouldCreateWithMessage() {
        RaceException ex = new RaceException("Błąd symulacji");
        assertEquals("Błąd symulacji", ex.getMessage());
    }

    @Test
    @DisplayName("RaceException dziedziczy po RuntimeException")
    void shouldBeRuntimeException() {
        RaceException ex = new RaceException();
        assertTrue(ex instanceof RuntimeException);
    }

    @Test
    @DisplayName("RaceException może zostać utworzony z przyczyną")
    void shouldSupportCause() {
        IllegalArgumentException cause = new IllegalArgumentException("invalid arg");
        RaceException ex = new RaceException("wrap", cause);
        assertEquals("wrap", ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    @Test
    @DisplayName("RaceException może zostać utworzony bez argumentów")
    void shouldCreateDefault() {
        RaceException ex = new RaceException();
        assertNotNull(ex.getMessage());
    }
}