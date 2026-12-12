package racesim.model;

public class CarSetup {
    public static final double DEFAULT_MAX_FUEL_KG = 110.0;

    private final int downforceLevel; // 1..10
    private final TireCompound startingCompound;
    private final double startingFuelKg;

    public CarSetup(int downforceLevel, TireCompound startingCompound, double startingFuelKg) {
        if (startingCompound == null) {
            throw new IllegalArgumentException("Opony startowe nie mogą być null.");
        }
        if (downforceLevel < 1 || downforceLevel > 10) {
            throw new IllegalArgumentException("Docisk (downforce) musi być w zakresie 1..10.");
        }
        if (startingFuelKg <= 0 || startingFuelKg > DEFAULT_MAX_FUEL_KG) {
            throw new IllegalArgumentException("Paliwo startowe musi być między 1 a " + DEFAULT_MAX_FUEL_KG + " kg.");
        }
        this.downforceLevel = downforceLevel;
        this.startingCompound = startingCompound;
        this.startingFuelKg = startingFuelKg;
    }

    /** Tworzy domyślne, rozsądne ustawienia pod konkretny tor (np. dla kierowców AI). */
    public static CarSetup defaultFor(Track track, WeatherConditions weather) {
        TireCompound startTires = (weather != null && weather.isWetTrack())
                ? TireCompound.WET
                : TireCompound.MEDIUM;
        double neededFuel = Math.min(DEFAULT_MAX_FUEL_KG, track.getTotalLaps() * track.getFuelPerLapKg() * 1.05);
        return new CarSetup(track.getIdealDownforce(), startTires, Math.max(10.0, neededFuel));
    }

    public int getDownforceLevel() { return downforceLevel; }
    public TireCompound getStartingCompound() { return startingCompound; }
    public double getStartingFuelKg() { return startingFuelKg; }
}