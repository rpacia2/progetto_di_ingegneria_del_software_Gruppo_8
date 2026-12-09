package it.unisa.diem.softeng.gestionale.model;

import org.junit.Test;

import static org.junit.Assert.*;

public class DocenteTest {

    @Test
    public void normalizzaEmailApplicaTrimELowercase() {
        assertEquals("m.rossi@unisa.it", Docente.normalizzaEmail("  M.Rossi@UNISA.IT  "));
    }

    @Test(expected = IllegalArgumentException.class)
    public void normalizzaEmailRifiutaSpazi() {
        Docente.normalizzaEmail("m. rossi@unisa.it");
    }

    @Test(expected = IllegalArgumentException.class)
    public void normalizzaEmailRifiutaDominioSenzaPunto() {
        Docente.normalizzaEmail("m.rossi@localhost");
    }

    @Test(expected = IllegalArgumentException.class)
    public void normalizzaEmailRifiutaDoppioPunto() {
        Docente.normalizzaEmail("m.rossi@unisa..it");
    }

    @Test
    public void costruttoreCopiaEEqualsBasatiSuEmail() {
        Docente d1 = new Docente("L.Bianchi@unisa.it", "  Laura  ", "  Bianchi  ");
        Docente d2 = new Docente(d1);

        assertEquals("l.bianchi@unisa.it", d1.getEmail());
        assertEquals("Laura", d1.getNome());
        assertEquals("Bianchi", d1.getCognome());
        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
        assertNotSame(d1, d2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void costruttoreRifiutaCognomeVuoto() {
        new Docente("a.verdi@unisa.it", "Anna", "   ");
    }
}