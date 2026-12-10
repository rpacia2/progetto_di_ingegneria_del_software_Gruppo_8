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
        if (inizio == null || fine == null) {
            throw new IllegalArgumentException("Gli istanti di inizio e fine non possono essere nulli.");
        }
        if (!fine.isAfter(inizio)) {
            throw new IllegalArgumentException("L'istante di fine deve essere successivo all'istante di inizio.");
        }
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
       if (idOccorrenza == null || idOccorrenza.trim().isEmpty()) {
            throw new IllegalArgumentException("L'identificativo dell'occorrenza non può essere nullo o vuoto.");
        }
        if (aula == null) {
            throw new IllegalArgumentException("L'aula della prenotazione non può essere nulla.");
        }
        if (docente == null) {
            throw new IllegalArgumentException("Il docente della prenotazione non può essere nullo.");
        }
        if (tipoAttivita == null) {
            throw new IllegalArgumentException("Il tipo di attività non può essere nullo.");
        }
        if (denominazione == null || denominazione.trim().isEmpty()) {
            throw new IllegalArgumentException("La denominazione dell'attività non può essere nulla o vuota.");
        }
        validaIntervallo(inizio, fine);

        String serieNorm = (idSerie == null) ? null : idSerie.trim();
        if (serieNorm != null && serieNorm.isEmpty()) {
            throw new IllegalArgumentException("L'identificativo della serie non può essere una stringa vuota.");
        }

        if ((serieNorm == null && dataTermineRicorrenza != null)
                || (serieNorm != null && dataTermineRicorrenza == null)) {
            throw new IllegalArgumentException(
                    "idSerie e dataTermineRicorrenza devono essere entrambi nulli (singola) o entrambi valorizzati (serie).");
        }

        if (dataTermineRicorrenza != null && inizio.toLocalDate().isAfter(dataTermineRicorrenza)) {
            throw new IllegalArgumentException(
                    "La data di inizio dell'occorrenza non può essere successiva alla data di termine della ricorrenza.");
        }

        this.idOccorrenza = idOccorrenza.trim();
        this.idSerie = serieNorm;
        this.dataTermineRicorrenza = dataTermineRicorrenza;
        this.aula = aula;
        this.docente = docente;
        this.tipoAttivita = tipoAttivita;
        this.denominazione = denominazione.trim();
        this.inizio = inizio;
        this.fine = fine;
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
        validaIntervallo(altroInizio, altraFine);
        return this.inizio.isBefore(altraFine) && altroInizio.isBefore(this.fine);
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
        if (altra == null) {
            throw new IllegalArgumentException("La prenotazione da confrontare non può essere nulla.");
        }
        return siSovrapponeA(altra.inizio, altra.fine);
    }

    /**
     * @brief Indica se l'occorrenza appartiene a una serie ricorrente.
     * @return true se idSerie != null, false se prenotazione singola.
     */
    public boolean appartieneASerie() {
          return idSerie != null;
    }

    /**
     * @brief Restituisce l'identificativo univoco dell'occorrenza.
     * @return ID dell'occorrenza.
     */
    public String getIdOccorrenza() {
     return idOccorrenza;
    }

    /**
     * @brief Restituisce l'identificativo della serie ricorrente.
     * @return UUID della serie, oppure null se prenotazione singola.
     */
    public String getIdSerie() {
        return idSerie;
    }

    /**
     * @brief Restituisce la data di termine della ricorrenza settimanale.
     * @return Data di termine, oppure null se prenotazione singola.
     */
    public LocalDate getDataTermineRicorrenza() {
        return dataTermineRicorrenza;
    }

    /**
     * @brief Restituisce l'aula prenotata.
     * @return Istanza di Aula associata.
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce il docente responsabile.
     * @return Istanza di Docente associato.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce la tipologia di attivita'.
     * @return Costante di TipoAttivita.
     */
    public TipoAttivita getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Restituisce la denominazione dell'attivita'.
     * @return Denominazione dell'attivita'.
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Restituisce data e ora di inizio della prenotazione.
     * @return Timestamp di inizio.
     */
    public LocalDateTime getInizio() {
        return inizio;
    }

    /**
     * @brief Restituisce data e ora di fine della prenotazione.
     * @return Timestamp di fine.
     */
    public LocalDateTime getFine() {
        return fine;
    }

    /**
     * @brief Confronta due prenotazioni esclusivamente tramite idOccorrenza.
     * @param[in] o Oggetto da confrontare con l'istanza corrente.
     * @return true se o e' una Prenotazione con lo stesso idOccorrenza, false altrimenti.
     * @see hashCode()
     */
    @Override
    public boolean equals(Object o) {
           if (this == o) return true;
        if (!(o instanceof Prenotazione)) return false;
        Prenotazione that = (Prenotazione) o;
        return Objects.equals(idOccorrenza, that.idOccorrenza);
    }

    /**
     * @brief Calcola l'hashCode esclusivamente su idOccorrenza.
     * @return Valore hash calcolato sull'attributo idOccorrenza.
     * @see equals(Object)
     */
    @Override
    public int hashCode() {
        return Objects.hash(idOccorrenza);
    }
}
