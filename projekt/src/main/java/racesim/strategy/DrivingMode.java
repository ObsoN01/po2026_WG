package racesim.strategy;

import racesim.model.Driver;

public enum DrivingMode {
    // (zmiana czasu okr. w sek., mnożnik zużycia opon, mnożnik spalania paliwa)
    PUSH(-0.6, 1.35, 1.25),
    BALANCED(0.0, 1.00, 1.00),
    CONSERVE(0.5, 0.75, 0.80);

    private final double lapTimeDeltaSec;
    private final double tireWearMultiplier;
    private final double fuelBurnMultiplier;

    DrivingMode(double lapTimeDeltaSec, double tireWearMultiplier, double fuelBurnMultiplier) {
        this.lapTimeDeltaSec = lapTimeDeltaSec;
        this.tireWearMultiplier = tireWearMultiplier;
        this.fuelBurnMultiplier = fuelBurnMultiplier;
    }

    public double getLapTimeDeltaSec() { return lapTimeDeltaSec; }
    public double getTireWearMultiplier() { return tireWearMultiplier; }
    public double getFuelBurnMultiplier() { return fuelBurnMultiplier; }


    /** Efektywna zmiana czasu okrążenia uwzględniająca pace i tireManagement kierowcy. */
    public double getEffectiveLapTimeDelta(Driver driver) {
        if (this == PUSH) {
            double paceBonus = 0.8 + (driver.getPace() / 100.0) * 0.4;
            return lapTimeDeltaSec * paceBonus;
        }
        if (this == CONSERVE) {
            double managementFactor = 1.3 - (driver.getTireManagement() / 100.0) * 0.5;
            return lapTimeDeltaSec * managementFactor;
        }
        return lapTimeDeltaSec;
    }

    /** Efektywny mnożnik zużycia opon uwzględniający tireManagement kierowcy. */
    public double getEffectiveTireWearMultiplier(Driver driver) {
        double skill = driver.getTireManagement() / 100.0;
        if (this == PUSH) {
            double extraWear = tireWearMultiplier - 1.0;
            return 1.0 + extraWear * (1.3 - skill * 0.6);
        }
        if (this == CONSERVE) {
            double wearSaved = 1.0 - tireWearMultiplier;
            return 1.0 - wearSaved * (0.7 + skill * 0.6);
        }
        return tireWearMultiplier;
    }
}