package racesim.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy jednostkowe dla klasy MechanicalFailureException.
 */
class MechanicalFailureExceptionTest {

    @Test
    @DisplayName("MechanicalFailureException może zostać utworzony z komunikatem")
    void shouldCreateWithMessage() {
        MechanicalFailureException ex = new MechanicalFailureException("Awaria silnika na okrążeniu 23");
        assertEquals("Awaria silnika na okrążeniu 23", ex.getMessage());
    }

    @Test
    @DisplayName("MechanicalFailureException dziedziczy po RaceException")
    void shouldBeRaceException() {
        MechanicalFailureException ex = new MechanicalFailureException();
        assertTrue(ex instanceof RaceException);
    }

    @Test
    @DisplayName("MechanicalFailureException może zostać utworzony z przyczyną")
    void shouldSupportCause() {
        NullPointerException cause = new NullPointerException("missing part");
        MechanicalFailureException ex = new MechanicalFailureException("awaria mechaniczna", cause);
        assertEquals("awaria mechaniczna", ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    @Test
    @DisplayName("MechanicalFailureException może zostać utworzony domyślnie")
    void shouldCreateDefault() {
        MechanicalFailureException ex = new MechanicalFailureException();
        assertNotNull(ex);
    }

    @Test
    @DisplayName("MechanicalFailureException zachowuje się jak RuntimeException")
    void shouldBeRuntimeException() {
        MechanicalFailureException ex = new MechanicalFailureException("awaria");
        assertTrue(ex instanceof RuntimeException);
    }
}