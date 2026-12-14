package racesim.strategy;

import racesim.model.TireCompound;

public record PitDecision(
        boolean shouldPit,
        TireCompound newCompound,
        double fuelToAddKg,
        DrivingMode drivingMode
) {
    public static PitDecision keepDriving(DrivingMode mode) {
        return new PitDecision(false, null, 0.0, mode);
    }

    public static PitDecision pitStop(TireCompound newCompound, double fuelToAddKg, DrivingMode mode) {
        return new PitDecision(true, newCompound, Math.max(0.0, fuelToAddKg), mode);
    }
}