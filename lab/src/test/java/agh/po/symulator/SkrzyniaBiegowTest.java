package agh.po.symulator;

import org.junit.Test;
import static org.junit.Assert.*;

public class SkrzyniaBiegowTest {

    @Test
    public void testZmianaBiegowZeSprzeglem() throws Exception {
        Sprzeglo sprzeglo = new Sprzeglo("SACHS", "RCS", 15.0, 800.0);
        double[] przelozenia = {-0.2694, 0.1905, 0.4604, 0.5814};
        SkrzyniaBiegow skrzynia = new SkrzyniaBiegow("ZF", "8HP", 85.0, 3500.0, 3, sprzeglo, przelozenia);

        assertEquals(0, skrzynia.getAktBieg());

        sprzeglo.wcisnij();
        skrzynia.zwiekszBieg();
        assertEquals(1, skrzynia.getAktBieg());
        assertEquals(0.1905, skrzynia.getAktPrzelozenie(), 1e-6);

        skrzynia.zwiekszBieg();
        assertEquals(2, skrzynia.getAktBieg());

        // Nie przekracza maksymalnego biegu (3)
        skrzynia.zwiekszBieg();
        skrzynia.zwiekszBieg();
        assertEquals(3, skrzynia.getAktBieg());

        // Redukcja aż do wstecznego (-1) i nie niżej
        skrzynia.zmniejszBieg();
        skrzynia.zmniejszBieg();
        skrzynia.zmniejszBieg();
        skrzynia.zmniejszBieg();
        skrzynia.zmniejszBieg();
        assertEquals(-1, skrzynia.getAktBieg());
        assertEquals(-0.2694, skrzynia.getAktPrzelozenie(), 1e-6);
    }

    @Test
    public void testWyjatekBezSprzegla() throws Exception {
        Sprzeglo sprzeglo = new Sprzeglo("SACHS", "RCS", 15.0, 800.0);
        double[] przelozenia = {-0.2694, 0.1905, 0.4604};
        SkrzyniaBiegow skrzynia = new SkrzyniaBiegow("ZF", "8HP", 85.0, 3500.0, 2, sprzeglo, przelozenia);

        try {
            skrzynia.zwiekszBieg();
            fail("Oczekiwano wyjątku przy próbie zwiększenia biegu bez sprzęgła");
        } catch (Exception e) {
            assertNotNull(e.getMessage());
        }

        try {
            skrzynia.zmniejszBieg();
            fail("Oczekiwano wyjątku przy próbie zmniejszenia biegu bez sprzęgła");
        } catch (Exception e) {
            assertNotNull(e.getMessage());
        }

        assertEquals(0, skrzynia.getAktBieg());
    }
}