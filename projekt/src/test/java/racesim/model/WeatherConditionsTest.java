package racesim.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WeatherConditionsTest {

    @Test
    @DisplayName("Wartości są ograniczane do przedziału [0.0, 1.0]")
    void valuesShouldBeClampedToRange() {
        // Przekroczenie górnej granicy
        WeatherConditions wc = new WeatherConditions(1.5, 1.5, 1.5);
        assertEquals(1.0, wc.getRainIntensity(), "rainIntensity powinien być ograniczony do 1.0");
        assertEquals(1.0, wc.getRainCoverage(), "rainCoverage powinien być ograniczony do 1.0");
        assertEquals(1.0, wc.getTrackWetness(), "trackWetness powinien być ograniczony do 1.0");

        // Przekroczenie dolnej granicy
        WeatherConditions wc2 = new WeatherConditions(-0.5, -0.2, -0.8);
        assertEquals(0.0, wc2.getRainIntensity(), "rainIntensity powinien być ograniczony do 0.0");
        assertEquals(0.0, wc2.getRainCoverage(), "rainCoverage powinien być ograniczony do 0.0");
        assertEquals(0.0, wc2.getTrackWetness(), "trackWetness powinien być ograniczony do 0.0");
    }

    @Test
    @DisplayName("Przy opadach (rainIntensity > 0 i rainCoverage > 0) tor staje się bardziej mokry")
    void trackShouldGetWetterWithRain() {
        WeatherConditions wc = new WeatherConditions(0.5, 0.5, 0.2); // połowa intensywności, połowa pokrycia, suchy asfalt

        double before = wc.getTrackWetness();
        wc.updateTrackWetnessForLap();
        double after = wc.getTrackWetness();

        assertTrue(after > before,
            "Gdy pada (rainIntensity > 0 i rainCoverage > 0), tor powinien stać się bardziej mokry");
        assertTrue(after <= 1.0, "trackWetness nie powinien przekroczyć 1.0");
    }

    @Test
    @DisplayName("Przy braku opadów (rainIntensity == 0) tor schnie")
    void trackShouldDryWhenNoRain() {
        WeatherConditions wc = new WeatherConditions(0.0, 0.5, 0.8); // suchy deszcz ale bez intensywności - suchy asfalt

        double before = wc.getTrackWetness();
        wc.updateTrackWetnessForLap();
        double after = wc.getTrackWetness();

        assertTrue(after < before,
            "Gdy nie pada (rainIntensity == 0), trackWetness powinien spaść (wysuszenie)");
        assertTrue(after >= 0.0, "trackWetness nie powinien spaść poniżej 0.0");
        // Spadek powinien wynosić ok. 0.10
        assertTrue(after >= before - 0.11 && after <= before - 0.09,
            "Tor powinien schnieć o ok. 0.10 na okrążenie");
    }

    @Test
    @DisplayName("Gdy deszcz kończy się (intensity spada do 0), tor zaczyna schnieć")
    void trackShouldStartDryingWhenRainStops() {
        WeatherConditions wc = new WeatherConditions(0.6, 0.7, 0.9); // mokry asfalt, pada strongly

        // Najpierw kilka okrążeń z deszczem
        for (int i = 0; i < 3; i++) {
            wc.updateTrackWetnessForLap();
        }

        // Teraz deszcz przestaje
        wc.setRainIntensity(0.0);

        double before = wc.getTrackWetness();
        wc.updateTrackWetnessForLap();
        double after = wc.getTrackWetness();

        assertTrue(after < before,
            "Gdy deszcz przestaje, tor powinien zaczynać schnieć");
    }

    @Test
    @DisplayName("Zachowanie przy rainCoverage == 0 (pada ale nie na całym torze)")
    void shouldHandlePartialCoverage() {
        WeatherConditions wc = new WeatherConditions(0.8, 0.0, 0.1); // silny deszcz ale na 0% toru

        double before = wc.getTrackWetness();
        wc.updateTrackWetnessForLap();
        double after = wc.getTrackWetness();

        // Gdy rainCoverage == 0, trackWetness nie powinien rosnąć od deszczu
        // (choć może spaść przez suszenie)
        assertTrue(after >= before - 0.11 && after <= before + 0.01,
            "Gdy deszcz nie pokrywa toru (rainCoverage == 0), wilgotność nie powinna gwałtownie rosnąć");
    }
}