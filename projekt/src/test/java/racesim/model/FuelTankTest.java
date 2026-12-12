package racesim.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import racesim.exception.OutOfFuelException;

class FuelTankTest {

    @Test
    @DisplayName("FuelTank tworzy się z pojemnością i aktualnym stanem")
    void shouldCreateWithCapacityAndCurrent() {
        FuelTank tank = new FuelTank(100.0, 50.0);
        assertEquals(100.0, tank.getCapacityKg(), 0.01);
        assertEquals(50.0, tank.getCurrentKg(), 0.01);
    }

    @Test
    @DisplayName("Spalanie paliwa podczas jazdy")
    void shouldConsumeFuelDuringDriving() {
        FuelTank tank = new FuelTank(100.0, 80.0);

        // Symulacja spalania ok. 2kg na okrążenie
        tank.consume(2.0);
        assertEquals(78.0, tank.getCurrentKg(), 0.01);
    }

    @Test
    @DisplayName("OutOfFuelException rzucany przy 0 kg paliwa")
    void shouldThrowOutOfFuelAtZeroKg() {
        FuelTank tank = new FuelTank(50.0, 0.0);
        assertThrows(OutOfFuelException.class, tank::getWeightPenaltySec);
    }

    @Test
    @DisplayName("Tankowanie nie przekracza pojemności baku")
    void shouldNotOverflowWhenRefueling() {
        FuelTank tank = new FuelTank(100.0, 80.0);
        tank.refuel(30.0); // próba doładowania 30kg do 80kg = 110kg łącznie

        assertEquals(100.0, tank.getCurrentKg(), 0.01); // powinno być ograniczone do 100kg
    }

    @Test
    @DisplayName("Większa kara czasowa za cięższy bak")
    void shouldHaveHigherPenaltyForMoreFuel() {
        FuelTank lightTank = new FuelTank(50.0, 25.0);
        FuelTank heavyTank = new FuelTank(50.0, 75.0);

        double lightPenalty = lightTank.getWeightPenaltySec();
        double heavyPenalty = heavyTank.getWeightPenaltySec();

        // Cięższy bak powinien generować większą karę czasu
        assertTrue(heavyPenalty > lightPenalty,
                "Cięższy bak (75kg) powinien mieć większą karę niż lżejszy (25kg)");
    }

    @Test
    @DisplayName("Puste paliwo w beginingu rzuca wyjątek")
    void shouldThrowOutOfFuelOnEmptyStart() {
        FuelTank tank = new FuelTank(10.0, 0.0);
        try {
            tank.getWeightPenaltySec();
            fail("Powinien zostać rzucony OutOfFuelException");
        } catch (OutOfFuelException e) {
            // Expected
        }
    }
}