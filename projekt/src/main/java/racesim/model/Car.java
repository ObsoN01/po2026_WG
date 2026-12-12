package racesim.model;

import racesim.exception.CrashException;
import racesim.exception.MechanicalFailureException;
import racesim.strategy.DrivingMode;

import java.util.Random;

public class Car {
    private final CarSpecs specs;
    private final CarSetup setup;
    private TireSet tireSet;
    private final FuelTank fuelTank;
    private final Random random;

    public Car(CarSpecs specs, CarSetup setup) {
        this(specs, setup, new TireSet(setup.getStartingCompound()),
                new FuelTank(setup.getStartingFuelKg()), new Random());
    }

    public Car(CarSpecs specs, CarSetup setup, TireSet tireSet, FuelTank fuelTank, Random random) {
        if (specs == null || setup == null || tireSet == null || fuelTank == null) {
            throw new IllegalArgumentException("Komponenty samochodu nie mogą być null.");
        }
        this.specs = specs;
        this.setup = setup;
        this.tireSet = tireSet;
        this.fuelTank = fuelTank;
        this.random = (random != null) ? random : new Random();
    }

    /**
     * Symuluje przejazd jednego okrążenia: sprawdza awarie, liczy czas i zużywa paliwo oraz opony.
     */
    public double driveLap(Track track, Driver driver, DrivingMode mode,
                           TrackFlag flag, WeatherConditions weather) {
        if (flag == TrackFlag.RED_FLAG) {
            return 0.0;
        }

        // 1. Sprawdzenie ryzyka usterki mechanicznej lub rozbicia
        checkReliabilityAndCrash(track, driver, mode, flag, weather);

        // 2. Czas bazowy toru
        double lapTime = track.getBaseLapTimeSec();

        // 3. Wpływ umiejętności kierowcy
        lapTime += (85.0 - driver.getPace()) * 0.035;

        // 4. Wpływ statystyk bolidu zależnie od charakterystyki toru (proste vs zakręty)
        double aeroWeight = track.getIdealDownforce() / 10.0;
        double powerWeight = 1.0 - aeroWeight;
        double effectiveCarScore = specs.getEnginePower() * powerWeight
                + specs.getAeroPerformance() * aeroWeight;
        lapTime += (85.0 - effectiveCarScore) * 0.05;

        // 5. Dopasowanie docisku (CarSetup) do idealnego docisku toru
        int downforceDiff = Math.abs(setup.getDownforceLevel() - track.getIdealDownforce());
        lapTime += downforceDiff * 0.18;

        // 6. Wpływ mokrego toru, umiejętności jazdy w deszczu oraz docisku w deszczu
        double wetness = weather.getTrackWetness();
        lapTime += wetness * 4.0 * track.getWetPenaltyFactor();
        lapTime -= wetness * ((driver.getWetSkill() - 80.0) * 0.03);
        lapTime -= wetness * (setup.getDownforceLevel() * 0.05);

        // 7. Opony, paliwo i tryb jazdy (PUSH / BALANCED / CONSERVE)
        lapTime += tireSet.calculateTimePenaltySec(weather, track);
        lapTime += fuelTank.getWeightPenaltySec();
        lapTime += mode.getEffectiveLapTimeDelta(driver);

        // 8. Drobny rozrzut losowy (zależny od powtarzalności kierowcy)
        double consistencySpread = 0.45 - (driver.getConsistency() / 100.0) * 0.30;
        lapTime += random.nextGaussian() * consistencySpread;

        // 9. Zastosowanie mnożnika flagi (np. Safety Car bardzo spowalnia stawkę)
        lapTime *= flag.getLapTimeMultiplier();

        // 10. Zużycie paliwa i opon na tym okrążeniu (kolejność: najpierw paliwo, potem opony)
        double fuelEfficiencyFactor = 1.15 - (specs.getFuelEfficiency() / 100.0) * 0.30;
        double fuelBurned = track.getFuelPerLapKg()
                * mode.getFuelBurnMultiplier()
                * flag.getWearMultiplier()
                * fuelEfficiencyFactor;
        fuelTank.consume(fuelBurned);

        double driverTireSave = 1.15 - (driver.getTireManagement() / 100.0) * 0.30;
        double carTireSave = 1.15 - (specs.getTireWearEfficiency() / 100.0) * 0.30;
        double rainTireOnDryMultiplier = (tireSet.getCompound().isRainTire() && wetness < 0.25) ? 1.8 : 1.0;

        double tireWear = tireSet.getCompound().getBaseWearPerLap()
                * track.getTireWearFactor()
                * mode.getEffectiveTireWearMultiplier(driver)
                * flag.getWearMultiplier()
                * driverTireSave
                * carTireSave
                * rainTireOnDryMultiplier;
        tireSet.degrade(tireWear);

        return Math.max(10.0, lapTime);
    }

    /** Zmienia komplet opon na nowy i dolewa paliwa w alei serwisowej. */
    public void performPitStop(TireCompound newCompound, double fuelToAddKg) {
        if (newCompound == null) {
            throw new IllegalArgumentException("Nowa mieszanka opon nie może być null.");
        }
        this.tireSet = new TireSet(newCompound);
        if (fuelToAddKg > 0.0) {
            this.fuelTank.refuel(fuelToAddKg);
        }
    }

    private void checkReliabilityAndCrash(Track track, Driver driver, DrivingMode mode,
                                          TrackFlag flag, WeatherConditions weather) {
        if (flag != TrackFlag.GREEN) {
            return; // Pod flagami ostrożności ryzyko awarii/wypadku pomijamy
        }

        double pushMultiplier = (mode == DrivingMode.PUSH) ? 1.35 : 1.0;
        double mechanicalRisk = (100.0 - specs.getReliability()) * 0.00015 * pushMultiplier;
        if (random.nextDouble() < mechanicalRisk) {
            throw new MechanicalFailureException("Usterka mechaniczna bolidu " + specs.getTeamName());
        }

        double wetness = weather.getTrackWetness();
        boolean wrongDryTires = wetness > 0.55 && !tireSet.getCompound().isRainTire();
        double baseCrashRisk = wrongDryTires ? 0.004 : 0.00015;
        double driverErrorFactor = 1.25 - (driver.getConsistency() / 100.0);
        double trackRiskFactor = 0.8 + track.getOvertakingDifficulty() * 0.4;

        if (random.nextDouble() < baseCrashRisk * driverErrorFactor * trackRiskFactor) {
            throw new CrashException("Rozbicie bolidu na torze " + track.getName());
        }
    }

    public Car copy() {
        return new Car(specs, setup, tireSet.copy(), fuelTank.copy(), new Random());
    }

    public CarSpecs getSpecs() { return specs; }
    public CarSetup getSetup() { return setup; }
    public TireSet getTireSet() { return tireSet; }
    public FuelTank getFuelTank() { return fuelTank; }
}