package racesim.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy jednostkowe dla klasy OutOfFuelException.
 */
class OutOfFuelExceptionTest {

    @Test
    @DisplayName("OutOfFuelException może zostać utworzony z komunikatem")
    void shouldCreateWithMessage() {
        OutOfFuelException ex = new OutOfFuelException("Paliwo zakończone na 10 okrążeniu");
        assertEquals("Paliwo zakończone na 10 okrążeniu", ex.getMessage());
    }

    @Test
    @DisplayName("OutOfFuelException dziedziczy po RaceException")
    void shouldBeRaceException() {
        OutOfFuelException ex = new OutOfFuelException();
        assertTrue(ex instanceof RaceException);
    }

    @Test
    @DisplayName("OutOfFuelException może zostać utworzony z przyczyną")
    void shouldSupportCause() {
        NullPointerException cause = new NullPointerException("null fuel tank");
        OutOfFuelException ex = new OutOfFuelException("brak danych", cause);
        assertEquals("brak danych", ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    @Test
    @DisplayName("OutOfFuelException może zostać utworzony domyślnie")
    void shouldCreateDefault() {
        OutOfFuelException ex = new OutOfFuelException();
        assertNotNull(ex);
    }

    @Test
    @DisplayName("OutOfFuelException zachowuje się jak RuntimeException")
    void shouldBeRuntimeException() {
        OutOfFuelException ex = new OutOfFuelException("brak paliwa");
        assertTrue(ex instanceof RuntimeException);
    }
}