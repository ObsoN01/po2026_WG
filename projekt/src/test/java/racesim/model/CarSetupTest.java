package racesim.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CarSetupTest {

    private Track createTrack(int idealDownforce) {
        return new Track("Test Track", 5.0, 50, 85.0, 20.0,
                1.0, 2.0, idealDownforce, 0.5, 0.2, 1.0, 25.0);
    }

    @Test
    @DisplayName("CarSetup poprawnie zapisuje parametry")
    void shouldSetBasicParametersCorrectly() {
        CarSetup setup = new CarSetup(6, TireCompound.MEDIUM, 45.0);

        assertEquals(6, setup.getDownforceLevel());
        assertEquals(TireCompound.MEDIUM, setup.getStartingCompound());
        assertEquals(45.0, setup.getStartingFuelKg(), 0.001);
    }

    @Test
    @DisplayName("Błędny poziom downforce spoza 1..10 rzuca IllegalArgumentException")
    void invalidDownforceLevelShouldBeRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new CarSetup(0, TireCompound.SOFT, 30.0));
        assertThrows(IllegalArgumentException.class,
                () -> new CarSetup(11, TireCompound.SOFT, 30.0));
    }

    @Test
    @DisplayName("Paliwo startowe musi być większe od 0 i nie przekraczać pojemności baku")
    void invalidStartingFuelShouldBeRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new CarSetup(5, TireCompound.SOFT, -5.0));
        assertThrows(IllegalArgumentException.class,
                () -> new CarSetup(5, TireCompound.SOFT, 150.0));
    }

    @Test
    @DisplayName("defaultFor na mokrym torze wybiera WET i idealny docisk toru")
    void defaultForShouldChooseWetOnWetTrack() {
        Track track = createTrack(8);
        WeatherConditions wet = new WeatherConditions(0.7, 1.0, 0.8);

        CarSetup defaultSetup = CarSetup.defaultFor(track, wet);

        assertEquals(TireCompound.WET, defaultSetup.getStartingCompound());
        assertEquals(8, defaultSetup.getDownforceLevel());
    }

    @Test
    @DisplayName("defaultFor na suchym torze wybiera MEDIUM")
    void defaultForShouldChooseMediumOnDryTrack() {
        Track track = createTrack(4);
        WeatherConditions dry = new WeatherConditions(0.0, 0.0, 0.0);

        CarSetup defaultSetup = CarSetup.defaultFor(track, dry);

        assertEquals(TireCompound.MEDIUM, defaultSetup.getStartingCompound());
        assertEquals(4, defaultSetup.getDownforceLevel());
    }
}