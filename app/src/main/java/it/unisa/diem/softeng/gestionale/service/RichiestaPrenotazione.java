/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestionale.service;

import it.unisa.diem.softeng.gestionale.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @file RichiestaPrenotazione.java
 *
 * @brief DTO (Data Transfer Object) immutabile che incapsula i dati di una richiesta di prenotazione.
 *
 * Trasporta verso il layer di servizio le informazioni relative a prenotazioni singole
 * o ricorrenti settimanali: aula, docente, tipologia attività, denominazione, intervallo
 * temporale iniziale, flag di ricorrenza settimanale e data termine ricorrenza.
 *
 * @author Raffaele Pacia
 * @date 2026-12-07
 * @version 1.0
 *
 * @invariant Tutti i campi sono final; se ricorrenteSettimanale è false,
 * dataTermineRicorrenza è null.
 * @see ValidazioneService::validaRichiesta(RichiestaPrenotazione)
 * @see PianificatoreSerieEConflitti::generaOccorrenzeSettimanali(RichiestaPrenotazione, Aula, Docente)
 * @see PrenotazioniService::inserisciPrenotazione(RichiestaPrenotazione)
 */
public final class RichiestaPrenotazione {

    private final String codiceAula;
    private final String emailDocente;
    private final TipoAttivita tipoAttivita;
    private final String denominazione;
    private final LocalDateTime inizio;
    private final LocalDateTime fine;
    private final boolean ricorrenteSettimanale;
    private final LocalDate dataTermineRicorrenza;

    /**
     * @brief Costruisce un DTO immutabile per una richiesta di prenotazione.
     *
     * @param[in] codiceAula Codice identificativo dell'aula richiesta.
     * @param[in] emailDocente Indirizzo e-mail del docente referente.
     * @param[in] tipoAttivita Tipologia dell'attività da svolgere.
     * @param[in] denominazione Denominazione o titolo della prenotazione.
     * @param[in] inizio Data e ora di inizio della prima/unica occorrenza.
     * @param[in] fine Data e ora di fine della prima/unica occorrenza.
     * @param[in] ricorrenteSettimanale True se la prenotazione si ripete settimanalmente.
     * @param[in] dataTermineRicorrenza Data limite di ricorrenza, oppure null se singola.
     *
     * @pre Nessun vincolo sintattico imposto prima della validazione in ValidazioneService.
     * @post Viene creata un'istanza immutabile di RichiestaPrenotazione.
     * @see ValidazioneService::validaRichiesta(RichiestaPrenotazione)
     */
    public RichiestaPrenotazione(
            String codiceAula,
            String emailDocente,
            TipoAttivita tipoAttivita,
            String denominazione,
            LocalDateTime inizio,
            LocalDateTime fine,
            boolean ricorrenteSettimanale,
            LocalDate dataTermineRicorrenza) {
        
        this.codiceAula = codiceAula;
        this.emailDocente = emailDocente;
        this.tipoAttivita = tipoAttivita;
        this.denominazione = denominazione;
        this.inizio = inizio;
        this.fine = fine;
        this.ricorrenteSettimanale = ricorrenteSettimanale;
        this.dataTermineRicorrenza = dataTermineRicorrenza;
    
        
    }

    /**
     * @brief Restituisce il codice dell'aula richiesto.
     *
     * @return Codice dell'aula.
     * @see getEmailDocente()
     */
    public String getCodiceAula() {
        return codiceAula;
    }

    /**
     * @brief Restituisce l'e-mail del docente associato alla richiesta.
     *
     * @return Indirizzo e-mail del docente.
     * @see getCodiceAula()
     */
    public String getEmailDocente() {
        return emailDocente;
    }

    /**
     * @brief Restituisce il tipo di attività della prenotazione.
     *
     * @return Valore di TipoAttivita.
     * @see TipoAttivita
     */
    public TipoAttivita getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Restituisce la denominazione della prenotazione.
     *
     * @return Denominazione testuale.
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Restituisce l'istante di inizio della prenotazione.
     *
     * @return Data e ora di inizio.
     * @see getFine()
     */
    public LocalDateTime getInizio() {
        return inizio;
    }

    /**
     * @brief Restituisce l'istante di fine della prenotazione.
     *
     * @return Data e ora di fine.
     * @see getInizio()
     */
    public LocalDateTime getFine() {
        return fine;
    }

    /**
     * @brief Indica se la prenotazione ha ricorrenza settimanale.
     *
     * @return True se ricorrente settimanalmente, false se singola.
     * @see getDataTermineRicorrenza()
     */
    public boolean isRicorrenteSettimanale() {
        return ricorrenteSettimanale;
    }

    /**
     * @brief Restituisce la data di termine per le richieste ricorrenti.
     *
     * @return Data di termine ricorrenza, oppure null se prenotazione singola.
     * @see isRicorrenteSettimanale()
     */
    public LocalDate getDataTermineRicorrenza() {
        return dataTermineRicorrenza;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
    if (!(o instanceof RichiestaPrenotazione)) return false;
    RichiestaPrenotazione that = (RichiestaPrenotazione) o;
    return ricorrenteSettimanale == that.ricorrenteSettimanale
            && Objects.equals(codiceAula, that.codiceAula)
            && Objects.equals(emailDocente, that.emailDocente)
            && tipoAttivita == that.tipoAttivita
            && Objects.equals(denominazione, that.denominazione)
            && Objects.equals(inizio, that.inizio)
            && Objects.equals(fine, that.fine)
            && Objects.equals(dataTermineRicorrenza, that.dataTermineRicorrenza);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            codiceAula,
            emailDocente,
            tipoAttivita,
            denominazione,
            inizio,
            fine,
            ricorrenteSettimanale,
            dataTermineRicorrenza
    );

    }
}