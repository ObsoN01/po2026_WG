package racesim.strategy;

import racesim.engine.RaceEntry;
import racesim.model.*;

public class InteractivePitStopStrategy implements PitStopStrategy {
    private final PitStopStrategy baseStrategy;
    private TireCompound pendingPitCompound;
    private double pendingFuelKg;
    private DrivingMode manualDrivingMode;

    public InteractivePitStopStrategy(PitStopStrategy baseStrategy) {
        if (baseStrategy == null) {
            throw new IllegalArgumentException("Strategia bazowa nie może być null.");
        }
        this.baseStrategy = baseStrategy;
    }

    public void requestManualPitStop(TireCompound compound, double fuelKg) {
        this.pendingPitCompound = compound;
        this.pendingFuelKg = Math.max(0.0, fuelKg);
    }

    public void setManualDrivingMode(DrivingMode mode) {
        this.manualDrivingMode = mode;
    }

    public void clearManualDrivingMode() {
        this.manualDrivingMode = null;
    }

    @Override
    public String getName() {
        return "Live (" + baseStrategy.getName() + ")";
    }

    @Override
    public PitDecision decide(RaceEntry entry, Track track, TrackFlag flag,
                              WeatherConditions weather, int currentLap) {
        if (pendingPitCompound != null) {
            TireCompound compound = pendingPitCompound;
            double fuel = pendingFuelKg;
            pendingPitCompound = null;
            pendingFuelKg = 0.0;

            DrivingMode mode = (manualDrivingMode != null) ? manualDrivingMode : DrivingMode.BALANCED;
            return PitDecision.pitStop(compound, fuel, mode);
        }

        PitDecision baseDecision = baseStrategy.decide(entry, track, flag, weather, currentLap);
        if (manualDrivingMode != null) {
            return new PitDecision(
                    baseDecision.shouldPit(),
                    baseDecision.newCompound(),
                    baseDecision.fuelToAddKg(),
                    manualDrivingMode
            );
        }
        return baseDecision;
    }

    public PitStopStrategy getBaseStrategy() { return baseStrategy; }
}