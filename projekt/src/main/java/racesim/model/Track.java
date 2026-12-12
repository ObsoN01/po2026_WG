package racesim.model;

public class Track {
    private final String name;
    private final double lengthKm;
    private final int totalLaps;
    private final double baseLapTimeSec;
    private final double pitStopLossSec;
    private final double tireWearFactor;
    private final double fuelPerLapKg;
    private final int idealDownforce;        // skala 1..10 (1 = Monza, 10 = Monako)
    private final double overtakingDifficulty; // 0.0 (łatwo) .. 1.0 (bardzo trudno)
    private final double rainChance;           // 0.0 .. 1.0
    private final double wetPenaltyFactor;     // np. 1.0 standard, 1.3 śliski tor w deszczu
    private final double trackTemperatureC;    // temperatura asfaltu w °C (np. z OpenF1)

    public Track(String name, double lengthKm, int totalLaps, double baseLapTimeSec,
                 double pitStopLossSec, double tireWearFactor, double fuelPerLapKg,
                 int idealDownforce, double overtakingDifficulty, double rainChance,
                 double wetPenaltyFactor, double trackTemperatureC) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nazwa toru nie może być pusta.");
        }
        if (totalLaps <= 0 || baseLapTimeSec <= 0 || lengthKm <= 0) {
            throw new IllegalArgumentException("Długość, okrążenia i czas bazowy muszą być dodatnie.");
        }
        this.name = name.trim();
        this.lengthKm = lengthKm;
        this.totalLaps = totalLaps;
        this.baseLapTimeSec = baseLapTimeSec;
        this.pitStopLossSec = Math.max(0.0, pitStopLossSec);
        this.tireWearFactor = Math.max(0.1, tireWearFactor);
        this.fuelPerLapKg = Math.max(0.1, fuelPerLapKg);
        this.idealDownforce = Math.max(1, Math.min(10, idealDownforce));
        this.overtakingDifficulty = clamp01(overtakingDifficulty);
        this.rainChance = clamp01(rainChance);
        this.wetPenaltyFactor = Math.max(0.5, wetPenaltyFactor);
        this.trackTemperatureC = trackTemperatureC;
    }

    /** Wylicza tempo wysychania toru na okrążenie na podstawie temperatury asfaltu. */
    public double getDryingRate() {
        double rate = 0.04 + (Math.max(0.0, trackTemperatureC) / 50.0) * 0.10;
        return Math.max(0.03, Math.min(0.20, rate));
    }

    private static double clamp01(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    public String getName() { return name; }
    public double getLengthKm() { return lengthKm; }
    public int getTotalLaps() { return totalLaps; }
    public double getBaseLapTimeSec() { return baseLapTimeSec; }
    public double getPitStopLossSec() { return pitStopLossSec; }
    public double getTireWearFactor() { return tireWearFactor; }
    public double getFuelPerLapKg() { return fuelPerLapKg; }
    public int getIdealDownforce() { return idealDownforce; }
    public double getOvertakingDifficulty() { return overtakingDifficulty; }
    public double getRainChance() { return rainChance; }
    public double getWetPenaltyFactor() { return wetPenaltyFactor; }
    public double getTrackTemperatureC() { return trackTemperatureC; }

    @Override
    public String toString() {
        return name + " (" + totalLaps + " okr., " + lengthKm + " km)";
    }
}