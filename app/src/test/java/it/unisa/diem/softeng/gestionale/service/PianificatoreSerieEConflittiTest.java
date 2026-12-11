package it.unisa.diem.softeng.gestionale.service;

import it.unisa.diem.softeng.gestionale.model.Aula;
import it.unisa.diem.softeng.gestionale.model.Docente;
import it.unisa.diem.softeng.gestionale.model.Prenotazione;
import it.unisa.diem.softeng.gestionale.model.TipoAttivita;
import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.Assert.*;

public class PianificatoreSerieEConflittiTest {

    @Test
    public void generaOccorrenzeSettimanaliIncludeTermineETraslaDurata() {
        PianificatoreSerieEConflitti pianificatore = new PianificatoreSerieEConflitti();
        Aula aula = new Aula("A1", "Aula Magna", "F", 0, 200);
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");

        RichiestaPrenotazione richiesta = new RichiestaPrenotazione(
                "A1",
                "m.rossi@unisa.it",
                TipoAttivita.LEZIONE,
                "Lezione",
                LocalDateTime.of(2026, 12, 7, 23, 0),
                LocalDateTime.of(2026, 12, 9, 8, 0),
                true,
                LocalDate.of(2026, 12, 14)
        );

        List<Prenotazione> serie = pianificatore.generaOccorrenzeSettimanali(richiesta, aula, docente);
        assertEquals(2, serie.size());
        assertEquals(serie.get(0).getIdSerie(), serie.get(1).getIdSerie());
        assertEquals(LocalDate.of(2026, 12, 14), serie.get(0).getDataTermineRicorrenza());
        assertEquals(LocalDate.of(2026, 12, 14), serie.get(1).getDataTermineRicorrenza());
        assertEquals(LocalDateTime.of(2026, 12, 16, 8, 0), serie.get(1).getFine());
    }

    @Test(expected = DominioException.class)
    public void verificaConflittiInterniRilevaOccorrenzaMultiGiornoSuperioreA7Giorni() throws Exception {
        PianificatoreSerieEConflitti pianificatore = new PianificatoreSerieEConflitti();
        Aula aula = new Aula("A1", "Aula Magna", "F", 0, 200);
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");

        RichiestaPrenotazione richiesta = new RichiestaPrenotazione(
                "A1",
                "m.rossi@unisa.it",
                TipoAttivita.ALTRA,
                "Evento Lungo",
                LocalDateTime.of(2026, 12, 1, 9, 0),
                LocalDateTime.of(2026, 12, 10, 18, 0),
                true,
                LocalDate.of(2026, 12, 15)
        );

        List<Prenotazione> serie = pianificatore.generaOccorrenzeSettimanali(richiesta, aula, docente);
        pianificatore.verificaConflittiInterni(serie);
    }
}
