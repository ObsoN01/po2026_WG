package racesim.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrackTest {

    @Test
    @DisplayName("Cieplejszy tor daje wyższe getDryingRate")
    void warmerTrackShouldHaveHigherDryingRate() {
        Track coldTrack = new Track("Spa", 7.0, 44, 106.0, 22.0,
                1.1, 2.2, 5, 0.4, 0.5, 1.1, 15.0);
        Track hotTrack = new Track("Bahrajn", 5.4, 57, 92.0, 21.0,
                1.3, 1.9, 6, 0.3, 0.05, 1.0, 42.0);

        assertTrue(hotTrack.getDryingRate() > coldTrack.getDryingRate(),
                "Cieplejszy tor powinien schnąć szybciej");
    }

    @Test
    @DisplayName("Track poprawnie zapisuje podstawowe parametry")
    void shouldSetBasicParametersCorrectly() {
        Track track = new Track("Monza", 5.79, 53, 81.0, 23.0,
                0.85, 2.0, 2, 0.3, 0.15, 1.0, 35.0);

        assertEquals("Monza", track.getName());
        assertEquals(5.79, track.getLengthKm(), 0.001);
        assertEquals(53, track.getTotalLaps());
        assertEquals(81.0, track.getBaseLapTimeSec(), 0.001);
        assertEquals(23.0, track.getPitStopLossSec(), 0.001);
        assertEquals(0.85, track.getTireWearFactor(), 0.001);
        assertEquals(2, track.getIdealDownforce());
        assertEquals(0.15, track.getRainChance(), 0.001);
        assertEquals(35.0, track.getTrackTemperatureC(), 0.001);
    }

    @Test
    @DisplayName("Błędna liczba okrążeń lub ujemna długość rzuca IllegalArgumentException")
    void invalidTrackParametersShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
                new Track("Bad Track", 5.0, -1, 90.0, 20.0, 1.0, 2.0, 5, 0.5, 0.0, 1.0, 20.0));
        assertThrows(IllegalArgumentException.class, () ->
                new Track("Bad Track", -2.0, 20, 90.0, 20.0, 1.0, 2.0, 5, 0.5, 0.0, 1.0, 20.0));
        assertThrows(IllegalArgumentException.class, () ->
                new Track("   ", 5.0, 20, 90.0, 20.0, 1.0, 2.0, 5, 0.5, 0.0, 1.0, 20.0));
    }
}