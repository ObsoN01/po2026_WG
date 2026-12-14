package racesim.strategy;

import racesim.engine.RaceEntry;
import racesim.model.Track;
import racesim.model.TrackFlag;
import racesim.model.WeatherConditions;

public interface PitStopStrategy {
    String getName();

    PitDecision decide(RaceEntry entry, Track track, TrackFlag flag,
                       WeatherConditions weather, int currentLap);

    /** Pomocnicza metoda obliczająca ile paliwa dolać, żeby bezpiecznie dojechać do mety. */
    static double calculateFuelToFinish(RaceEntry entry, Track track, int currentLap) {
        int lapsRemaining = track.getTotalLaps() - currentLap + 1;
        double neededToEnd = lapsRemaining * track.getFuelPerLapKg() * 1.08; // 8% zapasu
        double currentFuel = entry.getCar().getFuelTank().getCurrentKg();
        double missingInTank = entry.getCar().getFuelTank().getMissingKg();

        double toAdd = Math.max(0.0, neededToEnd - currentFuel);
        return Math.min(missingInTank, toAdd);
    }
}