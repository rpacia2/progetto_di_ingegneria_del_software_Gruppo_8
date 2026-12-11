package it.unisa.diem.softeng.gestionale.service;

import it.unisa.diem.softeng.gestionale.model.TipoAttivita;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.Assert.*;

public class ValidazioneServiceTest {

    private ValidazioneService validazione;

    @Before
    public void setUp() {
        validazione = new ValidazioneService();
    }

    @Test
    public void validaENormalizzaTestoRimuoveSpaziEsterni() throws Exception {
        assertEquals("Edificio F", validazione.validaENormalizzaTesto("  Edificio F  ", "Edificio"));
    }

    @Test(expected = ValidazioneException.class)
    public void validaENormalizzaTestoRifiutaVuotoOSoloSpazi() throws Exception {
        validazione.validaENormalizzaTesto("   ", "Denominazione");
    }

    @Test
    public void validaENormalizzaCodiceAulaNormalizzaCorrettamente() throws Exception {
        assertEquals("a1", validazione.validaENormalizzaCodiceAula("  a1  "));
    }

    @Test(expected = ValidazioneException.class)
    public void validaENormalizzaCodiceAulaRifiutaNullo() throws Exception {
        validazione.validaENormalizzaCodiceAula(null);
    }

    @Test
    public void validaENormalizzaEmailNormalizzaInMinuscolo() throws Exception {
        assertEquals("l.bianchi@unisa.it", validazione.validaENormalizzaEmail("  L.Bianchi@unisa.it  "));
    }

    @Test(expected = ValidazioneException.class)
    public void validaENormalizzaEmailRifiutaFormatoNonValido() throws Exception {
        validazione.validaENormalizzaEmail("email-non-valida");
    }

    @Test
    public void validaDatiAulaAccettaDatiValidi() throws Exception {
        validazione.validaDatiAula("P1", "Aula Magna", "Edificio F", 0, 200);
    }

    @Test(expected = ValidazioneException.class)
    public void validaDatiAulaRifiutaCapienzaNonPositiva() throws Exception {
        validazione.validaDatiAula("P1", "Aula Magna", "Edificio F", 0, 0);
    }

    @Test
    public void validaDatiDocenteAccettaDatiValidi() throws Exception {
        validazione.validaDatiDocente("m.rossi@unisa.it", "Mario", "Rossi");
    }

    @Test(expected = ValidazioneException.class)
    public void validaDatiDocenteRifiutaCognomeVuoto() throws Exception {
        validazione.validaDatiDocente("m.rossi@unisa.it", "Mario", "  ");
    }

    @Test
    public void validaCapienzaMinimaAccettaNulloEZerOEPositivo() throws Exception {
        validazione.validaCapienzaMinima(null);
        validazione.validaCapienzaMinima(0);
        validazione.validaCapienzaMinima(50);
    }

    @Test(expected = ValidazioneException.class)
    public void validaCapienzaMinimaRifiutaValoreNegativo() throws Exception {
        validazione.validaCapienzaMinima(-1);
    }

    @Test
    public void validaIntervalloAccettaFineSuccessivaAInizio() throws Exception {
        LocalDateTime inizio = LocalDateTime.of(2026, 12, 10, 9, 0);
        LocalDateTime fine = LocalDateTime.of(2026, 12, 10, 11, 0);
        validazione.validaIntervallo(inizio, fine);
    }

    @Test(expected = ValidazioneException.class)
    public void validaIntervalloRifiutaFineUgualeAPrimaDiInizio() throws Exception {
        LocalDateTime inizio = LocalDateTime.of(2026, 12, 10, 11, 0);
        LocalDateTime fine = LocalDateTime.of(2026, 12, 10, 11, 0);
        validazione.validaIntervallo(inizio, fine);
    }

    @Test
    public void validaFasciaOrariaAccettaFasciaValida() throws Exception {
        validazione.validaFasciaOraria(
                LocalDate.of(2026, 12, 10),
                LocalTime.of(8, 30),
                LocalTime.of(10, 30)
        );
    }

    @Test(expected = ValidazioneException.class)
    public void validaFasciaOrariaRifiutaOraFinePrecedente() throws Exception {
        validazione.validaFasciaOraria(
                LocalDate.of(2026, 12, 10),
                LocalTime.of(10, 30),
                LocalTime.of(9, 0)
        );
    }

    @Test
    public void validaRichiestaSingolaNormalizzaCampi() throws Exception {
        RichiestaPrenotazione richiesta = new RichiestaPrenotazione(
                "  a1  ",
                "  L.Bianchi@unisa.it  ",
                TipoAttivita.LEZIONE,
                "  Ingegneria del Software  ",
                LocalDateTime.of(2026, 12, 10, 9, 0),
                LocalDateTime.of(2026, 12, 10, 11, 0),
                false,
                null
        );

        RichiestaPrenotazione validata = validazione.validaRichiesta(richiesta);
        assertNotNull(validata);
        assertEquals("a1", validata.getCodiceAula());
        assertEquals("l.bianchi@unisa.it", validata.getEmailDocente());
        assertEquals("Ingegneria del Software", validata.getDenominazione());
        assertFalse(validata.isRicorrenteSettimanale());
        assertNull(validata.getDataTermineRicorrenza());
    }

    @Test(expected = ValidazioneException.class)
    public void validaRichiestaRicorrenteSenzaDataTermineSollevaEccezione() throws Exception {
        RichiestaPrenotazione richiesta = new RichiestaPrenotazione(
                "A1",
                "l.bianchi@unisa.it",
                TipoAttivita.LEZIONE,
                "Lezione",
                LocalDateTime.of(2026, 12, 10, 9, 0),
                LocalDateTime.of(2026, 12, 10, 11, 0),
                true,
                null
        );

        validazione.validaRichiesta(richiesta);
    }
}