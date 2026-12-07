/**
 * @file ArchivioRepository.java
 * @brief Definisce l'interfaccia del repository per la persistenza dell'archivio.
 *
 * Astrae le operazioni di caricamento e salvataggio dello stato dell'intero
 * {@link model.ArchivioDipartimento}, disaccoppiando la logica applicativa
 * dai dettagli fisici di serializzazione su stream (FI21–FI21.4).
 *
 * @author Christian Raimo
 * @date 07/12/2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gestionale.persistence;

 import it.unisa.diem.softeng.gestionale.model.ArchivioDipartimento;

/**
 * @brief Contratto per la persistenza dell'archivio del dipartimento.
 *
 * Espone le sole operazioni di caricamento e salvataggio atomico dello stato
 * dell'archivio, preservando l'aciclicità del grafo delle dipendenze
 * ({@code persistence -> model}).
 *
 * @invariant Nessun invariante di stato a livello di interfaccia; le implementazioni
 *            devono garantire integrità dei dati e assenza di corruzioni parziali.
 *
 * @see StreamArchivioRepository
 * @see ArchivioException
 * @see model.ArchivioDipartimento
 */
public interface ArchivioRepository {

    /**
     * @brief Carica e valida l'archivio dal supporto persistente.
     *
     * Ricostruisce in memoria lo stato dell'archivio verificando sintassi,
     * invarianti di dominio e vincoli trasversali. Se non esiste ancora alcun
     * archivio persistito (né file principale né backup), restituisce un
     * archivio vuoto e operativo (FI21.1).
     *
     * @return Un'istanza consistente e operativa di {@link ArchivioDipartimento}.
     *
     * @throws ArchivioException Se il supporto non è valido, è corrotto, viola vincoli
     *                           di integrità o il recupero da backup fallisce (FI21.3).
     *
     * @pre Il repository è stato correttamente configurato con un riferimento al supporto.
     * @post \result != null
     * @post Tutti i record caricati rispettano gli invarianti del model e l'integrità referenziale.
     *
     * @see #salva(ArchivioDipartimento)
     * @see ArchivioException
     */
    ArchivioDipartimento carica() throws ArchivioException;

    /**
     * @brief Persiste in modo sicuro e verificato lo stato corrente dell'archivio.
     *
     * Scrive lo stato completo dell'archivio sul supporto persistente garantendo
     * che eventuali errori non corrompano lo stato precedentemente salvato (FI21.4).
     *
     * @param[in] archivio Istanza di {@link ArchivioDipartimento} da salvare.
     *
     * @throws ArchivioException Se il repository è in sola lettura, se {@code archivio}
     *                           non è valido o se scrittura, verifica o pubblicazione falliscono (FI21.4).
     *
     * @pre archivio != null
     * @post In caso di successo, il supporto persistente riflette fedelmente {@code archivio}.
     * @post In caso di fallimento, il file persistito precedente (o il backup valido) resta integro.
     *
     * @see #carica()
     * @see ArchivioException
     */
    void salva(ArchivioDipartimento archivio) throws ArchivioException;
}