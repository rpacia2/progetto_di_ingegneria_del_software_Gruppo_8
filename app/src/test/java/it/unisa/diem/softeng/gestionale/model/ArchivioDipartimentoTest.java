package it.unisa.diem.softeng.gestionale.model;

import org.junit.Test;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.Assert.*;

public class ArchivioDipartimentoTest {

    @Test(expected = IllegalStateException.class)
    public void archivioSolaLetturaBloccaAggiuntaAula() {
        ArchivioDipartimento solaLettura = ArchivioDipartimento.vuotoSolaLettura();
        assertTrue(solaLettura.isSolaLettura());
        solaLettura.aggiungiAula(new Aula("A1", "Aula 1", "F", 0, 50));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void getTutteLeAuleRestituisceListaNonModificabile() {
        ArchivioDipartimento archivio = new ArchivioDipartimento();
        archivio.getTutteLeAule().add(new Aula("A1", "Aula 1", "F", 0, 50));
    }

    @Test
    public void snapshotERipristinoRipristinanoRiferimentiPrenotazione() {
        ArchivioDipartimento archivio = new ArchivioDipartimento();
        Aula aula = new Aula("A1", "Nome Originale", "F", 0, 100);
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        archivio.aggiungiAula(aula);
        archivio.aggiungiDocente(docente);

        Prenotazione p = new Prenotazione(
                "occ-passata",
                null,
                null,
                aula,
                docente,
                TipoAttivita.LEZIONE,
                "Lezione Passata",
                LocalDateTime.of(2020, 1, 10, 9, 0),
                LocalDateTime.of(2020, 1, 10, 11, 0)
        );
        archivio.aggiungiPrenotazioni(Collections.singletonList(p));
        assertTrue(archivio.haPrenotazioniPerAula("A1"));
        assertTrue(archivio.haPrenotazioniPerDocente("m.rossi@unisa.it"));

        ArchivioDipartimento backup = archivio.creaCopiaDiSicurezza();
        archivio.modificaAula("A1", "Nome Modificato", "G", 2, 250);
        archivio.ripristinaDa(backup);

        Aula ripristinata = archivio.trovaAula("A1").orElseThrow(AssertionError::new);
        assertEquals("Nome Originale", ripristinata.getNome());
        assertEquals(100, ripristinata.getCapienza());
        assertEquals("Nome Originale", archivio.getTutteLePrenotazioni().get(0).getAula().getNome());
    }
}