package agh.po.symulator;

/**
 * Rodzaj skrzyni biegów dostępny do wyboru przy dodawaniu nowego samochodu.
 * Enum nie trzyma gotowego obiektu SkrzyniaBiegow (skrzynia ma stan - aktualny bieg),
 * tylko tworzy nowy egzemplarz na zyczenie (metoda utworz()).
 */
public enum RodzajSkrzyni {
    MANUAL_5("Manualna 5-biegowa", "ZF", "5MT", 70.0, 2800.0, 5,
            new double[]{-0.30, 0.35, 0.55, 0.80, 1.00, 1.20},
            "SACHS", "RCS 1/200", 15.0, 800.0),

    MANUAL_6("Manualna 6-biegowa", "Getrag", "6MT", 70.0, 2800.0, 6,
            new double[]{-0.2694, 0.1905, 0.4604, 0.5814, 0.7599, 1.00, 1.2165},
            "LUK", "RepSet", 12.0, 650.0),

    AUTOMAT_8("Automat 8-biegowy", "ZF", "8HP", 85.0, 3500.0, 8,
            new double[]{-0.2694, 0.1905, 0.4604, 0.5814, 0.7599,
                    1.0, 1.2165, 1.5625, 1.85},
            "SACHS", "RCS 1/200", 15.0, 800.0);

    private final String nazwa;
    private final String producent;
    private final String model;
    private final double waga;
    private final double cena;
    private final int iloscBiegow;
    private final double[] przelozenia;
    private final String sprzegloProducent;
    private final String sprzegloModel;
    private final double sprzegloWaga;
    private final double sprzegloCena;

    RodzajSkrzyni(String nazwa, String producent, String model, double waga, double cena,
                  int iloscBiegow, double[] przelozenia,
                  String sprzegloProducent, String sprzegloModel,
                  double sprzegloWaga, double sprzegloCena) {
        this.nazwa = nazwa;
        this.producent = producent;
        this.model = model;
        this.waga = waga;
        this.cena = cena;
        this.iloscBiegow = iloscBiegow;
        this.przelozenia = przelozenia;
        this.sprzegloProducent = sprzegloProducent;
        this.sprzegloModel = sprzegloModel;
        this.sprzegloWaga = sprzegloWaga;
        this.sprzegloCena = sprzegloCena;
    }

    /**
     * Tworzy nowy, niezalezny egzemplarz skrzyni biegow (z wlasnym sprzeglem)
     * o tych parametrach.
     */
    public SkrzyniaBiegow utworz() {
        Sprzeglo sprzeglo = new Sprzeglo(sprzegloProducent, sprzegloModel,
                sprzegloWaga, sprzegloCena);
        return new SkrzyniaBiegow(producent, model, waga, cena,
                iloscBiegow, sprzeglo, przelozenia.clone());
    }

    public boolean pasujeDo(SkrzyniaBiegow skrzynia) {
        return skrzynia != null
                && producent.equals(skrzynia.getProducent())
                && model.equals(skrzynia.getModel());
    }

    @Override
    public String toString() {
        return nazwa + " (" + iloscBiegow + " biegów)";
    }
}
