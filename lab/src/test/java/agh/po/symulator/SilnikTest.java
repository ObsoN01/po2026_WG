package agh.po.symulator;

import org.junit.Test;
import static org.junit.Assert.*;

public class SilnikTest {

    @Test
    public void testSilnikObroty() {
        Silnik silnik = new Silnik("BMW", "B58TU2", 180.0, 8000.0, 7000, 800);

        // Wyłączony silnik ma 0 obrotów
        assertEquals(0, silnik.getObroty());

        // Na wyłączonym silniku obroty nie rosną
        silnik.zwiekszObroty(1000);
        assertEquals(0, silnik.getObroty());

        // Uruchomienie – obroty jałowe (minObroty = 800)
        silnik.uruchom();
        assertEquals(800, silnik.getObroty());

        // Zwiększanie obrotów i ograniczenie do maxObroty (7000)
        silnik.zwiekszObroty(2000);
        assertEquals(2800, silnik.getObroty());

        silnik.zwiekszObroty(10000);
        assertEquals(7000, silnik.getObroty());

        // Zmniejszanie obrotów i ograniczenie do minObroty (800)
        silnik.zmniejszObroty(1500);
        assertEquals(5500, silnik.getObroty());

        silnik.zmniejszObroty(10000);
        assertEquals(800, silnik.getObroty());

        // Zatrzymanie silnika zeruje obroty
        silnik.zatrzymaj();
        assertEquals(0, silnik.getObroty());
    }
}