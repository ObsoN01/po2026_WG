package racesim;

import racesim.engine.RaceEntry;
import racesim.engine.RaceSimulator;
import racesim.event.RaceEventListener;
import racesim.model.*;
import racesim.strategy.*;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        // 1. Konfiguracja toru (Silverstone - 52 okrążenia, duża szansa na deszcz)
        Track silverstone = new Track(
                "Silverstone Circuit", 5.891, 52, 90.1, 22.0,
                1.30, 2.02, 5, 0.55, 0.40, 1.10, 23.0
        );
        WeatherConditions startWeather = new WeatherConditions(0.0, 0.0, 0.0);

        // 2. Zespoły (CarSpecs) i Kierowcy (Driver)
        CarSpecs redBull = new CarSpecs("Red Bull Racing", 93, 94, 91, 90, 97);
        CarSpecs mcLaren = new CarSpecs("McLaren", 92, 95, 92, 89, 98);
        CarSpecs ferrari = new CarSpecs("Ferrari", 94, 93, 90, 88, 97);
        CarSpecs mercedes = new CarSpecs("Mercedes", 91, 89, 87, 90, 97);
        CarSpecs williams = new CarSpecs("Williams", 85, 78, 79, 84, 95);

        Driver verstappen = new Driver("Max Verstappen", 1, 92, 89, 89, 92, 88);
        Driver norris = new Driver("Lando Norris", 4, 88, 95, 78, 86, 88);
        Driver leclerc = new Driver("Charles Leclerc", 16, 89, 83, 81, 87, 88);
        Driver hamilton = new Driver("Lewis Hamilton", 44, 90, 86, 87, 90, 88);
        Driver albon = new Driver("Alexander Albon", 23, 83, 80, 85, 84, 82);

        // 3. Ustawienia samochodów i strategie
        List<RaceEntry> entries = List.of(
                new RaceEntry(verstappen,
                        new Car(redBull, new CarSetup(5, TireCompound.MEDIUM, 108.0)),
                        new WeatherAdaptiveStrategy()),
                new RaceEntry(norris,
                        new Car(mcLaren, new CarSetup(5, TireCompound.SOFT, 108.0)),
                        new AggressiveStrategy()),
                new RaceEntry(leclerc,
                        new Car(ferrari, new CarSetup(5, TireCompound.HARD, 108.0)),
                        new ConservativeStrategy()),
                new RaceEntry(hamilton,
                        new Car(mercedes, new CarSetup(6, TireCompound.MEDIUM, 108.0)),
                        new CustomPitStopStrategy("Hamilton 1-Stop", 75.0, 24,
                                TireCompound.HARD, DrivingMode.BALANCED, true, true)),
                new RaceEntry(albon,
                        new Car(williams, new CarSetup(4, TireCompound.SOFT, 70.0)), // Mniej paliwa -> musi dotankować!
                        new WeatherAdaptiveStrategy())
        );

        // 4. Utworzenie symulatora i podpięcie prostego loggera konsolowego
        RaceSimulator simulator = new RaceSimulator(silverstone, entries, startWeather);
        simulator.addListener(new RaceEventListener() {
            @Override
            public void onLapCompleted(RaceEntry entry, int lap, double lapTimeSec) {
                // Opcjonalnie: tu nie wypisujemy każdego okrążenia wszystkich aut, żeby konsola była czytelna
            }

            @Override
            public void onPitStop(RaceEntry entry, int lap, TireCompound compound) {
                System.out.printf("[Okr. %2d] PIT STOP: %-16s -> nowe opony %s (paliwo: %.1f kg)%n",
                        lap, entry.getDriver().getName(), compound,
                        entry.getCar().getFuelTank().getCurrentKg());
            }

            @Override
            public void onFlagChanged(int lap, TrackFlag newFlag, String reason) {
                System.out.printf("[Okr. %2d] >>> FLAGA: %-10s | %s%n", lap, newFlag, reason);
            }

            @Override
            public void onWeatherChanged(int lap, WeatherConditions newWeather) {
                System.out.printf("[Okr. %2d] >>> POGODA: opady=%.0f%%, pokrycie=%.0f%%, mokrość=%.0f%%%n",
                        lap,
                        newWeather.getRainIntensity() * 100,
                        newWeather.getRainCoverage() * 100,
                        newWeather.getTrackWetness() * 100);
            }

            @Override
            public void onRetirement(RaceEntry entry, int lap, String reason) {
                System.out.printf("[Okr. %2d] !!! DNF: %s (%s)%n",
                        lap, entry.getDriver().getName(), reason);
            }

            @Override
            public void onRaceFinished(List<RaceEntry> standings) {
                System.out.println("\n==================== KLASYFIKACJA KOŃCOWA ====================");
                System.out.printf("%-4s %-18s %-16s %-5s %-14s %-4s %-15s%n",
                        "Poz", "Kierowca", "Zespół", "Okr.", "Czas / Strata", "Pit", "Status");
                System.out.println("---------------------------------------------------------------------------------");

                double leaderTime = standings.get(0).getTotalTimeSec();
                int leaderLaps = standings.get(0).getCompletedLaps();

                for (int i = 0; i < standings.size(); i++) {
                    RaceEntry e = standings.get(i);
                    String timeCol;
                    if (e.getStatus() != CarStatus.FINISHED) {
                        timeCol = "DNF (" + e.getDnfReason() + ")";
                    } else if (i == 0) {
                        timeCol = formatTime(e.getTotalTimeSec());
                    } else if (e.getCompletedLaps() < leaderLaps) {
                        int diff = leaderLaps - e.getCompletedLaps();
                        timeCol = "+" + diff + (diff == 1 ? " okr." : " okr.");
                    } else {
                        timeCol = String.format("+%.3f s", e.getTotalTimeSec() - leaderTime);
                    }

                    System.out.printf("%-4d %-18s %-16s %-5d %-14s %-4d %-15s%n",
                            i + 1,
                            e.getDriver().getName(),
                            e.getCar().getSpecs().getTeamName(),
                            e.getCompletedLaps(),
                            timeCol,
                            e.getPitStopsCount(),
                            e.getStatus());
                }
            }
        });

        System.out.println("START WYŚCIGU: " + silverstone + "\n");
        simulator.runToFinish();
    }

    private static String formatTime(double totalSeconds) {
        int hours = (int) (totalSeconds / 3600);
        int minutes = (int) ((totalSeconds % 3600) / 60);
        double seconds = totalSeconds % 60;
        if (hours > 0) {
            return String.format("%dh %02dm %06.3fs", hours, minutes, seconds);
        }
        return String.format("%dm %06.3fs", minutes, seconds);
    }
}