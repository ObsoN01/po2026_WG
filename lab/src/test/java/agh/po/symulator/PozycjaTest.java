package agh.po.symulator;

import org.junit.Test;
import static org.junit.Assert.*;

public class PozycjaTest {
    private static final double EPS = 1e-6;

    @Test
    public void testPrzemiesc() {
        Pozycja p = new Pozycja(0, 0);
        Pozycja cel = new Pozycja(3, 4); // odległość = 5

        // skos
        p.przemiesc(0.1, 25.0, cel);
        assertEquals(1.5, p.getX(), EPS);
        assertEquals(2.0, p.getY(), EPS);

        // za duzy krok
        p.przemiesc(1.0, 100.0, cel);
        assertEquals(3.0, p.getX(), EPS);
        assertEquals(4.0, p.getY(), EPS);

        // jest na celu
        p.przemiesc(0.1, 10.0, cel);
        assertEquals(3.0, p.getX(), EPS);
        assertEquals(4.0, p.getY(), EPS);

        // powrot
        p.przemiesc(0.1, 25.0, new Pozycja(0, 0));
        assertEquals(1.5, p.getX(), EPS);
        assertEquals(2.0, p.getY(), EPS);

        // brak ruchu
        p.przemiesc(0.1, 0.0, cel);
        p.przemiesc(0.1, -10.0, cel);
        p.przemiesc(0.0, 10.0, cel);
        p.przemiesc(0.1, 10.0, null);
        assertEquals(1.5, p.getX(), EPS);
        assertEquals(2.0, p.getY(), EPS);
    }
}