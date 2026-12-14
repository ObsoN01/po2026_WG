package racesim.strategy;

import racesim.engine.RaceEntry;
import racesim.model.*;

public class CustomPitStopStrategy implements PitStopStrategy {
    private final String name;
    private final double wearThreshold;
    private final int plannedPitLap; // <= 0 oznacza brak sztywnego okrążenia
    private final TireCompound targetCompound;
    private final DrivingMode drivingMode;
    private final boolean reactToRain;
    private final boolean pitOnSafetyCar;

    public CustomPitStopStrategy(String name, double wearThreshold, int plannedPitLap,
                                 TireCompound targetCompound, DrivingMode drivingMode,
                                 boolean reactToRain, boolean pitOnSafetyCar) {
        this.name = (name != null && !name.isBlank()) ? name : "Custom Strategy";
        this.wearThreshold = Math.max(20.0, Math.min(95.0, wearThreshold));
        this.plannedPitLap = plannedPitLap;
        this.targetCompound = targetCompound;
        this.drivingMode = drivingMode;
        this.reactToRain = reactToRain;
        this.pitOnSafetyCar = pitOnSafetyCar;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public PitDecision decide(RaceEntry entry, Track track, TrackFlag flag,
                              WeatherConditions weather, int currentLap) {
        int lapsRemaining = track.getTotalLaps() - currentLap + 1;
        TireSet tires = entry.getCar().getTireSet();
        double fuelKg = entry.getCar().getFuelTank().getCurrentKg();

        boolean lowFuel = fuelKg < track.getFuelPerLapKg() * 1.4;
        if (lapsRemaining <= 1 && !lowFuel) {
            return PitDecision.keepDriving(drivingMode);
        }

        boolean wetTrack = weather.getTrackWetness() >= 0.32;
        boolean rainMismatch = reactToRain && ((wetTrack && !tires.getCompound().isRainTire())
                || (!wetTrack && weather.getTrackWetness() < 0.18 && tires.getCompound().isRainTire()));

        boolean scPit = pitOnSafetyCar
                && (flag == TrackFlag.SAFETY_CAR || flag == TrackFlag.VSC)
                && tires.getWearPercent() >= 40.0;

        boolean plannedLapHit = plannedPitLap > 0 && currentLap == plannedPitLap;
        boolean wornOut = tires.getWearPercent() >= wearThreshold;

        if (rainMismatch || scPit || plannedLapHit || wornOut || lowFuel) {
            TireCompound chosen = (reactToRain && wetTrack) ? TireCompound.WET : targetCompound;
            double fuelToAdd = PitStopStrategy.calculateFuelToFinish(entry, track, currentLap);
            return PitDecision.pitStop(chosen, fuelToAdd, drivingMode);
        }

        return PitDecision.keepDriving(drivingMode);
    }
}