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

public class AuleServiceTest {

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
    private AuleService service;

    @Before
    public void setUp() {
        archivio = new ArchivioDipartimento();
        repository = new RepositoryInMemoria();
        validazione = new ValidazioneService();
        service = new AuleService(archivio, repository, validazione);
    }

    @Test
    public void inserisciEModificaAulaAggiornanoArchivioESalvano() throws Exception {
        service.inserisciAula("A1", "  Aula 1  ", "  Edificio F  ", 0, 100);
        assertTrue(archivio.esisteAula("A1"));
        assertEquals(1, repository.conteggioSalvataggi);

        service.modificaAula("A1", "Aula 1 Ristrutturata", "Edificio F", 1, 120);
        Aula aggiornata = archivio.trovaAula("A1").orElseThrow(AssertionError::new);
        assertEquals("Aula 1 Ristrutturata", aggiornata.getNome());
        assertEquals(1, aggiornata.getPiano());
        assertEquals(120, aggiornata.getCapienza());
        assertEquals(2, repository.conteggioSalvataggi);
    }

    @Test(expected = DominioException.class)
    public void inserisciAulaDuplicataSollevaDominioException() throws Exception {
        service.inserisciAula("A1", "Aula 1", "Edificio F", 0, 100);
        service.inserisciAula("A1", "Altra Aula", "Edificio F", 0, 80);
    }

    @Test(expected = DominioException.class)
    public void eliminaAulaConPrenotazioniAttiveSollevaDominioException() throws Exception {
        service.inserisciAula("A1", "Aula 1", "Edificio F", 0, 100);
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        archivio.aggiungiDocente(docente);

        Aula aula = archivio.trovaAula("A1").orElseThrow(AssertionError::new);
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

        service.eliminaAula("A1");
    }

    @Test
    public void modificaAulaRipristinaStatoSeSalvataggioFallisce() throws Exception {
        service.inserisciAula("A1", "Originale", "Edificio F", 0, 100);
        repository.fallisciAlSalvataggio = true;

        try {
            service.modificaAula("A1", "Modificata", "Edificio F", 2, 250);
            fail("Attesa SalvataggioException");
        } catch (SalvataggioException expected) {
            Aula aula = archivio.trovaAula("A1").orElseThrow(AssertionError::new);
            assertEquals("Originale", aula.getNome());
            assertEquals(0, aula.getPiano());
            assertEquals(100, aula.getCapienza());
        }
    }

    @Test
    public void cercaAuleFiltraPerNomeECapienzaMinima() throws Exception {
    service.inserisciAula("A1", "Laboratorio Software", "F", 0, 50);
    service.inserisciAula("A2", "Laboratorio Reti", "F", 1, 180);
    service.inserisciAula("B1", "Laboratorio Chimica", "G", 0, 200);

    List<Aula> filtrate = service.cercaAule("laboratorio", null, 100, true);
    assertEquals(2, filtrate.size());
    assertEquals("A2", filtrate.get(0).getCodice());
    assertEquals("B1", filtrate.get(1).getCodice());
}

    @Test(expected = DominioException.class)
    public void inserisciAulaSuArchivioSolaLetturaSollevaDominioException() throws Exception {
        ArchivioDipartimento solaLettura = ArchivioDipartimento.vuotoSolaLettura();
        assertTrue(solaLettura.isSolaLettura());
        
        AuleService serviceSolaLettura = new AuleService(solaLettura, repository, validazione);
        serviceSolaLettura.inserisciAula("A1", "Aula 1", "F", 0, 100);
    }
}