package racesim.strategy;

import racesim.engine.RaceEntry;
import racesim.model.*;

public class ConservativeStrategy implements PitStopStrategy {

    @Override
    public String getName() {
        return "Conservative (1-Stop / Hard)";
    }

    @Override
    public PitDecision decide(RaceEntry entry, Track track, TrackFlag flag,
                              WeatherConditions weather, int currentLap) {
        int lapsRemaining = track.getTotalLaps() - currentLap + 1;
        TireSet tires = entry.getCar().getTireSet();
        double fuelKg = entry.getCar().getFuelTank().getCurrentKg();

        DrivingMode mode = (lapsRemaining <= 5 && flag == TrackFlag.GREEN)
                ? DrivingMode.BALANCED
                : DrivingMode.CONSERVE;

        boolean lowFuel = fuelKg < track.getFuelPerLapKg() * 1.4;
        if (lapsRemaining <= 1 && !lowFuel) {
            return PitDecision.keepDriving(mode);
        }

        boolean wetTrack = weather.getTrackWetness() >= 0.40;
        boolean wrongTires = (wetTrack && !tires.getCompound().isRainTire())
                || (!wetTrack && weather.getTrackWetness() < 0.18 && tires.getCompound().isRainTire());

        double wearThreshold = (flag == TrackFlag.SAFETY_CAR || flag == TrackFlag.VSC) ? 60.0 : 80.0;

        if (wrongTires || lowFuel || tires.getWearPercent() >= wearThreshold) {
            TireCompound next = wetTrack
                    ? TireCompound.WET
                    : (lapsRemaining > 22 ? TireCompound.HARD : TireCompound.MEDIUM);
            double fuelToAdd = PitStopStrategy.calculateFuelToFinish(entry, track, currentLap);
            return PitDecision.pitStop(next, fuelToAdd, mode);
        }

        return PitDecision.keepDriving(mode);
    }
}