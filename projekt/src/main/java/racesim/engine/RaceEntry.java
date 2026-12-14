package racesim.engine;

import racesim.model.Car;
import racesim.model.CarStatus;
import racesim.model.Driver;
import racesim.strategy.PitStopStrategy;

public class RaceEntry {
    private final Driver driver;
    private final Car car;
    private PitStopStrategy strategy;
    private CarStatus status;
    private int completedLaps;
    private double totalTimeSec;
    private double lastLapTimeSec;
    private int pitStopsCount;
    private String dnfReason;

    public RaceEntry(Driver driver, Car car, PitStopStrategy strategy) {
        if (driver == null || car == null || strategy == null) {
            throw new IllegalArgumentException("Driver, Car i Strategy nie mogą być null.");
        }
        this.driver = driver;
        this.car = car;
        this.strategy = strategy;
        this.status = CarStatus.RACING;
        this.completedLaps = 0;
        this.totalTimeSec = 0.0;
        this.lastLapTimeSec = 0.0;
        this.pitStopsCount = 0;
        this.dnfReason = "";
    }

    public void recordLap(double lapTimeSec) {
        this.completedLaps++;
        this.totalTimeSec += lapTimeSec;
        this.lastLapTimeSec = lapTimeSec;
    }

    public void addTime(double seconds) {
        if (seconds > 0.0) {
            this.totalTimeSec += seconds;
        }
    }

    public void incrementPitStops() {
        this.pitStopsCount++;
    }

    public void markRetired(CarStatus status, String reason) {
        this.status = status;
        this.dnfReason = (reason != null) ? reason : "Awaria";
    }

    public void markFinished() {
        if (this.status == CarStatus.RACING) {
            this.status = CarStatus.FINISHED;
        }
    }

    public boolean isActive() {
        return status == CarStatus.RACING;
    }

    public RaceEntry copyWithStrategy(PitStopStrategy newStrategy) {
        return new RaceEntry(driver, car.copy(), newStrategy);
    }

    public RaceEntry copy() {
        return new RaceEntry(driver, car.copy(), strategy);
    }

    public Driver getDriver() { return driver; }
    public Car getCar() { return car; }
    public PitStopStrategy getStrategy() { return strategy; }
    public void setStrategy(PitStopStrategy strategy) { this.strategy = strategy; }
    public CarStatus getStatus() { return status; }
    public int getCompletedLaps() { return completedLaps; }
    public double getTotalTimeSec() { return totalTimeSec; }
    public void setTotalTimeSec(double totalTimeSec) { this.totalTimeSec = totalTimeSec; }
    public double getLastLapTimeSec() { return lastLapTimeSec; }
    public int getPitStopsCount() { return pitStopsCount; }
    public String getDnfReason() { return dnfReason; }
}