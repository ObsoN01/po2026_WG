package racesim.model;

public class WeatherConditions {
    /** Siła opadów teraz: 0.0 = nie pada, 1.0 = ulewny deszcz */
    private double rainIntensity;

    /** Na jakim % toru pada: 0.0 = sucho, 1.0 = pada na całym torze */
    private double rainCoverage;

    /** Jak mokry jest asfalt: 0.0 = suchy, 1.0 = całkowicie mokry */
    private double trackWetness;

    public WeatherConditions(double rainIntensity, double rainCoverage, double trackWetness) {
        this.rainIntensity = clamp(rainIntensity);
        this.rainCoverage = clamp(rainCoverage);
        this.trackWetness = clamp(trackWetness);
    }

    public void updateTrackWetnessForLap(double dryingRate) {
        if (rainIntensity > 0.0 && rainCoverage > 0.0) {
            trackWetness = clamp(trackWetness + (rainIntensity * rainCoverage * 0.25));
        } else {
            trackWetness = clamp(trackWetness - Math.max(0.0, dryingRate));
        }
    }

    public void updateTrackWetnessForLap() {
        updateTrackWetnessForLap(0.10);
    }

    public WeatherConditions(WeatherConditions other) {
        this(other.rainIntensity, other.rainCoverage, other.trackWetness);
    }

    public boolean isWetTrack() {
        return trackWetness >= 0.30;
    }

    /** Zwraca aktualną siłę opadów. */
    public double getRainIntensity() {
        return rainIntensity;
    }

    /** Ustawia siłę opadów. */
    public void setRainIntensity(double rainIntensity) {
        this.rainIntensity = clamp(rainIntensity);
    }

    /** Zwraca pokrycie deszczu na torze. */
    public double getRainCoverage() {
        return rainCoverage;
    }

    /** Ustawia pokrycie deszczu na torze. */
    public void setRainCoverage(double rainCoverage) {
        this.rainCoverage = clamp(rainCoverage);
    }

    /** Zwraca wilgotność asfaltu. */
    public double getTrackWetness() {
        return trackWetness;
    }

    /** Ustawia wilgotność asfaltu (np. po ingerencji symulacji). */
    public void setTrackWetness(double trackWetness) {
        this.trackWetness = clamp(trackWetness);
    }

    @Override
    public String toString() {
        return "WeatherConditions{" +
                "rainIntensity=" + rainIntensity +
                ", rainCoverage=" + rainCoverage +
                ", trackWetness=" + trackWetness +
                '}';
    }

    /**
     * Pomocnicza metoda ograniczająca wartość do przedziału [0.0, 1.0].
     */
    private static double clamp(double value) {
        if (value < 0.0) {
            return 0.0;
        }
        if (value > 1.0) {
            return 1.0;
        }
        return value;
    }
}