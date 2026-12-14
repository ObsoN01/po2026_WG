package racesim.strategy;

import racesim.engine.RaceEntry;
import racesim.model.*;

public class WeatherAdaptiveStrategy implements PitStopStrategy {

    @Override
    public String getName() {
        return "Weather & SafetyCar Adaptive";
    }

    @Override
    public PitDecision decide(RaceEntry entry, Track track, TrackFlag flag,
                              WeatherConditions weather, int currentLap) {
        int lapsRemaining = track.getTotalLaps() - currentLap + 1;
        TireSet tires = entry.getCar().getTireSet();
        double fuelKg = entry.getCar().getFuelTank().getCurrentKg();

        DrivingMode mode = (tires.getWearPercent() < 30.0 && flag == TrackFlag.GREEN)
                ? DrivingMode.PUSH
                : DrivingMode.BALANCED;

        boolean lowFuel = fuelKg < track.getFuelPerLapKg() * 1.4;
        if (lapsRemaining <= 1 && !lowFuel) {
            return PitDecision.keepDriving(mode);
        }

        boolean needRainTires = weather.getTrackWetness() >= 0.30
                || (weather.getRainIntensity() >= 0.50 && weather.getTrackWetness() >= 0.20);
        boolean needSlicks = weather.getTrackWetness() < 0.18 && tires.getCompound().isRainTire();
        boolean wrongTires = (needRainTires && !tires.getCompound().isRainTire()) || needSlicks;

        double wearThreshold = (flag == TrackFlag.SAFETY_CAR || flag == TrackFlag.VSC) ? 40.0 : 72.0;

        if (wrongTires || lowFuel || tires.getWearPercent() >= wearThreshold) {
            TireCompound next;
            if (needRainTires) {
                next = TireCompound.WET;
            } else if (lapsRemaining <= 14) {
                next = TireCompound.SOFT;
            } else if (lapsRemaining <= 28) {
                next = TireCompound.MEDIUM;
            } else {
                next = TireCompound.HARD;
            }
            double fuelToAdd = PitStopStrategy.calculateFuelToFinish(entry, track, currentLap);
            return PitDecision.pitStop(next, fuelToAdd, mode);
        }

        return PitDecision.keepDriving(mode);
    }
}