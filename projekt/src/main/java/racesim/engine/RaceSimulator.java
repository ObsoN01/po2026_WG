package racesim.engine;

import racesim.event.RaceEventListener;
import racesim.exception.*;
import racesim.model.*;
import racesim.strategy.PitDecision;

import java.util.ArrayList;
import java.util.List;

public class RaceSimulator {
    private final Track track;
    private final RaceControl raceControl;
    private final List<RaceEntry> entries;
    private final List<RaceEventListener> listeners;
    private int currentLap;
    private boolean finished;

    public RaceSimulator(Track track, List<RaceEntry> entries, WeatherConditions initialWeather) {
        this(track, entries, new RaceControl(initialWeather), 1, false);
    }

    public RaceSimulator(Track track, List<RaceEntry> entries, RaceControl raceControl) {
        this(track, entries, raceControl, 1, false);
    }

    private RaceSimulator(Track track, List<RaceEntry> entries, RaceControl raceControl,
                          int currentLap, boolean finished) {
        if (track == null || entries == null || entries.isEmpty()) {
            throw new IllegalArgumentException("Tor i lista zawodników nie mogą być puste.");
        }
        this.track = track;
        this.entries = new ArrayList<>(entries);
        this.raceControl = raceControl;
        this.listeners = new ArrayList<>();
        this.currentLap = currentLap;
        this.finished = finished;
    }

