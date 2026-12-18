package racesim.engine;

import racesim.model.CarStatus;

import java.util.Comparator;

public class StandingsComparator implements Comparator<RaceEntry> {

    @Override
    public int compare(RaceEntry a, RaceEntry b) {
        boolean aRetired = isRetired(a);
        boolean bRetired = isRetired(b);

        if (aRetired != bRetired) {
            return aRetired ? 1 : -1;
        }

        int lapCompare = Integer.compare(b.getCompletedLaps(), a.getCompletedLaps());
        if (lapCompare != 0) {
            return lapCompare;
        }

        return Double.compare(a.getTotalTimeSec(), b.getTotalTimeSec());
    }

    private boolean isRetired(RaceEntry entry) {
        return entry.getStatus() != CarStatus.FINISHED
                && entry.getStatus() != CarStatus.RACING;
    }
}