package agh.po.symulator;

import java.util.ArrayList;
import java.util.List;

public class Samochod extends Thread {
    private Silnik silnik;
    private SkrzyniaBiegow skrzynia;
    private Pozycja aktualnaPozycja;

    private volatile Pozycja cel;

    private boolean stanWlaczenia;
    private String nrRejest;
    private String model;
    private double predkoscMax;

    private final List<SamochodListener> listeners = new ArrayList<>();

    public Samochod() {
        Sprzeglo sprzeglo = new Sprzeglo("SACHS", "RCS 1/200", 15.0, 800.0);
        // indeks 0: wsteczny (-1), indeksy 1..8: biegi 1..8
        double[] przelozenia = {-0.2694, 0.1905, 0.4604, 0.5814, 0.7599, 1.0, 1.2165, 1.5625, 1.85};
        this.skrzynia = new SkrzyniaBiegow("ZF", "8HP", 85.0, 3500.0, 8, sprzeglo, przelozenia);
        this.silnik = new Silnik("BMW", "B58TU2", 180.0, 8000.0, 7000, 800);
        this.aktualnaPozycja = new Pozycja(60, 60);
        this.stanWlaczenia = false;
        this.nrRejest = "KR 00001";
        this.model = "Testowy";
        this.predkoscMax = 250.0;

        setDaemon(true);
        start();
    }

    public Samochod(Silnik silnik, SkrzyniaBiegow skrzynia, Pozycja aktualnaPozycja,
                    String nrRejest, String model, double predkoscMax) {
        this.silnik = silnik;
        this.skrzynia = skrzynia;
        this.aktualnaPozycja = aktualnaPozycja;
        this.stanWlaczenia = false;
        this.nrRejest = nrRejest;
        this.model = model;
        this.predkoscMax = predkoscMax;

        setDaemon(true);
        start();
    }

    public void addListener(SamochodListener l) {
        listeners.add(l);
    }

    public void removeListener(SamochodListener l) {
        listeners.remove(l);
    }

    private void notifyListeners() {
        for (SamochodListener l : listeners) {
            l.update();
        }
    }

    @Override
    public void run() {
        double dt = 0.1;
        while (true) {
            Pozycja docelowa = cel;
            if (docelowa != null && !aktualnaPozycja.rowna(docelowa)) {
                aktualnaPozycja.przemiesc(dt, getAktPredkosc(), docelowa);
                notifyListeners();
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    public void jedzDo(Pozycja nowyCel) {
        this.cel = nowyCel;
    }

    public void wlacz() {
        silnik.uruchom();
        skrzynia.wyzerujBieg();
        stanWlaczenia = true;
        notifyListeners();
    }

    public void wylacz() {
        silnik.zatrzymaj();
        skrzynia.wyzerujBieg();
        stanWlaczenia = false;
        notifyListeners();
    }

    public void zwiekszBieg() throws Exception {
        skrzynia.zwiekszBieg();
        notifyListeners();
    }

    public void zmniejszBieg() throws Exception {
        skrzynia.zmniejszBieg();
        notifyListeners();
    }

    public void wcisnijSprzeglo() {
        skrzynia.getSprzeglo().wcisnij();
        notifyListeners();
    }

    public void zwolnijSprzeglo() {
        skrzynia.getSprzeglo().zwolnij();
        notifyListeners();
    }

    public void zwiekszObroty() {
        silnik.zwiekszObroty(100);
        notifyListeners();
    }

    public void zmniejszObroty() {
        silnik.zmniejszObroty(100);
        notifyListeners();
    }

    public double getWaga() {
        return silnik.getWaga()
                + skrzynia.getWaga()
                + skrzynia.getSprzeglo().getWaga();
    }

    public double getAktPredkosc() {
        if (!stanWlaczenia || skrzynia.getAktBieg() == 0 || skrzynia.getSprzeglo().isStanSprzegla()) {
            return 0.0;
        }
        double predkosc = Math.min(Math.abs(silnik.getObroty() * skrzynia.getAktPrzelozenie() * 0.015), predkoscMax);
        return predkosc;
    }

    public Pozycja getAktPozycja() {
        return aktualnaPozycja;
    }

    public Silnik getSilnik() {
        return silnik;
    }

    public SkrzyniaBiegow getSkrzynia() {
        return skrzynia;
    }

    public boolean isStanWlaczenia() {
        return stanWlaczenia;
    }

    public String getNrRejest() {
        return nrRejest;
    }

    public String getModel() {
        return model;
    }

    public double getPredkoscMax() {
        return predkoscMax;
    }

    public void wyswietlStan() {
        System.out.println("=== Stan samochodu (" + model + ", " + nrRejest + ") ===");
        System.out.println("Włączony: " + stanWlaczenia);
        System.out.println("Obroty silnika: " + silnik.getObroty() + " / " + silnik.getMaxObroty());
        System.out.println("Aktualny bieg: " + skrzynia.getAktBieg());
        System.out.println("Aktualne przełożenie: " + skrzynia.getAktPrzelozenie());
        System.out.println("Sprzęgło wciśnięte: " + skrzynia.getSprzeglo().isStanSprzegla());
        System.out.println("Prędkość: " + getAktPredkosc() + " km/h");
        System.out.println("Pozycja: " + aktualnaPozycja.getPozycja());
        System.out.println("Waga komponentów: " + getWaga() + " kg");
        System.out.println();
    }

    public void setModel(String model) {
        this.model = model;
        notifyListeners();
    }

    public void setNrRejest(String nrRejest) {
        this.nrRejest = nrRejest;
        notifyListeners();
    }

    public void setPredkoscMax(double predkoscMax) {
        this.predkoscMax = predkoscMax;
        notifyListeners();
    }

    public void setSilnik(Silnik silnik) {
        this.silnik = silnik;
        notifyListeners();
    }

    public void setSkrzynia(SkrzyniaBiegow skrzynia) {
        this.skrzynia = skrzynia;
        notifyListeners();
    }
}
