package racesim.model;

public enum TireCompound {
    // (mnożnik tempa, bazowe % zużycia na okr., czy to opona deszczowa)
    SOFT(1.00, 6.2, false),
    MEDIUM(0.96, 4.0, false),
    HARD(0.92, 2.6, false),
    WET(0.88, 3.8, true);

    private final double paceMultiplier;
    private final double baseWearPerLap;
    private final boolean rainTire;

    TireCompound(double paceMultiplier, double baseWearPerLap, boolean rainTire) {
        this.paceMultiplier = paceMultiplier;
        this.baseWearPerLap = baseWearPerLap;
        this.rainTire = rainTire;
    }

    public double getPaceMultiplier() { return paceMultiplier; }
    public double getBaseWearPerLap() { return baseWearPerLap; }
    public boolean isRainTire() { return rainTire; }
}