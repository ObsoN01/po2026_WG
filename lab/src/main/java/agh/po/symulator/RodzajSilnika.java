package agh.po.symulator;

/**
 * Rodzaj silnika dostępny do wyboru przy dodawaniu nowego samochodu.
 * Enum nie trzyma gotowego obiektu Silnik (silnik ma stan - obroty),
 * tylko tworzy nowy egzemplarz na zyczenie (metoda utworz()).
 */
public enum RodzajSilnika {
    BMW_B58TU2("BMW", "B58TU2", 180.0, 8000.0, 7000, 800),
    TOYOTA_G16E_GTS("Toyota", "G16E-GTS", 109.0, 18000.0, 7200, 800),
    TOYOTA_2GR_FSE("Toyota", "2GR-FSE", 163.0, 14000.0, 6800, 750);

    private final String producent;
    private final String model;
    private final double waga;
    private final double cena;
    private final int maxObroty;
    private final int minObroty;

    RodzajSilnika(String producent, String model, double waga, double cena,
                  int maxObroty, int minObroty) {
        this.producent = producent;
        this.model = model;
        this.waga = waga;
        this.cena = cena;
        this.maxObroty = maxObroty;
        this.minObroty = minObroty;
    }

    /**
     * Tworzy nowy, niezalezny egzemplarz silnika o tych parametrach.
     */
    public Silnik utworz() {
        return new Silnik(producent, model, waga, cena, maxObroty, minObroty);
    }

    public boolean pasujeDo(Silnik silnik) {
        return silnik != null
                && producent.equals(silnik.getProducent())
                && model.equals(silnik.getModel());
    }

    @Override
    public String toString() {
        return producent + " " + model + " (max " + maxObroty + " RPM)";
    }
}