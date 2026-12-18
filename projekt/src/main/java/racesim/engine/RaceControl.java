package racesim.engine;

import racesim.exception.*;
import racesim.model.Track;
import racesim.model.TrackFlag;
import racesim.model.WeatherConditions;

import java.util.Random;

public class RaceControl {
    private TrackFlag currentFlag;
    private WeatherConditions currentWeather;
    private int remainingFlagLaps;
    private final double rainChanceOverride; // < 0 oznacza użycie wartości z toru
    private final Random random;

    private boolean flagChangedThisLap;
    private boolean weatherChangedThisLap;
    private String lastFlagReason;

    public RaceControl(WeatherConditions initialWeather) {
        this(initialWeather, -1.0, new Random());
    }

    public RaceControl(WeatherConditions initialWeather, double rainChanceOverride, Random random) {
        this.currentFlag = TrackFlag.GREEN;
        this.currentWeather = new WeatherConditions(initialWeather);
        this.remainingFlagLaps = 0;
        this.rainChanceOverride = rainChanceOverride;
        this.random = (random != null) ? random : new Random();
        this.lastFlagReason = "";
    }

    public void updateForLap(Track track, int lap) {
        flagChangedThisLap = false;
        weatherChangedThisLap = false;
        lastFlagReason = "";

        // 1. Odliczanie aktywnej flagi
        if (currentFlag != TrackFlag.GREEN && currentFlag != TrackFlag.RED_FLAG) {
            remainingFlagLaps--;
            if (remainingFlagLaps <= 0) {
                currentFlag = TrackFlag.GREEN;
                remainingFlagLaps = 0;
                flagChangedThisLap = true;
                lastFlagReason = "Tor czysty - zielona flaga";
            }
        }

        // 2. Aktualizacja pogody i wilgotności asfaltu
        updateWeather(track);

        // 3. Drobne losowe zdarzenie torowe przy zielonej fladze (np. żółta flaga na 1 okr.)
        if (currentFlag == TrackFlag.GREEN && random.nextDouble() < 0.015) {
            currentFlag = TrackFlag.YELLOW;
            remainingFlagLaps = 1;
            flagChangedThisLap = true;
            lastFlagReason = "Drobny incydent w sektorze";
        }
    }

    private void updateWeather(Track track) {
        double effectiveRainChance = (rainChanceOverride >= 0.0) ? rainChanceOverride : track.getRainChance();
        boolean currentlyRaining = currentWeather.getRainIntensity() > 0.0;

        if (!currentlyRaining) {
            // Szansa na rozpoczęcie opadów na danym okrążeniu
            if (random.nextDouble() < effectiveRainChance * 0.04) {
                currentWeather.setRainIntensity(0.25 + random.nextDouble() * 0.65);
                currentWeather.setRainCoverage(0.50 + random.nextDouble() * 0.50);
                weatherChangedThisLap = true;
            }
        } else {
            // Szansa na ustanie opadów
            if (random.nextDouble() < 0.14) {
                currentWeather.setRainIntensity(0.0);
                currentWeather.setRainCoverage(0.0);
                weatherChangedThisLap = true;
            }
        }

        currentWeather.updateTrackWetnessForLap(track.getDryingRate());
    }

    /** Reaguje na awarię lub rozbicie kierowcy i ewentualnie zaostrza flagę na torze. */
    public TrackFlag reportIncident(RaceException exception, Track track) {
        TrackFlag newFlag;
        int duration;

        if (exception instanceof CrashException) {
            double roll = random.nextDouble();
            if (roll < 0.25) {
                newFlag = TrackFlag.RED_FLAG;
                duration = 0;
            } else if (roll < 0.80) {
                newFlag = TrackFlag.SAFETY_CAR;
                duration = 3;
            } else {
                newFlag = TrackFlag.VSC;
                duration = 2;
            }
        } else if (exception instanceof TireFailureException || exception instanceof MechanicalFailureException) {
            double roll = random.nextDouble();
            if (roll < 0.45) {
                newFlag = TrackFlag.SAFETY_CAR;
                duration = 2;
            } else if (roll < 0.85) {
                newFlag = TrackFlag.VSC;
                duration = 2;
            } else {
                newFlag = TrackFlag.YELLOW;
                duration = 1;
            }
        } else {
            // OutOfFuelException -> zatrzymane auto na poboczu
            newFlag = (random.nextDouble() < 0.5) ? TrackFlag.YELLOW : TrackFlag.VSC;
            duration = (newFlag == TrackFlag.YELLOW) ? 1 : 2;
        }

        if (newFlag.ordinal() > currentFlag.ordinal()) {
            currentFlag = newFlag;
            remainingFlagLaps = duration;
            lastFlagReason = exception.getMessage();
        }
        return currentFlag;
    }

    public void clearRedFlagForRestart() {
        this.currentFlag = TrackFlag.GREEN;
        this.remainingFlagLaps = 0;
    }

    public void forceWeather(WeatherConditions weather) {
        this.currentWeather = new WeatherConditions(weather);
        this.weatherChangedThisLap = true;
    }

    public void forceFlag(TrackFlag flag, int durationLaps, String reason) {
        this.currentFlag = flag;
        this.remainingFlagLaps = Math.max(0, durationLaps);
        this.lastFlagReason = (reason != null) ? reason : "Decyzja dyrektora wyścigu";
        this.flagChangedThisLap = true;
    }

    public RaceControl copy() {
        RaceControl copy = new RaceControl(currentWeather, rainChanceOverride, new Random());
        copy.currentFlag = this.currentFlag;
        copy.remainingFlagLaps = this.remainingFlagLaps;
        return copy;
    }

    public TrackFlag getCurrentFlag() { return currentFlag; }
    public WeatherConditions getCurrentWeather() { return currentWeather; }
    public boolean wasFlagChangedThisLap() { return flagChangedThisLap; }
    public boolean wasWeatherChangedThisLap() { return weatherChangedThisLap; }
    public String getLastFlagReason() { return lastFlagReason; }
}