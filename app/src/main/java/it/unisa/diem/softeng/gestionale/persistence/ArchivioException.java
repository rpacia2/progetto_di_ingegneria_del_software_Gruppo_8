/**
 * @file ArchivioException.java
 * @brief Definisce l'eccezione controllata per gli errori del layer di persistenza.
 *
 * Incapsula tutte le anomalie riscontrate durante lettura, validazione,
 * recupero da backup o salvataggio su file dell'archivio dipartimentale
 * (requisiti FI21–FI21.4).
 *
 * @author Christian Raimo
 * @date 07/12/2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gestionale.persistence;

/**
 * @brief Eccezione controllata sollevata in caso di errori di persistenza dell'archivio.
 *
 * Segnala errori di I/O, percorsi non validi (ad esempio una directory al posto
 * di un file regolare), formato corrotto, violazioni di integrità o invarianti
 * in caricamento (FI21.3), backup di recupero illeggibile o non valido,
 * tentativi di salvataggio in modalità sola lettura oppure fallimenti nelle
 * operazioni di salvataggio e rotazione dei file (FI21.4).
 *
 * @invariant getMessage() != null && !getMessage().isBlank()
 *
 * @see ArchivioRepository
 * @see StreamArchivioRepository
 */
public class ArchivioException extends Exception {

    /** Identificatore di versione per la serializzazione. */
    private static final long serialVersionUID = 1L;

    /**
     * @brief Costruisce una nuova ArchivioException con un messaggio descrittivo.
     *
     * @param[in] messaggio Descrizione dettagliata dell'errore verificatosi
     *                      (eventualmente comprensiva del numero di riga o del record invalido).
     *
     * @pre messaggio != null && !messaggio.isBlank()
     * @post getMessage().equals(messaggio) && getCause() == null
     *
     * @see #ArchivioException(String, Throwable)
     */
    public ArchivioException(String messaggio) {
        super(messaggio);
    }

    /**
     * @brief Costruisce una nuova ArchivioException con messaggio descrittivo e causa originaria.
     *
     * Utilizzato per incapsulare eccezioni di basso livello come {@link java.io.IOException},
     * errori di parsing o {@link IllegalArgumentException} sollevate dai costruttori del model.
     *
     * @param[in] messaggio Descrizione dettagliata dell'errore verificatosi.
     * @param[in] causa     Eccezione originaria che ha provocato il fallimento.
     *
     * @pre messaggio != null && !messaggio.isBlank()
     * @pre causa != null
     * @post getMessage().equals(messaggio) && getCause() == causa
     *
     * @see #ArchivioException(String)
     */
    public ArchivioException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}