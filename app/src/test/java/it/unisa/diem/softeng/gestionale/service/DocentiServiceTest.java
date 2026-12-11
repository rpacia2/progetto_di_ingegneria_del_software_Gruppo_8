package it.unisa.diem.softeng.gestionale.service;

import it.unisa.diem.softeng.gestionale.model.ArchivioDipartimento;
import it.unisa.diem.softeng.gestionale.model.Aula;
import it.unisa.diem.softeng.gestionale.model.Docente;
import it.unisa.diem.softeng.gestionale.model.Prenotazione;
import it.unisa.diem.softeng.gestionale.model.TipoAttivita;
import it.unisa.diem.softeng.gestionale.persistence.ArchivioException;
import it.unisa.diem.softeng.gestionale.persistence.ArchivioRepository;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class DocentiServiceTest {

    private static class RepositoryInMemoria implements ArchivioRepository {
        boolean fallisciAlSalvataggio = false;
        int conteggioSalvataggi = 0;

        @Override
        public ArchivioDipartimento carica() throws ArchivioException {
            return new ArchivioDipartimento();
        }

        @Override
        public void salva(ArchivioDipartimento archivio) throws ArchivioException {
            if (fallisciAlSalvataggio) {
                throw new ArchivioException("Errore simulato su disco");
            }
            conteggioSalvataggi++;
        }
    }

    private ArchivioDipartimento archivio;
    private RepositoryInMemoria repository;
    private ValidazioneService validazione;
    private DocentiService service;

    @Before
    public void setUp() {
        archivio = new ArchivioDipartimento();
        repository = new RepositoryInMemoria();
        validazione = new ValidazioneService();
        service = new DocentiService(archivio, repository, validazione);
    }

    @Test
    public void inserisciEModificaDocenteAggiornanoArchivioESalvano() throws Exception {
        service.inserisciDocente("M.Rossi@unisa.it", "  Mario  ", "  Rossi  ");
        assertTrue(archivio.esisteDocente("m.rossi@unisa.it"));
        assertEquals(1, repository.conteggioSalvataggi);

        service.modificaDocente("m.rossi@unisa.it", "Mario Alberto", "Rossi");
        Docente aggiornato = archivio.trovaDocente("m.rossi@unisa.it").orElseThrow(AssertionError::new);
        assertEquals("Mario Alberto", aggiornato.getNome());
        assertEquals("Rossi", aggiornato.getCognome());
        assertEquals(2, repository.conteggioSalvataggi);
    }

    @Test(expected = DominioException.class)
    public void inserisciDocenteDuplicatoSollevaDominioException() throws Exception {
        service.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
        service.inserisciDocente("M.ROSSI@unisa.it", "Altro", "Nome");
    }

    @Test(expected = DominioException.class)
    public void eliminaDocenteConPrenotazioniAttiveSollevaDominioException() throws Exception {
        service.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
        Aula aula = new Aula("A1", "Aula 1", "F", 0, 100);
        archivio.aggiungiAula(aula);

        Docente docente = archivio.trovaDocente("m.rossi@unisa.it").orElseThrow(AssertionError::new);
        Prenotazione p = new Prenotazione(
                "occ-1",
                null,
                null,
                aula,
                docente,
                TipoAttivita.LEZIONE,
                "Lezione",
                LocalDateTime.of(2026, 12, 10, 9, 0),
                LocalDateTime.of(2026, 12, 10, 11, 0)
        );
        archivio.aggiungiPrenotazioni(Collections.singletonList(p));

        service.eliminaDocente("m.rossi@unisa.it");
    }

    @Test
    public void modificaDocenteRipristinaStatoSeSalvataggioFallisce() throws Exception {
        service.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
        repository.fallisciAlSalvataggio = true;

        try {
            service.modificaDocente("m.rossi@unisa.it", "NomeAlterato", "CognomeAlterato");
            fail("Attesa SalvataggioException");
        } catch (SalvataggioException expected) {
            Docente docente = archivio.trovaDocente("m.rossi@unisa.it").orElseThrow(AssertionError::new);
            assertEquals("Mario", docente.getNome());
            assertEquals("Rossi", docente.getCognome());
        }
    }

    @Test
    public void cercaDocentiFiltraPerTesto() throws Exception {
        service.inserisciDocente("l.bianchi@unisa.it", "Laura", "Bianchi");
        service.inserisciDocente("g.verdi@unisa.it", "Giuseppe", "Verdi");

        List<Docente> trovati = service.cercaDocenti(CriterioDocente.COGNOME, "bianchi", true);
        assertEquals(1, trovati.size());
        assertEquals("l.bianchi@unisa.it", trovati.get(0).getEmail());
    }

    @Test(expected = DominioException.class)
    public void inserisciDocenteSuArchivioSolaLetturaSollevaDominioException() throws Exception {
        ArchivioDipartimento solaLettura = ArchivioDipartimento.vuotoSolaLettura();
        DocentiService serviceSolaLettura = new DocentiService(solaLettura, repository, validazione);

        serviceSolaLettura.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
    }
}