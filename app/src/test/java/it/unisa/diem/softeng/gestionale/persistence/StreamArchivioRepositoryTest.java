package it.unisa.diem.softeng.gestionale.persistence;

import it.unisa.diem.softeng.gestionale.model.ArchivioDipartimento;
import it.unisa.diem.softeng.gestionale.model.Aula;
import it.unisa.diem.softeng.gestionale.model.Docente;
import it.unisa.diem.softeng.gestionale.model.Prenotazione;
import it.unisa.diem.softeng.gestionale.model.TipoAttivita;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.Assert.*;

public class StreamArchivioRepositoryTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private void scriviTestoUtf8(File file, String contenuto) throws Exception {
        try (OutputStreamWriter writer = new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8)) {
            writer.write(contenuto);
        }
    }

    @Test
    public void costruttoreRifiutaPercorsoNullo() {
        try {
            new StreamArchivioRepository(null);
            fail("Attesa IllegalArgumentException per percorsoFile nullo");
        } catch (IllegalArgumentException expected) {
            // Ok
        }
    }

    @Test
    public void primoAvvioSenzaFileRestituisceArchivioOperativoVuoto() throws Exception {
        File principale = new File(folder.getRoot(), "archivio_dipartimento.txt");
        StreamArchivioRepository repo = new StreamArchivioRepository(principale);

        ArchivioDipartimento caricato = repo.carica();

        assertNotNull(caricato);
        assertFalse(caricato.isSolaLettura());
        assertFalse(repo.isSolaLettura());
        assertTrue(caricato.getTutteLeAule().isEmpty());
        assertTrue(caricato.getTuttiIDocenti().isEmpty());
        assertTrue(caricato.getTutteLePrenotazioni().isEmpty());
    }

    @Test(expected = ArchivioException.class)
    public void caricaSuDirectorySollevaArchivioException() throws Exception {
        File dir = folder.newFolder("cartella_archivio");
        StreamArchivioRepository repo = new StreamArchivioRepository(dir);
        repo.carica();
    }

    @Test
    public void salvataggioECaricamentoSerieConCaratteriSpeciali() throws Exception {
        File principale = new File(folder.getRoot(), "archivio_dipartimento.txt");
        StreamArchivioRepository repo = new StreamArchivioRepository(principale);

        ArchivioDipartimento archivio = new ArchivioDipartimento();
        Aula aula = new Aula("A1", "Lab | A\\B", "Edificio F", 1, 80);
        Docente docente = new Docente("doc@unisa.it", "Luigi", "Verdi");
        archivio.aggiungiAula(aula);
        archivio.aggiungiDocente(docente);

        LocalDate termine = LocalDate.of(2026, 12, 14);
        String denominazioneSpeciale = "Riga1\nRiga2|Spec\\End";

        Prenotazione p1 = new Prenotazione(
                "occ-1",
                "serie-1",
                termine,
                aula,
                docente,
                TipoAttivita.LEZIONE,
                denominazioneSpeciale,
                LocalDateTime.of(2026, 12, 7, 23, 0),
                LocalDateTime.of(2026, 12, 9, 8, 0)
        );
        Prenotazione p2 = new Prenotazione(
                "occ-2",
                "serie-1",
                termine,
                aula,
                docente,
                TipoAttivita.LEZIONE,
                denominazioneSpeciale,
                LocalDateTime.of(2026, 12, 14, 23, 0),
                LocalDateTime.of(2026, 12, 16, 8, 0)
        );
        archivio.aggiungiPrenotazioni(Arrays.asList(p1, p2));

        repo.salva(archivio);

        StreamArchivioRepository repoRiapertura = new StreamArchivioRepository(principale);
        ArchivioDipartimento ricaricato = repoRiapertura.carica();

        assertFalse(ricaricato.isSolaLettura());
        assertEquals(1, ricaricato.getTutteLeAule().size());
        assertEquals("Lab | A\\B", ricaricato.getTutteLeAule().get(0).getNome());
        assertEquals(1, ricaricato.getTuttiIDocenti().size());
        assertEquals(2, ricaricato.getTutteLePrenotazioni().size());

        Prenotazione r1 = ricaricato.getTutteLePrenotazioni().get(0);
        Prenotazione r2 = ricaricato.getTutteLePrenotazioni().get(1);
        assertEquals("serie-1", r1.getIdSerie());
        assertEquals("serie-1", r2.getIdSerie());
        assertEquals(termine, r1.getDataTermineRicorrenza());
        assertEquals(termine, r2.getDataTermineRicorrenza());
        assertEquals(LocalDateTime.of(2026, 12, 16, 8, 0), r2.getFine());
        assertEquals(denominazioneSpeciale, r1.getDenominazione());
    }

    @Test
    public void principaleCorrottoConBackupValidoSollevaArchivioExceptionSenzaModificareFile() throws Exception {
        File principale = new File(folder.getRoot(), "archivio_dipartimento.txt");
        File bak = new File(folder.getRoot(), "archivio_dipartimento.txt.bak");

        String contenutoPrincipaleCorrotto = "INTESTAZIONE_ERRATA\n";
        String contenutoBakValido = "ARCHIVIO|1\nAULA|A1|Aula 1|F|0|50\n";
        scriviTestoUtf8(principale, contenutoPrincipaleCorrotto);
        scriviTestoUtf8(bak, contenutoBakValido);

        long dimensioneOriginale = principale.length();
        StreamArchivioRepository repo = new StreamArchivioRepository(principale);

        try {
            repo.carica();
            fail("Attesa ArchivioException per file principale corrotto");
        } catch (ArchivioException expected) {
            assertTrue(repo.isSolaLettura());
            assertTrue(principale.exists());
            assertTrue(bak.exists());
            assertEquals(dimensioneOriginale, principale.length());
        }
    }

    @Test
    public void riavvioConSoloBackupRecuperaStatoS0EConTemporaneoResiduoNonPromuoveTmp() throws Exception {
        File principale = new File(folder.getRoot(), "archivio_dipartimento.txt");
        File bak = new File(folder.getRoot(), "archivio_dipartimento.txt.bak");
        File tmp = new File(folder.getRoot(), "archivio_dipartimento.txt.tmp");

        scriviTestoUtf8(bak, "ARCHIVIO|1\nAULA|A1|Stato S0|F|0|100\n");
        scriviTestoUtf8(tmp, "ARCHIVIO|1\nAULA|A2|Stato S1 Non Pubblicato|F|1|200\n");

        StreamArchivioRepository repo = new StreamArchivioRepository(principale);
        ArchivioDipartimento caricato = repo.carica();

        assertFalse(caricato.isSolaLettura());
        assertTrue(caricato.esisteAula("A1"));
        assertFalse(caricato.esisteAula("A2"));
        assertEquals("Stato S0", caricato.trovaAula("A1").get().getNome());
    }

    @Test
