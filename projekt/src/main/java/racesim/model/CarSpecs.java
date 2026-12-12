package racesim.model;

public class CarSpecs {
    private final String teamName;
    private final int enginePower;
    private final int aeroPerformance;
    private final int tireWearEfficiency;
    private final int fuelEfficiency;
    private final int reliability;

    public CarSpecs(String teamName, int enginePower, int aeroPerformance,
                    int tireWearEfficiency, int fuelEfficiency, int reliability) {
        if (teamName == null || teamName.isBlank()) {
            throw new IllegalArgumentException("Nazwa zespołu nie może być pusta.");
        }
        this.teamName = teamName.trim();
        this.enginePower = clampStat(enginePower);
        this.aeroPerformance = clampStat(aeroPerformance);
        this.tireWearEfficiency = clampStat(tireWearEfficiency);
        this.fuelEfficiency = clampStat(fuelEfficiency);
        this.reliability = clampStat(reliability);
    }

    private static int clampStat(int value) {
        return Math.max(1, Math.min(100, value));
    }

    public String getTeamName() { return teamName; }
    public int getEnginePower() { return enginePower; }
    public int getAeroPerformance() { return aeroPerformance; }
    public int getTireWearEfficiency() { return tireWearEfficiency; }
    public int getFuelEfficiency() { return fuelEfficiency; }
    public int getReliability() { return reliability; }

    @Override
    public String toString() {
        return teamName;
    }
}