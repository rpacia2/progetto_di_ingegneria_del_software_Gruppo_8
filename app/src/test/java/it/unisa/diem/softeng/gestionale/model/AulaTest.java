package it.unisa.diem.softeng.gestionale.model;

import org.junit.Test;

import static org.junit.Assert.*;

public class AulaTest {

    @Test
    public void normalizzaCodicePreservaCaseEApplicaTrim() {
        assertEquals("A1", Aula.normalizzaCodice("  A1  "));
        assertEquals("a1", Aula.normalizzaCodice("a1"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void normalizzaCodiceRifiutaNull() {
        Aula.normalizzaCodice(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void normalizzaCodiceRifiutaVuota() {
        Aula.normalizzaCodice("   ");
    }

    @Test
    public void costruttoreValidoENormalizzaCampi() {
        Aula aula = new Aula("  P3  ", "  Aula P3  ", "  F  ", 2, 120);
        assertEquals("P3", aula.getCodice());
        assertEquals("Aula P3", aula.getNome());
        assertEquals("F", aula.getEdificio());
        assertEquals(2, aula.getPiano());
        assertEquals(120, aula.getCapienza());
    }

    @Test(expected = IllegalArgumentException.class)
    public void costruttoreRifiutaCapienzaZero() {
        new Aula("A1", "Aula Magna", "F", 0, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void costruttoreRifiutaNomeVuoto() {
        new Aula("A1", "  ", "F", 0, 50);
    }

    @Test
    public void costruttoreCopiaCreaIstanzaSeparata() {
        Aula originale = new Aula("A1", "Aula Magna", "F", 0, 200);
        Aula copia = new Aula(originale);
        assertEquals(originale, copia);
        assertNotSame(originale, copia);
        assertEquals(originale.getNome(), copia.getNome());
        assertEquals(originale.getCapienza(), copia.getCapienza());
    }

    @Test(expected = IllegalArgumentException.class)
    public void costruttoreCopiaRifiutaNull() {
        new Aula((Aula) null);
    }

    @Test
    public void equalsEHashCodeBasatiSuCodiceCaseSensitive() {
        Aula maiuscola = new Aula("Lab1", "Lab A", "F", 1, 30);
        Aula stessoCodice = new Aula("Lab1", "Lab B", "G", 2, 40);
        Aula diversoCase = new Aula("lab1", "Lab A", "F", 1, 30);

        assertEquals(maiuscola, stessoCodice);
        assertEquals(maiuscola.hashCode(), stessoCodice.hashCode());
        assertNotEquals(maiuscola, diversoCase);
    }

    @Test
    public void setterPackagePrivateValidanoCampi() {
        Aula aula = new Aula("A1", "Aula 1", "F", 0, 50);
        aula.setNome("  Nuovo Nome  ");
        aula.setEdificio("  Edificio G  ");
        aula.setPiano(-1);
        aula.setCapienza(80);

        assertEquals("Nuovo Nome", aula.getNome());
        assertEquals("Edificio G", aula.getEdificio());
        assertEquals(-1, aula.getPiano());
        assertEquals(80, aula.getCapienza());
    }
}