/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestionale.service;

import it.unisa.diem.softeng.gestionale.model.Aula;
import it.unisa.diem.softeng.gestionale.model.Docente;
import it.unisa.diem.softeng.gestionale.model.Prenotazione;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * @file ValidazioneService.java
 *
 * @brief Servizio stateless di validazione applicativa e normalizzazione input.
 *
 * Funge da punto centrale di validazione per i dati provenienti dalla GUI e converte
 * le IllegalArgumentException sollevate dagli invarianti delle entità del model
 * in ValidazioneException, evitando duplicazioni di regole sintattiche.
 *
 * @author Raffaele Pacia
 * @date 2026-12-07
 * @version 1.0
 *
 * @invariant La classe non mantiene stato mutabile tra le invocazioni.
 * @see ValidazioneException
 * @see RichiestaPrenotazione
 * @see Aula
 * @see Docente
 * @see Prenotazione
 */
public class ValidazioneService {
    
    /**
     * @brief Costruisce un'istanza stateless di ValidazioneService.
     *
     * @post L'istanza è pronta per validare e normalizzare dati applicativi.
     */
    public ValidazioneService() {
    }

    /**
     * @brief Valida e normalizza una stringa testuale generica.
     *
     * Rimuove gli spazi esterni tramite trim e verifica che il valore non sia null o vuoto.
     *
     * @param[in] valore Stringa da validare e normalizzare.
     * @param[in] nomeCampo Nome del campo usato nei messaggi di errore.
     * @return Stringa normalizzata senza spazi perimetrali.
     * @throws ValidazioneException Se valore è null o vuoto dopo il trim.
     *
     * @pre nomeCampo identificativo del campo in ingresso.
     * @post Restituisce una stringa non nulla e non vuota.
     * @see validaDatiAula(String, String, String, int, int)
     * @see validaDatiDocente(String, String, String)
     */
    public String validaENormalizzaTesto(String valore, String nomeCampo) throws ValidazioneException {
        if (valore == null || valore.trim().isEmpty()) {
            throw new ValidazioneException("Il campo '" + nomeCampo + "' è obbligatorio e non può essere vuoto.");
        }
        return valore.trim();

    }

    /**
     * @brief Valida e normalizza un codice aula delegando a Aula::normalizzaCodice(String).
     *
     * Preserva il case (case-sensitive) ed applica trim secondo PR-01.
     *
     * @param[in] codice Codice aula da validare e normalizzare.
     * @return Codice aula normalizzato.
     * @throws ValidazioneException Se il codice non rispetta i vincoli di formato.
     *
     * @pre codice rappresenta il codice inserito per un'aula.
     * @post Restituisce un codice aula normalizzato case-sensitive.
     * @see Aula::normalizzaCodice(String)
     * @see validaDatiAula(String, String, String, int, int)
     */
    public String validaENormalizzaCodiceAula(String codice) throws ValidazioneException {
       try {
            return Aula.normalizzaCodice(codice);
        } catch (IllegalArgumentException e) {
            throw new ValidazioneException(e.getMessage(), e);
        }
    }


    /**
     * @brief Valida e normalizza un indirizzo e-mail delegando a Docente::normalizzaEmail(String).
     *
     * Applica trim e conversione in minuscolo con Locale::ROOT secondo PR-01.
     *
     * @param[in] email Indirizzo e-mail da validare e normalizzare.
     * @return Indirizzo e-mail normalizzato in minuscolo.
     * @throws ValidazioneException Se l'e-mail è nulla o non valida sintatticamente.
     *
     * @pre email rappresenta l'indirizzo del docente.
     * @post Restituisce l'e-mail normalizzata con Locale::ROOT.
     * @see Docente::normalizzaEmail(String)
     * @see validaDatiDocente(String, String, String)
     */
    public String validaENormalizzaEmail(String email) throws ValidazioneException {
        
        try {
            return Docente.normalizzaEmail(email);
        } catch (IllegalArgumentException e) {
            throw new ValidazioneException(e.getMessage(), e);
        }
    }

    /**
     * @brief Valida i dati completi di un'aula (ED1.1).
     *
     * Verifica i campi testuali, la capienza strettamente maggiore di zero e la coerenza
     * con i vincoli del costruttore di Aula.
     *
     * @param[in] codice Codice identificativo dell'aula.
     * @param[in] nome Nome dell'aula.
     * @param[in] edificio Edificio di appartenenza.
     * @param[in] piano Piano dell'edificio.
     * @param[in] capienza Capienza massima dell'aula (deve essere maggiore di 0).
     * @throws ValidazioneException Se uno o più dati dell'aula non sono validi.
     *
     * @pre capienza > 0 per un'aula valida.
     * @post Tutti i parametri risultano conformi ai vincoli dell'entità Aula.
     * @see Aula
     * @see AuleService::inserisciAula(String, String, String, int, int)
     */
    public void validaDatiAula(String codice, String nome, String edificio, int piano, int capienza) throws ValidazioneException{
        try {
            new Aula(codice, nome, edificio, piano, capienza);
        } catch (IllegalArgumentException e) {
            throw new ValidazioneException(e.getMessage(), e);
        }
    }

    /**
     * @brief Valida i dati completi di un docente (ED1.2).
     *
     * Controlla e-mail, nome e cognome in coerenza con i vincoli del costruttore di Docente.
     *
     * @param[in] email Indirizzo e-mail del docente.
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @throws ValidazioneException Se uno o più dati del docente non sono validi.
     *
     * @pre email, nome e cognome devono soddisfare i vincoli di Docente.
     * @post I dati risultano validi secondo il modello del docente.
     * @see Docente
     * @see DocentiService::inserisciDocente(String, String, String)
     */
    public void validaDatiDocente(String email, String nome, String cognome)
            throws ValidazioneException {
        try {
            new Docente(email, nome, cognome);
        } catch (IllegalArgumentException e) {
            throw new ValidazioneException(e.getMessage(), e);
        }

    }