    public void addListener(RaceEventListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    /** Wykonuje jeden krok (jedno okrążenie lub restart po czerwonej fladze). Zwraca false po zakończeniu wyścigu. */
    public boolean stepLap() {
        if (finished) {
            return false;
        }

        raceControl.updateForLap(track, currentLap);

        if (raceControl.wasFlagChangedThisLap()) {
            notifyFlagChanged(currentLap, raceControl.getCurrentFlag(), raceControl.getLastFlagReason());
        }
        if (raceControl.wasWeatherChangedThisLap()) {
            notifyWeatherChanged(currentLap, raceControl.getCurrentWeather());
        }

        // Czerwona flaga -> zatrzymanie i nowy start bez zaliczania kolejnego okrążenia
        if (raceControl.getCurrentFlag() == TrackFlag.RED_FLAG) {
            prepareStandingRestart();
            raceControl.clearRedFlagForRestart();
            notifyFlagChanged(currentLap, TrackFlag.GREEN, "Nowy start po czerwonej fladze");
            return true;
        }

        TrackFlag activeFlag = raceControl.getCurrentFlag();
        WeatherConditions activeWeather = raceControl.getCurrentWeather();

        for (RaceEntry entry : entries) {
            if (!entry.isActive()) {
                continue;
            }

            PitDecision decision = entry.getStrategy().decide(
                    entry, track, activeFlag, activeWeather, currentLap);

            if (decision.shouldPit()) {
                entry.getCar().performPitStop(decision.newCompound(), decision.fuelToAddKg());
                double pitLoss = track.getPitStopLossSec() * activeFlag.getPitLossMultiplier();
                entry.addTime(pitLoss);
                entry.incrementPitStops();
                notifyPitStop(entry, currentLap, decision.newCompound());
            }

            try {
                double lapTime = entry.getCar().driveLap(
                        track, entry.getDriver(), decision.drivingMode(), activeFlag, activeWeather);
                entry.recordLap(lapTime);
                notifyLapCompleted(entry, currentLap, lapTime);
            } catch (RaceException e) {
                CarStatus dnfStatus = mapExceptionToStatus(e);
                entry.markRetired(dnfStatus, e.getMessage());
                notifyRetirement(entry, currentLap, e.getMessage());

                TrackFlag before = activeFlag;
                TrackFlag after = raceControl.reportIncident(e, track);
                if (after != before) {
                    activeFlag = after;
                    notifyFlagChanged(currentLap, after, e.getMessage());
                }
            }
        }

        applyTrafficAndSafetyCarGaps(raceControl.getCurrentFlag());

        boolean anyActive = entries.stream().anyMatch(RaceEntry::isActive);
        if (currentLap >= track.getTotalLaps() || !anyActive) {
            for (RaceEntry entry : entries) {
                entry.markFinished();
            }
            finished = true;
            notifyRaceFinished(getStandings());
            return false;
        }

        currentLap++;
        return true;
    }

    public List<RaceEntry> runToFinish() {
        while (!finished) {
            stepLap();
        }
        return getStandings();
    }

    private void prepareStandingRestart() {
        List<RaceEntry> active = entries.stream()
                .filter(RaceEntry::isActive)
                .sorted(new StandingsComparator())
                .toList();

        if (active.isEmpty()) {
            return;
        }

        double leaderTime = active.get(0).getTotalTimeSec();
        boolean wet = raceControl.getCurrentWeather().isWetTrack();
        int lapsLeft = track.getTotalLaps() - currentLap + 1;

        for (int i = 0; i < active.size(); i++) {
            RaceEntry entry = active.get(i);
            // Zbicie stawki na pola startowe z minimalnym odstępem 0.25s
            entry.setTotalTimeSec(leaderTime + i * 0.25);

            // Darmowa zmiana opon w alei podczas czerwonej flagi (jeśli ma sens)
            TireSet tires = entry.getCar().getTireSet();
            if (wet && !tires.getCompound().isRainTire()) {
                entry.getCar().performPitStop(TireCompound.WET, 0.0);
            } else if (!wet && tires.getWearPercent() > 35.0) {
                TireCompound fresh = (lapsLeft <= 18) ? TireCompound.SOFT : TireCompound.MEDIUM;
                entry.getCar().performPitStop(fresh, 0.0);
            }
        }
    }

    private void applyTrafficAndSafetyCarGaps(TrackFlag flag) {
        List<RaceEntry> active = entries.stream()
                .filter(RaceEntry::isActive)
                .sorted(new StandingsComparator())
                .toList();

        if (active.size() < 2) {
            return;
        }

        if (flag == TrackFlag.SAFETY_CAR) {
            // Zbicie stawki za samochodem bezpieczeństwa
            for (int i = 1; i < active.size(); i++) {
                RaceEntry ahead = active.get(i - 1);
                RaceEntry behind = active.get(i);
                if (behind.getCompletedLaps() == ahead.getCompletedLaps()
                        && behind.getTotalTimeSec() - ahead.getTotalTimeSec() > 0.8) {
                    behind.setTotalTimeSec(ahead.getTotalTimeSec() + 0.6);
                }
            }
            return;
        }

        if (flag.isOvertakingAllowed()) {
            // Prosty efekt korka: jeśli gorszy w wyprzedzaniu dogonił rywala na trudnym torze, traci ułamek sekundy
            for (int i = 1; i < active.size(); i++) {
                RaceEntry ahead = active.get(i - 1);
                RaceEntry behind = active.get(i);
                if (behind.getCompletedLaps() == ahead.getCompletedLaps()
                        && behind.getTotalTimeSec() - ahead.getTotalTimeSec() < 0.5) {
                    double overtakeChance = (behind.getDriver().getOvertaking() / 100.0)
                            - track.getOvertakingDifficulty() * 0.6;
                    if (overtakeChance < 0.45) {
                        behind.addTime(0.40 * track.getOvertakingDifficulty());
                    }
                }
            }
        }
    }

    private CarStatus mapExceptionToStatus(RaceException e) {
        if (e instanceof OutOfFuelException) return CarStatus.DNF_FUEL;
        if (e instanceof TireFailureException) return CarStatus.DNF_TIRE;
        if (e instanceof CrashException) return CarStatus.DNF_CRASH;
        return CarStatus.DNF_MECHANICAL;
    }

    public RaceSimulator copyForSimulation() {
        List<RaceEntry> copiedEntries = new ArrayList<>();
        for (RaceEntry entry : entries) {
            copiedEntries.add(entry.copy());
        }
        return new RaceSimulator(track, copiedEntries, raceControl.copy(), currentLap, finished);
    }

    public List<RaceEntry> getStandings() {
        List<RaceEntry> sorted = new ArrayList<>(entries);
        sorted.sort(new StandingsComparator());
        return sorted;
    }

    public Track getTrack() { return track; }
    public RaceControl getRaceControl() { return raceControl; }
    public int getCurrentLap() { return currentLap; }
    public boolean isFinished() { return finished; }

    private void notifyLapCompleted(RaceEntry entry, int lap, double lapTime) {
        for (RaceEventListener l : listeners) l.onLapCompleted(entry, lap, lapTime);
    }

    private void notifyPitStop(RaceEntry entry, int lap, TireCompound compound) {
        for (RaceEventListener l : listeners) l.onPitStop(entry, lap, compound);
    }

    private void notifyFlagChanged(int lap, TrackFlag newFlag, String reason) {
        for (RaceEventListener l : listeners) l.onFlagChanged(lap, newFlag, reason);
    }

    private void notifyWeatherChanged(int lap, WeatherConditions weather) {
        for (RaceEventListener l : listeners) l.onWeatherChanged(lap, weather);
    }

    private void notifyRetirement(RaceEntry entry, int lap, String reason) {
        for (RaceEventListener l : listeners) l.onRetirement(entry, lap, reason);
    }

    private void notifyRaceFinished(List<RaceEntry> standings) {
        for (RaceEventListener l : listeners) l.onRaceFinished(standings);
    }
}