package racesim.strategy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import racesim.engine.RaceEntry;
import racesim.model.*;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class PitStopStrategyTest {

    private Track createTrack(int totalLaps) {
        return new Track("Silverstone", 5.89, totalLaps, 90.0, 22.0,
                1.2, 2.0, 6, 0.5, 0.3, 1.0, 25.0);
    }

    private RaceEntry createEntry(TireCompound compound, double wear, double fuelKg, PitStopStrategy strategy) {
        Driver driver = new Driver("Lando Norris", 4, 88, 95, 78, 86, 88);
        CarSpecs specs = new CarSpecs("McLaren", 92, 95, 92, 89, 98);
        CarSetup setup = new CarSetup(6, compound, fuelKg);
        Car car = new Car(specs, setup, new TireSet(compound, wear), new FuelTank(110.0, fuelKg), new Random(42L));
        return new RaceEntry(driver, car, strategy);
    }

    @Test
    @DisplayName("AggressiveStrategy zjeżdża po przekroczeniu 62% zużycia i wybiera SOFT pod koniec wyścigu")
    void aggressiveShouldPitAtThresholdAndPickSoftNearEnd() {
        Track track = createTrack(50);
        AggressiveStrategy strategy = new AggressiveStrategy();
        RaceEntry entry = createEntry(TireCompound.MEDIUM, 65.0, 40.0, strategy);
        WeatherConditions dry = new WeatherConditions(0.0, 0.0, 0.0);

        // Okrążenie 36 z 50 -> zostało 15 okrążeń (<= 18) -> powinno wybrać SOFT
        PitDecision decision = strategy.decide(entry, track, TrackFlag.GREEN, dry, 36);

        assertTrue(decision.shouldPit());
        assertEquals(TireCompound.SOFT, decision.newCompound());
        assertEquals(DrivingMode.PUSH, decision.drivingMode());
    }

    @Test
    @DisplayName("ConservativeStrategy zostaje na torze przy 70% zużycia i zjeżdża dopiero >= 80%")
    void conservativeShouldWaitUntil80PercentWear() {
        Track track = createTrack(50);
        ConservativeStrategy strategy = new ConservativeStrategy();
        WeatherConditions dry = new WeatherConditions(0.0, 0.0, 0.0);

        RaceEntry at70 = createEntry(TireCompound.MEDIUM, 70.0, 60.0, strategy);
        assertFalse(strategy.decide(at70, track, TrackFlag.GREEN, dry, 20).shouldPit());

        RaceEntry at82 = createEntry(TireCompound.MEDIUM, 82.0, 60.0, strategy);
        PitDecision decision = strategy.decide(at82, track, TrackFlag.GREEN, dry, 20);
        assertTrue(decision.shouldPit());
        assertEquals(TireCompound.HARD, decision.newCompound()); // > 22 okr. do końca
        assertEquals(DrivingMode.CONSERVE, decision.drivingMode());
    }

    @Test
    @DisplayName("WeatherAdaptiveStrategy zmienia slicki na WET na mokrym torze i wraca na slicki gdy wyschnie")
    void weatherAdaptiveShouldReactToWetAndDryTrack() {
        Track track = createTrack(50);
        WeatherAdaptiveStrategy strategy = new WeatherAdaptiveStrategy();

        // Mokry tor + opony MEDIUM -> zmiana na WET
        RaceEntry onSlicks = createEntry(TireCompound.MEDIUM, 20.0, 60.0, strategy);
        WeatherConditions wet = new WeatherConditions(0.6, 1.0, 0.45);
        PitDecision toWet = strategy.decide(onSlicks, track, TrackFlag.GREEN, wet, 15);

        assertTrue(toWet.shouldPit());
        assertEquals(TireCompound.WET, toWet.newCompound());

        // Suchy tor + opony WET -> powrót na slicki
        RaceEntry onWets = createEntry(TireCompound.WET, 20.0, 60.0, strategy);
        WeatherConditions dry = new WeatherConditions(0.0, 0.0, 0.10);
        PitDecision toDry = strategy.decide(onWets, track, TrackFlag.GREEN, dry, 25);

        assertTrue(toDry.shouldPit());
        assertFalse(toDry.newCompound().isRainTire());
    }

    @Test
    @DisplayName("WeatherAdaptiveStrategy wykorzystuje tani pit-stop pod SAFETY_CAR już przy 45% zużycia")
    void weatherAdaptiveShouldPitOpportunisticallyUnderSafetyCar() {
        Track track = createTrack(50);
        WeatherAdaptiveStrategy strategy = new WeatherAdaptiveStrategy();
        RaceEntry entry = createEntry(TireCompound.MEDIUM, 45.0, 60.0, strategy);
        WeatherConditions dry = new WeatherConditions(0.0, 0.0, 0.0);

        assertFalse(strategy.decide(entry, track, TrackFlag.GREEN, dry, 20).shouldPit());
        assertTrue(strategy.decide(entry, track, TrackFlag.SAFETY_CAR, dry, 20).shouldPit());
    }

    @Test
    @DisplayName("CustomPitStopStrategy zjeżdża na zaplanowanym okrążeniu")
    void customStrategyShouldPitOnPlannedLap() {
        Track track = createTrack(50);
        CustomPitStopStrategy strategy = new CustomPitStopStrategy(
                "Plan A", 80.0, 18, TireCompound.HARD, DrivingMode.BALANCED, true, true);
        RaceEntry entry = createEntry(TireCompound.SOFT, 30.0, 70.0, strategy);
        WeatherConditions dry = new WeatherConditions(0.0, 0.0, 0.0);

        assertFalse(strategy.decide(entry, track, TrackFlag.GREEN, dry, 17).shouldPit());

        PitDecision onLap18 = strategy.decide(entry, track, TrackFlag.GREEN, dry, 18);
        assertTrue(onLap18.shouldPit());
        assertEquals(TireCompound.HARD, onLap18.newCompound());
    }

    @Test
    @DisplayName("InteractivePitStopStrategy nadpisuje strategię bazową ręcznym poleceniem tylko na jedno okrążenie")
    void interactiveDecoratorShouldOverrideOnceAndThenDelegate() {
        Track track = createTrack(50);
        PitStopStrategy base = new ConservativeStrategy();
        InteractivePitStopStrategy interactive = new InteractivePitStopStrategy(base);
        RaceEntry entry = createEntry(TireCompound.MEDIUM, 20.0, 60.0, interactive);
        WeatherConditions dry = new WeatherConditions(0.0, 0.0, 0.0);

        // Brak ręcznego rozkazu -> deleguje do Conservative (nie zjeżdża przy 20% zużycia)
        assertFalse(interactive.decide(entry, track, TrackFlag.GREEN, dry, 10).shouldPit());

        // Ręczny rozkaz pit-stopu i zmiany trybu jazdy
        interactive.requestManualPitStop(TireCompound.SOFT, 15.0);
        interactive.setManualDrivingMode(DrivingMode.PUSH);

        PitDecision manualDecision = interactive.decide(entry, track, TrackFlag.GREEN, dry, 11);
        assertTrue(manualDecision.shouldPit());
        assertEquals(TireCompound.SOFT, manualDecision.newCompound());
        assertEquals(15.0, manualDecision.fuelToAddKg(), 0.001);
        assertEquals(DrivingMode.PUSH, manualDecision.drivingMode());

        // Kolejne okrążenie -> jednorazowy pit-stop wyczyszczony, ale tryb PUSH pozostaje
        PitDecision nextLapDecision = interactive.decide(entry, track, TrackFlag.GREEN, dry, 12);
        assertFalse(nextLapDecision.shouldPit());
        assertEquals(DrivingMode.PUSH, nextLapDecision.drivingMode());
    }
}