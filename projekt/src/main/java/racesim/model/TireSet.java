package racesim.model;

import racesim.exception.TireFailureException;

public class TireSet {
    private final TireCompound compound;
    private double wearPercent; // 0.0 = nowe, 100.0 = zniszczone

    public TireSet(TireCompound compound) {
        this(compound, 0.0);
    }

    public TireSet(TireCompound compound, double wearPercent) {
        if (compound == null) {
            throw new IllegalArgumentException("Mieszanka opon nie może być null.");
        }
        this.compound = compound;
        this.wearPercent = Math.max(0.0, Math.min(100.0, wearPercent));
    }

    /** Zużywa oponę o podany procent; przy 100% rzuca TireFailureException. */
    public void degrade(double amount) {
        if (amount <= 0.0) {
            return;
        }
        this.wearPercent += amount;
        if (this.wearPercent >= 100.0) {
            this.wearPercent = 100.0;
            throw new TireFailureException("Zniszczenie opony " + compound + " (100% zużycia)");
        }
    }

    /** Wylicza stratę czasu na okrążeniu wynikającą z mieszanki, zużycia i pogody. */
    public double calculateTimePenaltySec(WeatherConditions weather, Track track) {
        // 1. Różnica tempa między mieszankami (SOFT = 0s, MEDIUM ~ +0.7s, HARD ~ +1.4s)
        double compoundPenalty = (1.0 - compound.getPaceMultiplier()) * 18.0;

        // 2. Zużycie: łagodne do 70%, powyżej 70% gwałtowny spadek przyczepności (cliff)
        double wearPenalty = wearPercent * 0.025;
        if (wearPercent > 70.0) {
            wearPenalty += Math.pow((wearPercent - 70.0) / 10.0, 2) * 0.7;
        }

        // 3. Dopasowanie opon do wilgotności toru
        double wetness = weather.getTrackWetness();
        double weatherMismatchPenalty = 0.0;

        if (!compound.isRainTire() && wetness > 0.15) {
            // Slicki na mokrym torze są bardzo wolne
            weatherMismatchPenalty = wetness * 10.0 * track.getWetPenaltyFactor();
        } else if (compound.isRainTire() && wetness < 0.35) {
            // Deszczówki na suchym torze przegrzewają się i tracą czas
            weatherMismatchPenalty = (0.35 - wetness) * 8.0;
        }

        return compoundPenalty + wearPenalty + weatherMismatchPenalty;
    }

    public TireSet copy() {
        return new TireSet(compound, wearPercent);
    }

    public TireCompound getCompound() { return compound; }
    public double getWearPercent() { return wearPercent; }
}