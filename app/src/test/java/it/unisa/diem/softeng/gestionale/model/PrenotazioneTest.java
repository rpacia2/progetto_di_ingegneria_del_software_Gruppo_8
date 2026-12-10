package it.unisa.diem.softeng.gestionale.model;

import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.*;

public class PrenotazioneTest {

    private Aula aulaTest() {
        return new Aula("A1", "Aula Magna", "F", 0, 200);
    }

    private Docente docenteTest() {
        return new Docente("m.rossi@unisa.it", "Mario", "Rossi");
    }

    @Test(expected = IllegalArgumentException.class)
    public void validaIntervalloRifiutaFineUgualeAInizio() {
        LocalDateTime t = LocalDateTime.of(2026, 12, 8, 9, 0);
        Prenotazione.validaIntervallo(t, t);
    }

    @Test
    public void sovrapposizioneRispettaIntervalloSemiaperto() {
        Prenotazione p = new Prenotazione(
                "occ-1",
                null,
                null,
                aulaTest(),
                docenteTest(),
                TipoAttivita.LEZIONE,
                "Ingegneria del Software",
                LocalDateTime.of(2026, 12, 7, 23, 0),
                LocalDateTime.of(2026, 12, 8, 9, 0)
        );

        assertFalse(p.appartieneASerie());
        assertTrue(p.siSovrapponeA(
                LocalDateTime.of(2026, 12, 8, 8, 30),
                LocalDateTime.of(2026, 12, 8, 9, 30)));
        assertFalse(p.siSovrapponeA(
                LocalDateTime.of(2026, 12, 8, 9, 0),
                LocalDateTime.of(2026, 12, 8, 9, 30)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void costruttoreRifiutaSerieSenzaDataTermine() {
        new Prenotazione(
                "occ-1",
                "serie-1",
                null,
                aulaTest(),
                docenteTest(),
                TipoAttivita.SEMINARIO,
                "Seminario",
                LocalDateTime.of(2026, 12, 10, 9, 0),
                LocalDateTime.of(2026, 12, 10, 11, 0)
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void costruttoreRifiutaInizioSuccessivoATermineSerie() {
        new Prenotazione(
                "occ-1",
                "serie-1",
                LocalDate.of(2026, 12, 10),
                aulaTest(),
                docenteTest(),
                TipoAttivita.ESAME,
                "Esame",
                LocalDateTime.of(2026, 12, 11, 9, 0),
                LocalDateTime.of(2026, 12, 11, 11, 0)
        );
    }
}