public void bakResiduoObsoletoVieneEliminatoPrimaDellaNuovaPubblicazione() throws Exception {
    File principale = new File(folder.getRoot(), "archivio_dipartimento.txt");
    File bak = new File(folder.getRoot(), "archivio_dipartimento.txt.bak");

    scriviTestoUtf8(principale, "ARCHIVIO|1\nAULA|A1|Stato S0|F|0|50\n");
    scriviTestoUtf8(bak, "BAK_OBSOLETO_NON_VALIDO");

    StreamArchivioRepository repo = new StreamArchivioRepository(principale);
    ArchivioDipartimento archivio = repo.carica();
    archivio.modificaAula("A1", "Stato S1", "F", 0, 120);

    repo.salva(archivio);

    assertTrue(principale.exists());
    assertFalse(bak.exists());

    ArchivioDipartimento ricaricato = new StreamArchivioRepository(principale).carica();
    assertTrue(ricaricato.esisteAula("A1"));
    assertEquals("Stato S1", ricaricato.trovaAula("A1").get().getNome());
    assertEquals(120, ricaricato.trovaAula("A1").get().getCapienza());
}

    @Test(expected = ArchivioException.class)
    public void riletturaCorrottaSuFileRifiutaCaricamentoPerRiferimentoAulaInesistente() throws Exception {
        File principale = new File(folder.getRoot(), "archivio_dipartimento.txt");
        scriviTestoUtf8(principale,
                "ARCHIVIO|1\n"
                        + "DOCENTE|m.rossi@unisa.it|Mario|Rossi\n"
                        + "PRENOTAZIONE|occ-1|||A_INESISTENTE|m.rossi@unisa.it|LEZIONE|Test|2026-12-10T09:00|2026-12-10T11:00\n");

        new StreamArchivioRepository(principale).carica();
    }

    @Test(expected = ArchivioException.class)
    public void riletturaCorrottaRifiutaSerieConDataTermineIncoerente() throws Exception {
        File principale = new File(folder.getRoot(), "archivio_dipartimento.txt");
        scriviTestoUtf8(principale,
                "ARCHIVIO|1\n"
                        + "AULA|A1|Aula 1|F|0|100\n"
                        + "DOCENTE|m.rossi@unisa.it|Mario|Rossi\n"
                        + "PRENOTAZIONE|occ-1|serie-1|2026-12-14|A1|m.rossi@unisa.it|LEZIONE|Test|2026-12-07T09:00|2026-12-07T11:00\n"
                        + "PRENOTAZIONE|occ-2|serie-1|2026-12-21|A1|m.rossi@unisa.it|LEZIONE|Test|2026-12-14T09:00|2026-12-14T11:00\n");

        new StreamArchivioRepository(principale).carica();
    }

    @Test
    public void salvaSuRepositoryInSolaLetturaSollevaArchivioException() throws Exception {
        File principale = new File(folder.getRoot(), "archivio_dipartimento.txt");
        scriviTestoUtf8(principale, "FILE_NON_VALIDO");

        StreamArchivioRepository repo = new StreamArchivioRepository(principale);
        try {
            repo.carica();
            fail("Attesa ArchivioException");
        } catch (ArchivioException expected) {
            assertTrue(repo.isSolaLettura());
        }

        try {
            repo.salva(new ArchivioDipartimento());
            fail("Attesa ArchivioException in sola lettura");
        } catch (ArchivioException expected) {
            // Ok
        }
    }
}