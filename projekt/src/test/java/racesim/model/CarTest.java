package racesim.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import racesim.strategy.DrivingMode;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class CarTest {

    private Track createTestTrack() {
        return new Track("Test Track", 5.0, 60, 90.0, 20.0,
                1.0, 2.0, 5, 0.5, 0.1, 1.0, 28.0);
    }

    private Driver createTestDriver() {
        return new Driver("Test Driver", 1, 90, 90, 90, 90, 90);
    }

    private CarSpecs createTestSpecs() {
        return new CarSpecs("Team", 90, 90, 90, 90, 99);
    }

    @Test
    @DisplayName("driveLap zużywa paliwo i opony")
    void shouldConsumeFuelAndWearTiresOnLap() {
        CarSetup setup = new CarSetup(5, TireCompound.MEDIUM, 30.0);
        Car car = new Car(
                createTestSpecs(),
                setup,
                new TireSet(TireCompound.MEDIUM, 15.0),
                new FuelTank(50.0, 30.0),
                new Random(42L)
        );
        WeatherConditions dry = new WeatherConditions(0.0, 0.0, 0.0);

        double initialFuel = car.getFuelTank().getCurrentKg();
        double initialWear = car.getTireSet().getWearPercent();

        double lapTime = car.driveLap(createTestTrack(), createTestDriver(),
                DrivingMode.BALANCED, TrackFlag.GREEN, dry);

        assertTrue(lapTime > 50.0 && lapTime < 120.0);
        assertTrue(car.getFuelTank().getCurrentKg() < initialFuel, "driveLap powinien zużyć paliwo");
        assertTrue(car.getTireSet().getWearPercent() > initialWear, "driveLap powinien zwiększyć zużycie opon");
    }

    @Test
    @DisplayName("PUSH daje szybszy czas, ale większe zużycie niż CONSERVE")
    void pushShouldBeFasterButWearMoreThanConserve() {
        CarSetup setup = new CarSetup(5, TireCompound.SOFT, 40.0);
        CarSpecs specs = createTestSpecs();
        Track track = createTestTrack();
        Driver driver = createTestDriver();
        WeatherConditions dry = new WeatherConditions(0.0, 0.0, 0.0);

        Car carPush = new Car(specs, setup,
                new TireSet(TireCompound.SOFT, 10.0), new FuelTank(50.0, 40.0), new Random(42L));
        Car carConserve = new Car(specs, setup,
                new TireSet(TireCompound.SOFT, 10.0), new FuelTank(50.0, 40.0), new Random(42L));

        double timePush = carPush.driveLap(track, driver, DrivingMode.PUSH, TrackFlag.GREEN, dry);
        double timeConserve = carConserve.driveLap(track, driver, DrivingMode.CONSERVE, TrackFlag.GREEN, dry);

        assertTrue(timePush < timeConserve, "Tryb PUSH powinien dawać szybszy czas niż CONSERVE");
        assertTrue(carPush.getTireSet().getWearPercent() > carConserve.getTireSet().getWearPercent(),
                "Tryb PUSH powinien powodować większe zużycie opon niż CONSERVE");
    }

    @Test
    @DisplayName("performPitStop zeruje zużycie opon i dolewa paliwa")
    void performPitStopShouldResetTireWearAndRefuel() {
        CarSetup setup = new CarSetup(5, TireCompound.SOFT, 5.0);
        Car car = new Car(
                createTestSpecs(),
                setup,
                new TireSet(TireCompound.SOFT, 80.0),
                new FuelTank(50.0, 5.0),
                new Random(42L)
        );

        car.performPitStop(TireCompound.MEDIUM, 30.0);

        assertEquals(TireCompound.MEDIUM, car.getTireSet().getCompound());
        assertEquals(0.0, car.getTireSet().getWearPercent(), 0.001, "Pit-stop powinien wyzerować zużycie opon");
        assertEquals(35.0, car.getFuelTank().getCurrentKg(), 0.001, "Pit-stop powinien dolać paliwa");
    }

    @Test
    @DisplayName("RED_FLAG zwraca 0.0 i nie zużywa zasobów")
    void redFlagShouldReturnZeroAndNotConsumeResources() {
        CarSetup setup = new CarSetup(5, TireCompound.SOFT, 30.0);
        Car car = new Car(
                createTestSpecs(),
                setup,
                new TireSet(TireCompound.SOFT, 25.0),
                new FuelTank(50.0, 30.0),
                new Random(42L)
        );
        WeatherConditions dry = new WeatherConditions(0.0, 0.0, 0.0);

        double result = car.driveLap(createTestTrack(), createTestDriver(),
                DrivingMode.BALANCED, TrackFlag.RED_FLAG, dry);

        assertEquals(0.0, result, 0.001, "RED_FLAG powinien zwracać 0.0");
        assertEquals(30.0, car.getFuelTank().getCurrentKg(), 0.001, "RED_FLAG nie powinien zużywać paliwa");
        assertEquals(25.0, car.getTireSet().getWearPercent(), 0.001, "RED_FLAG nie powinien zużywać opon");
    }
}