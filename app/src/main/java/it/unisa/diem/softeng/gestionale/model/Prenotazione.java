    /**
 * @file Prenotazione.java
 * @brief Definizione della classe di dominio Prenotazione.
 *
 * Modella una singola occorrenza di prenotazione come entita' completamente immutabile
 * (ED1.3), mantenendo relazioni di aggregazione verso Aula e Docente e gestendo
 * sia prenotazioni singole sia serie ricorrenti settimanali (PR-02, PR-03).
 *
 * @author Luigi Russo
 * @date 07/12/2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gestionale.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @brief Entita' immutabile che rappresenta una singola occorrenza di prenotazione (ED1.3).
 *
 * @invariant idOccorrenza != null && !idOccorrenza.trim().isEmpty()
 * @invariant aula != null && docente != null && tipoAttivita != null
 * @invariant denominazione != null && !denominazione.trim().isEmpty()
 * @invariant inizio != null && fine != null && fine.isAfter(inizio)
 * @invariant (idSerie == null && dataTermineRicorrenza == null) ||
 *            (idSerie != null && !idSerie.trim().isEmpty() && dataTermineRicorrenza != null && !inizio.toLocalDate().isAfter(dataTermineRicorrenza))
 * @see Aula
 * @see Docente
 * @see TipoAttivita
 * @see ArchivioDipartimento
 */
public class Prenotazione {

    private final String idOccorrenza;
    private final String idSerie;
    private final LocalDate dataTermineRicorrenza;
    private final Aula aula;
    private final Docente docente;
    private final TipoAttivita tipoAttivita;
    private final String denominazione;
    private final LocalDateTime inizio;
    private final LocalDateTime fine;

    /**
     * @brief Valida che l'intervallo temporale sia coerente (FI19, PR-02).
     *
     * Verifica che entrambi i timestamp siano valorizzati e che l'istante di fine
     * sia strettamente successivo all'istante di inizio.
     *
     * @param[in] inizio Data e ora di inizio dell'intervallo.
     * @param[in] fine   Data e ora di fine dell'intervallo.
     * @pre inizio != null && fine != null && fine.isAfter(inizio)
     * @post L'intervallo [inizio, fine) e' garantito valido e non degenere.
     * @throws IllegalArgumentException Se inizio o fine sono null, o se !fine.isAfter(inizio),
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     */
    public static void validaIntervallo(LocalDateTime inizio, LocalDateTime fine) {

    }

    /**
     * @brief Costruttore completo di Prenotazione (ED1.3, PR-03).
     *
     * Costruisce un'occorrenza immutabile verificando tutti gli invarianti locali,
     * inclusa la coerenza tra idSerie e dataTermineRicorrenza.
     *
     * @param[in] idOccorrenza          UUID univoco dell'occorrenza (non null, non vuoto).
     * @param[in] idSerie               UUID della serie ricorrente (null se singola).
     * @param[in] dataTermineRicorrenza Data di fine ricorrenza (null se singola).
     * @param[in] aula                  Aula associata (non null).
     * @param[in] docente               Docente responsabile (non null).
     * @param[in] tipoAttivita          Tipologia di attivita' (non null).
     * @param[in] denominazione         Denominazione dell'attivita' (non null, non vuota).
     * @param[in] inizio                Data e ora di inizio (non null).
     * @param[in] fine                  Data e ora di fine (strettamente successiva a inizio).
     * @pre Tutti i parametri obbligatori sono non null e rispettano gli invarianti della classe.
     * @post Viene creata un'istanza immutabile e valida di Prenotazione.
     * @throws IllegalArgumentException Se uno qualsiasi degli invarianti locali risulta violato,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @see validaIntervallo(LocalDateTime, LocalDateTime)
     */
    public Prenotazione(String idOccorrenza,
                        String idSerie,
                        LocalDate dataTermineRicorrenza,
                        Aula aula,
                        Docente docente,
                        TipoAttivita tipoAttivita,
                        String denominazione,
                        LocalDateTime inizio,
                        LocalDateTime fine) {
        this.idOccorrenza = null;
        this.idSerie = null;
        this.dataTermineRicorrenza = null;
        this.aula = null;
        this.docente = null;
        this.tipoAttivita = null;
        this.denominazione = null;
        this.inizio = null;
        this.fine = null;
    }

