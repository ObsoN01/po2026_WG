package racesim.strategy;

import racesim.engine.RaceEntry;
import racesim.model.*;

public class AggressiveStrategy implements PitStopStrategy {

    @Override
    public String getName() {
        return "Aggressive (Push / Soft)";
    }

    @Override
    public PitDecision decide(RaceEntry entry, Track track, TrackFlag flag,
                              WeatherConditions weather, int currentLap) {
        int lapsRemaining = track.getTotalLaps() - currentLap + 1;
        TireSet tires = entry.getCar().getTireSet();
        double fuelKg = entry.getCar().getFuelTank().getCurrentKg();

        DrivingMode mode = (flag == TrackFlag.GREEN) ? DrivingMode.PUSH : DrivingMode.BALANCED;
        if (fuelKg < lapsRemaining * track.getFuelPerLapKg() * 1.02) {
            mode = DrivingMode.CONSERVE; // awaryjne oszczędzanie paliwa
        }

        boolean lowFuel = fuelKg < track.getFuelPerLapKg() * 1.5;
        if (lapsRemaining <= 1 && !lowFuel) {
            return PitDecision.keepDriving(mode);
        }

        boolean wetTrack = weather.getTrackWetness() >= 0.35;
        boolean wrongTires = (wetTrack && !tires.getCompound().isRainTire())
                || (!wetTrack && weather.getTrackWetness() < 0.20 && tires.getCompound().isRainTire());

        double wearThreshold = (flag == TrackFlag.SAFETY_CAR || flag == TrackFlag.VSC) ? 45.0 : 62.0;

        if (wrongTires || lowFuel || tires.getWearPercent() >= wearThreshold) {
            TireCompound next = wetTrack
                    ? TireCompound.WET
                    : (lapsRemaining <= 18 ? TireCompound.SOFT : TireCompound.MEDIUM);
            double fuelToAdd = PitStopStrategy.calculateFuelToFinish(entry, track, currentLap);
            return PitDecision.pitStop(next, fuelToAdd, mode);
        }

        return PitDecision.keepDriving(mode);
    }
}