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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.Assert.*;

public class PrenotazioniServiceTest {

    private static class FakeRepository implements ArchivioRepository {
        int chiamateSalva = 0;
        boolean fallisciProssimoSalva = false;

        @Override
        public ArchivioDipartimento carica() {
            return new ArchivioDipartimento();
        }

        @Override
        public void salva(ArchivioDipartimento archivio) throws ArchivioException {
            chiamateSalva++;
            if (fallisciProssimoSalva) {
                throw new ArchivioException("Errore I/O simulato");
            }
        }
    }

    private ArchivioDipartimento archivio;
    private FakeRepository repo;
    private PrenotazioniService service;
    private AuleService auleService;
    private DocentiService docentiService;

    @Before
    public void setUp() throws Exception {
        archivio = new ArchivioDipartimento();
        repo = new FakeRepository();
        ValidazioneService validazione = new ValidazioneService();
        PianificatoreSerieEConflitti pianificatore = new PianificatoreSerieEConflitti();

        auleService = new AuleService(archivio, repo, validazione);
        docentiService = new DocentiService(archivio, repo, validazione);
        service = new PrenotazioniService(archivio, repo, validazione, pianificatore);

        auleService.inserisciAula("A1", "Aula 1", "F", 0, 100);
        auleService.inserisciAula("A2", "Aula 2", "F", 0, 100);
        docentiService.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
        docentiService.inserisciDocente("l.bianchi@unisa.it", "Laura", "Bianchi");
        repo.chiamateSalva = 0;
    }

    @Test
    public void disponibilitaRispettaEstremoSuperioreEscluso() throws Exception {
        service.inserisciPrenotazione(new RichiestaPrenotazione(
                "A1", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Notturna",
                LocalDateTime.of(2026, 12, 7, 23, 0),
                LocalDateTime.of(2026, 12, 8, 9, 0),
                false, null
        ));

        List<Aula> primaRicerca = service.cercaAuleDisponibili(
                LocalDate.of(2026, 12, 8), LocalTime.of(8, 30), LocalTime.of(9, 30));
        assertEquals(1, primaRicerca.size());
        assertEquals("A2", primaRicerca.get(0).getCodice());

        List<Aula> secondaRicerca = service.cercaAuleDisponibili(
                LocalDate.of(2026, 12, 8), LocalTime.of(9, 0), LocalTime.of(9, 30));
        assertEquals(2, secondaRicerca.size());
    }

    @Test
    public void conflittoSuTerzaOccorrenzaAnnullaInteraSerieSenzaSalvare() throws Exception {
        service.inserisciPrenotazione(new RichiestaPrenotazione(
                "A2", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Impegno Altrove",
                LocalDateTime.of(2026, 12, 21, 10, 0),
                LocalDateTime.of(2026, 12, 21, 12, 0),
                false, null
        ));
        repo.chiamateSalva = 0;

        try {
            service.inserisciPrenotazione(new RichiestaPrenotazione(
                    "A1", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Serie 3 Settimane",
                    LocalDateTime.of(2026, 12, 7, 10, 0),
                    LocalDateTime.of(2026, 12, 7, 12, 0),
                    true, LocalDate.of(2026, 12, 21)
            ));
            fail("Attesa DominioException per conflitto docente");
        } catch (DominioException ex) {
            assertTrue(ex.getMessage().contains("m.rossi@unisa.it"));
        }

        assertEquals(1, archivio.getTutteLePrenotazioni().size());
        assertEquals(0, repo.chiamateSalva);
    }

    @Test
    public void cancellaSerieDaIstanteConfermaRimuoveDaSogliaConUnSoloSalva() throws Exception {
        service.inserisciPrenotazione(new RichiestaPrenotazione(
                "A1", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Serie",
                LocalDateTime.of(2026, 12, 7, 23, 0),
                LocalDateTime.of(2026, 12, 8, 8, 0),
                true, LocalDate.of(2026, 12, 14)
        ));
        String idSerie = archivio.getTutteLePrenotazioni().get(0).getIdSerie();
        repo.chiamateSalva = 0;

        int rimosse = service.cancellaSerieDaIstanteConferma(
                idSerie, LocalDateTime.of(2026, 12, 14, 23, 0));

        assertEquals(1, rimosse);
        assertEquals(1, archivio.getTutteLePrenotazioni().size());
        assertEquals(LocalDateTime.of(2026, 12, 7, 23, 0), archivio.getTutteLePrenotazioni().get(0).getInizio());
        assertEquals(1, repo.chiamateSalva);
    }

    @Test(expected = DominioException.class)
    public void eliminaAulaConPrenotazionePassataVieneBloccata() throws Exception {
        service.inserisciPrenotazione(new RichiestaPrenotazione(
                "A1", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Passata",
                LocalDateTime.of(2020, 5, 10, 9, 0),
                LocalDateTime.of(2020, 5, 10, 11, 0),
                false, null
        ));

        auleService.eliminaAula("A1");
    }

    @Test(expected = SalvataggioException.class)
    public void erroreSalvataggioEsegueRollbackSuAulaReferenziata() throws Exception {
        service.inserisciPrenotazione(new RichiestaPrenotazione(
                "A1", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Lezione",
                LocalDateTime.of(2026, 12, 10, 9, 0),
                LocalDateTime.of(2026, 12, 10, 11, 0),
                false, null
        ));

        repo.fallisciProssimoSalva = true;
        try {
            auleService.modificaAula("A1", "Nome Alterato", "F", 0, 500);
        } finally {
            assertEquals("Aula 1", archivio.getTutteLePrenotazioni().get(0).getAula().getNome());
            assertEquals(100, archivio.getTutteLePrenotazioni().get(0).getAula().getCapienza());
        }
    }
}
