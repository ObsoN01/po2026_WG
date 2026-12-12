package racesim.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import racesim.exception.TireFailureException;

import static org.junit.jupiter.api.Assertions.*;

class TireSetTest {

    private Track createTestTrack() {
        return new Track("Silverstone", 5.89, 52, 88.0, 21.0,
                1.2, 1.9, 6, 0.5, 0.3, 1.0, 25.0);
    }

    @Test
    @DisplayName("TireSet tworzy się z mieszanką i początkowym zużyciem")
    void shouldCreateWithCompoundAndWear() {
        TireSet tires = new TireSet(TireCompound.SOFT, 20.0);
        assertEquals(TireCompound.SOFT, tires.getCompound());
        assertEquals(20.0, tires.getWearPercent(), 0.001);
    }

    @Test
    @DisplayName("Degradacja opon zwiększa % zużycia")
    void shouldDegradeIncreaseWear() {
        TireSet tires = new TireSet(TireCompound.SOFT, 30.0);
        tires.degrade(15.0);
        assertEquals(45.0, tires.getWearPercent(), 0.001);
    }

    @Test
    @DisplayName("TireFailureException rzucany przy osiągnięciu 100% zużycia")
    void shouldThrowTireFailureAt100Percent() {
        TireSet tires = new TireSet(TireCompound.SOFT, 90.0);
        assertDoesNotThrow(() -> tires.degrade(5.0)); // 95% - jeszcze jedzie
        assertThrows(TireFailureException.class, () -> tires.degrade(5.0)); // 100% - pęka
        assertEquals(100.0, tires.getWearPercent(), 0.001);
    }

    @Test
    @DisplayName("WET jest znacznie szybsze od SOFT na mokrym torze")
    void wetShouldBeMuchFasterThanSoftOnWetTrack() {
        Track track = createTestTrack();
        WeatherConditions wetTrack = new WeatherConditions(0.8, 1.0, 0.85);

        TireSet soft = new TireSet(TireCompound.SOFT, 0.0);
        TireSet wet = new TireSet(TireCompound.WET, 0.0);

        double softPenalty = soft.calculateTimePenaltySec(wetTrack, track);
        double wetPenalty = wet.calculateTimePenaltySec(wetTrack, track);

        assertTrue(softPenalty > wetPenalty + 4.0,
                "Slicki na mokrym torze powinny tracić znacznie więcej niż opony WET");
    }

    @Test
    @DisplayName("Gwałtowny spadek tempa powyżej 70% zużycia opony (cliff)")
    void shouldHavePerformanceCliffAbove70Percent() {
        Track track = createTestTrack();
        WeatherConditions dry = new WeatherConditions(0.0, 0.0, 0.0);

        TireSet at40 = new TireSet(TireCompound.SOFT, 40.0);
        TireSet at65 = new TireSet(TireCompound.SOFT, 65.0);
        TireSet at90 = new TireSet(TireCompound.SOFT, 90.0);

        double diffBeforeCliff = at65.calculateTimePenaltySec(dry, track) - at40.calculateTimePenaltySec(dry, track);
        double diffAfterCliff = at90.calculateTimePenaltySec(dry, track) - at65.calculateTimePenaltySec(dry, track);

        assertTrue(diffAfterCliff > diffBeforeCliff * 3.0,
                "Skok kary czasowej między 65% a 90% powinien być wielokrotnie większy niż między 40% a 65%");
    }
}