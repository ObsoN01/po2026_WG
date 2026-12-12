package racesim.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testy jednostkowe dla klasy CrashException.
 */
class CrashExceptionTest {

    @Test
    @DisplayName("CrashException może zostać utworzony z komunikatem")
    void shouldCreateWithMessage() {
        CrashException ex = new CrashException("Rozbicie na głównej prostej");
        assertEquals("Rozbicie na głównej prostej", ex.getMessage());
    }

    @Test
    @DisplayName("CrashException dziedziczy po RaceException")
    void shouldBeRaceException() {
        CrashException ex = new CrashException();
        assertTrue(ex instanceof RaceException);
    }

    @Test
    @DisplayName("CrashException może zostać utworzony z przyczyną")
    void shouldSupportCause() {
        IllegalStateException cause = new IllegalStateException("bad car state");
        CrashException ex = new CrashException("wypadek", cause);
        assertEquals("wypadek", ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    @Test
    @DisplayName("CrashException może zostać utworzony domyślnie")
    void shouldCreateDefault() {
        CrashException ex = new CrashException();
        assertNotNull(ex);
    }

    @Test
    @DisplayName("CrashException zachowuje się jak RuntimeException")
    void shouldBeRuntimeException() {
        CrashException ex = new CrashException("wypadek kolizyjny");
        assertTrue(ex instanceof RuntimeException);
    }
}