    /**
     * @brief Verifica la sovrapposizione temporale con un intervallo dato (PR-02).
     *
     * Applica la regola di intersezione aperta agli estremi:
     * this.inizio.isBefore(altraFine) && altroInizio.isBefore(this.fine).
     *
     * @param[in] altroInizio Inizio dell'intervallo da verificare.
     * @param[in] altraFine   Fine dell'intervallo da verificare.
     * @return true se gli intervalli si sovrappongono, false altrimenti (inclusi intervalli adiacenti).
     * @pre altroInizio != null && altraFine != null && altraFine.isAfter(altroInizio)
     * @post Restituisce l'esito booleano della sovrapposizione senza alterare lo stato.
     * @throws IllegalArgumentException Se l'intervallo passato non e' valido,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @see validaIntervallo(LocalDateTime, LocalDateTime)
     */
    public boolean siSovrapponeA(LocalDateTime altroInizio, LocalDateTime altraFine) {
        return false;
    }

    /**
     * @brief Verifica la sovrapposizione temporale con un'altra prenotazione (PR-02).
     *
     * Delega il controllo a siSovrapponeA(LocalDateTime, LocalDateTime).
     *
     * @param[in] altra Prenotazione da confrontare.
     * @return true se le due prenotazioni si sovrappongono temporalmente, false altrimenti.
     * @pre altra != null
     * @post Restituisce l'esito della verifica di sovrapposizione temporale.
     * @throws IllegalArgumentException Se altra e' null,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @see siSovrapponeA(LocalDateTime, LocalDateTime)
     */
    public boolean siSovrapponeA(Prenotazione altra) {
        return false;
    }

    /**
     * @brief Indica se l'occorrenza appartiene a una serie ricorrente.
     * @return true se idSerie != null, false se prenotazione singola.
     */
    public boolean appartieneASerie() {
        return false;
    }

    /**
     * @brief Restituisce l'identificativo univoco dell'occorrenza.
     * @return ID dell'occorrenza.
     */
    public String getIdOccorrenza() {
        return null;
    }

    /**
     * @brief Restituisce l'identificativo della serie ricorrente.
     * @return UUID della serie, oppure null se prenotazione singola.
     */
    public String getIdSerie() {
        return null;
    }

    /**
     * @brief Restituisce la data di termine della ricorrenza settimanale.
     * @return Data di termine, oppure null se prenotazione singola.
     */
    public LocalDate getDataTermineRicorrenza() {
        return null;
    }

    /**
     * @brief Restituisce l'aula prenotata.
     * @return Istanza di Aula associata.
     */
    public Aula getAula() {
        return null;
    }

    /**
     * @brief Restituisce il docente responsabile.
     * @return Istanza di Docente associato.
     */
    public Docente getDocente() {
        return null;
    }

    /**
     * @brief Restituisce la tipologia di attivita'.
     * @return Costante di TipoAttivita.
     */
    public TipoAttivita getTipoAttivita() {
        return null;
    }

    /**
     * @brief Restituisce la denominazione dell'attivita'.
     * @return Denominazione dell'attivita'.
     */
    public String getDenominazione() {
        return null;
    }

    /**
     * @brief Restituisce data e ora di inizio della prenotazione.
     * @return Timestamp di inizio.
     */
    public LocalDateTime getInizio() {
        return null;
    }

    /**
     * @brief Restituisce data e ora di fine della prenotazione.
     * @return Timestamp di fine.
     */
    public LocalDateTime getFine() {
        return null;
    }

    /**
     * @brief Confronta due prenotazioni esclusivamente tramite idOccorrenza.
     * @param[in] o Oggetto da confrontare con l'istanza corrente.
     * @return true se o e' una Prenotazione con lo stesso idOccorrenza, false altrimenti.
     * @see hashCode()
     */
    @Override
    public boolean equals(Object o) {
        return false;
    }

    /**
     * @brief Calcola l'hashCode esclusivamente su idOccorrenza.
     * @return Valore hash calcolato sull'attributo idOccorrenza.
     * @see equals(Object)
     */
    @Override
    public int hashCode() {
        return 0;
    }
}