    /**
     * @brief Valida il filtro opzionale di capienza minima.
     *
     * Ammette valore null (nessun vincolo minimo) ma rifiuta valori negativi.
     *
     * @param[in] valore Capienza minima richiesta, oppure null.
     * @throws ValidazioneException Se valore è minore di zero.
     *
     * @post Se non solleva eccezione, valore è null oppure non negativo.
     * @see AuleService::cercaAule(String, String, Integer, boolean)
     */
    public void validaCapienzaMinima(Integer valore) throws ValidazioneException {
        if (valore != null && valore < 0) {
            throw new ValidazioneException("La capienza minima non può essere negativa.");
        }

    }

    /**
     * @brief Valida un intervallo temporale delegando a Prenotazione::validaIntervallo.
     *
     * Verifica che l'istante di fine sia successivo all'istante di inizio (FI19).
     *
     * @param[in] inizio Istante iniziale dell'intervallo.
     * @param[in] fine Istante finale dell'intervallo.
     * @post Se non solleva eccezione, l'intervallo temporale è valido.
     * @throws ValidazioneException Se inizio o fine sono null oppure fine non è successiva a inizio.
     * @pre fine.isAfter(inizio).
     * @see Prenotazione::validaIntervallo(LocalDateTime, LocalDateTime)
     */
    public void validaIntervallo(LocalDateTime inizio, LocalDateTime fine) throws ValidazioneException {
        try {
            Prenotazione.validaIntervallo(inizio, fine);
        } catch (IllegalArgumentException e) {
            throw new ValidazioneException(e.getMessage(), e);
        }

    }

    /**
     * @brief Valida una fascia oraria giornaliera per la ricerca disponibilità (UC-07).
     *
     * Controlla che data, oraInizio e oraFine siano non nulli e che oraFine sia successiva a oraInizio.
     *
     * @param[in] data Data di riferimento.
     * @param[in] oraInizio Ora di inizio della fascia.
     * @param[in] oraFine Ora di fine della fascia.
     * @throws ValidazioneException Se i parametri sono nulli o oraFine non è successiva a oraInizio.
     *
     * @pre oraFine.isAfter(oraInizio).
     * @post La fascia oraria è sintatticamente valida.
     * @see PrenotazioniService::cercaAuleDisponibili(LocalDate, LocalTime, LocalTime)
     */
    public void validaFasciaOraria(LocalDate data, LocalTime oraInizio, LocalTime oraFine)
            throws ValidazioneException {
        if (data == null) {
            throw new ValidazioneException("La data della fascia oraria è obbligatoria.");
        }
        if (oraInizio == null || oraFine == null) {
            throw new ValidazioneException("Gli orari di inizio e fine sono obbligatori.");
        }
        if (!oraFine.isAfter(oraInizio)) {
            throw new ValidazioneException("L'ora di fine deve essere successiva all'ora di inizio.");
        }

        
    }

    /**
     * @brief Valida e normalizza una RichiestaPrenotazione (PR-03, UC-08 5a).
     *
     * Controlla campi obbligatori, intervallo temporale e, in caso di richiesta ricorrente
     * settimanale, che dataTermineRicorrenza non sia null né precedente alla data di inizio.
     *
     * @param[in] r Richiesta di prenotazione da validare.
     * @return Nuova RichiestaPrenotazione con campi normalizzati.
     * @throws ValidazioneException Se la richiesta o i suoi parametri non sono validi.
     *
     * @pre r non deve essere null.
     * @post Restituisce una richiesta normalizzata pronta per la pianificazione.
     * @see RichiestaPrenotazione
     * @see PrenotazioniService::inserisciPrenotazione(RichiestaPrenotazione)
     */
    public RichiestaPrenotazione validaRichiesta(RichiestaPrenotazione r) throws ValidazioneException {
    
         if (r == null) {
            throw new ValidazioneException("La richiesta di prenotazione non può essere nulla.");
        }
        String codiceAulaNorm = validaENormalizzaCodiceAula(r.getCodiceAula());
        String emailDocenteNorm = validaENormalizzaEmail(r.getEmailDocente());
        if (r.getTipoAttivita() == null) {
            throw new ValidazioneException("Il tipo di attività è obbligatorio.");
        }
        String denominazioneNorm = validaENormalizzaTesto(r.getDenominazione(), "Denominazione");
        validaIntervallo(r.getInizio(), r.getFine());

        LocalDate dataTermine = null;
        if (r.isRicorrenteSettimanale()) {
            if (r.getDataTermineRicorrenza() == null) {
                throw new ValidazioneException("Per una prenotazione ricorrente è obbligatorio specificare la data di termine.");
            }
            if (r.getDataTermineRicorrenza().isBefore(r.getInizio().toLocalDate())) {
                throw new ValidazioneException("La data di termine della ricorrenza non può precedere la data di inizio.");
            }
            dataTermine = r.getDataTermineRicorrenza();
        }

        return new RichiestaPrenotazione(
                codiceAulaNorm,
                emailDocenteNorm,
                r.getTipoAttivita(),
                denominazioneNorm,
                r.getInizio(),
                r.getFine(),
                r.isRicorrenteSettimanale(),
                dataTermine
        );
    }
}