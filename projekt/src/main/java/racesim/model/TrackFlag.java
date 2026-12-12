package racesim.model;

public enum TrackFlag {
    // (mnożnik czasu okr., mnożnik zużycia, mnożnik kosztu pit-stopu, czy można wyprzedzać)
    GREEN(1.00, 1.00, 1.00, true),
    YELLOW(1.05, 0.90, 1.00, false),
    VSC(1.25, 0.60, 0.65, false),
    SAFETY_CAR(1.35, 0.40, 0.50, false),
    RED_FLAG(1.00, 0.00, 0.00, false);

    private final double lapTimeMultiplier;
    private final double wearMultiplier;
    private final double pitLossMultiplier;
    private final boolean overtakingAllowed;

    TrackFlag(double lapTimeMultiplier, double wearMultiplier,
              double pitLossMultiplier, boolean overtakingAllowed) {
        this.lapTimeMultiplier = lapTimeMultiplier;
        this.wearMultiplier = wearMultiplier;
        this.pitLossMultiplier = pitLossMultiplier;
        this.overtakingAllowed = overtakingAllowed;
    }

    public double getLapTimeMultiplier() { return lapTimeMultiplier; }
    public double getWearMultiplier() { return wearMultiplier; }
    public double getPitLossMultiplier() { return pitLossMultiplier; }
    public boolean isOvertakingAllowed() { return overtakingAllowed; }
}