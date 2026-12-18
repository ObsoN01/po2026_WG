package racesim.engine;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import racesim.model.*;
import racesim.strategy.AggressiveStrategy;

import static org.junit.jupiter.api.Assertions.*;

class RaceEntryTest {

    private RaceEntry createEntry() {
        Driver driver = new Driver("Max Verstappen", 1, 92, 89, 89, 92, 88);
        CarSpecs specs = new CarSpecs("Red Bull Racing", 93, 94, 91, 90, 97);
        CarSetup setup = new CarSetup(5, TireCompound.MEDIUM, 80.0);
        return new RaceEntry(driver, new Car(specs, setup), new AggressiveStrategy());
    }

    @Test
    @DisplayName("recordLap aktualizuje liczbę okrążeń, czas łączny i czas ostatniego okrążenia")
    void recordLapShouldUpdateStats() {
        RaceEntry entry = createEntry();
        entry.recordLap(82.5);
        entry.recordLap(81.2);

        assertEquals(2, entry.getCompletedLaps());
        assertEquals(163.7, entry.getTotalTimeSec(), 0.001);
        assertEquals(81.2, entry.getLastLapTimeSec(), 0.001);
        assertTrue(entry.isActive());
    }

    @Test
    @DisplayName("markRetired dezaktywuje zawodnika i zapisuje powód DNF")
    void markRetiredShouldSetDnfStatus() {
        RaceEntry entry = createEntry();
        entry.markRetired(CarStatus.DNF_FUEL, "Brak paliwa");

        assertFalse(entry.isActive());
        assertEquals(CarStatus.DNF_FUEL, entry.getStatus());
        assertEquals("Brak paliwa", entry.getDnfReason());
    }
}