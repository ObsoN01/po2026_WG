package racesim.model;

import racesim.exception.OutOfFuelException;

public class FuelTank {
    private final double capacityKg;
    private double currentKg;

    public FuelTank(double initialKg) {
        this(CarSetup.DEFAULT_MAX_FUEL_KG, initialKg);
    }

    public FuelTank(double capacityKg, double initialKg) {
        if (capacityKg <= 0.0) {
            throw new IllegalArgumentException("Pojemność baku musi być dodatnia.");
        }
        this.capacityKg = capacityKg;
        this.currentKg = Math.max(0.0, Math.min(capacityKg, initialKg));
    }

    /** Zużywa paliwo; gdy spadnie do zera, rzuca OutOfFuelException. */
    public void consume(double kg) {
        if (kg <= 0.0) {
            return;
        }
        this.currentKg -= kg;
        if (this.currentKg <= 0.0) {
            this.currentKg = 0.0;
            throw new OutOfFuelException("Brak paliwa w zbiorniku!");
        }
    }

    /** Dolewa paliwo podczas pit-stopu (nie przekraczając pojemności baku). */
    public void refuel(double kgToAdd) {
        if (kgToAdd <= 0.0) {
            return;
        }
        this.currentKg = Math.min(capacityKg, this.currentKg + kgToAdd);
    }

    /** Cięższy samochód jedzie wolniej (~0.32 s na każde 10 kg paliwa). */
    public double getWeightPenaltySec() {
        return currentKg * 0.032;
    }

    public double getMissingKg() {
        return capacityKg - currentKg;
    }

    public FuelTank copy() {
        return new FuelTank(capacityKg, currentKg);
    }

    public double getCapacityKg() { return capacityKg; }
    public double getCurrentKg() { return currentKg; }
}