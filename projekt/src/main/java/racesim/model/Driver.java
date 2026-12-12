package racesim.model;

public class Driver {
    private final String name;
    private final int number;
    private final int pace;
    private final int tireManagement;
    private final int wetSkill;
    private final int overtaking;
    private final int consistency;

    public Driver(String name, int number, int pace, int tireManagement,
                  int wetSkill, int overtaking, int consistency) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Imię kierowcy nie może być puste.");
        }
        this.name = name.trim();
        this.number = number;
        this.pace = clampStat(pace);
        this.tireManagement = clampStat(tireManagement);
        this.wetSkill = clampStat(wetSkill);
        this.overtaking = clampStat(overtaking);
        this.consistency = clampStat(consistency);
    }

    private static int clampStat(int value) {
        return Math.max(1, Math.min(100, value));
    }

    public String getName() { return name; }
    public int getNumber() { return number; }
    public int getPace() { return pace; }
    public int getTireManagement() { return tireManagement; }
    public int getWetSkill() { return wetSkill; }
    public int getOvertaking() { return overtaking; }
    public int getConsistency() { return consistency; }

    @Override
    public String toString() {
        return "#" + number + " " + name;
    }
}