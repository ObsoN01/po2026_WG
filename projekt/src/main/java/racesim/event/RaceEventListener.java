package racesim.event;

import racesim.engine.RaceEntry;
import racesim.model.TireCompound;
import racesim.model.TrackFlag;
import racesim.model.WeatherConditions;

import java.util.List;

public interface RaceEventListener {
    void onLapCompleted(RaceEntry entry, int lap, double lapTimeSec);
    void onPitStop(RaceEntry entry, int lap, TireCompound compound);
    void onFlagChanged(int lap, TrackFlag newFlag, String reason);
    void onWeatherChanged(int lap, WeatherConditions newWeather);
    void onRetirement(RaceEntry entry, int lap, String reason);
    void onRaceFinished(List<RaceEntry> standings);
}