/**
 * @file StreamArchivioRepository.java
 * @brief Implementazione di ArchivioRepository basata esclusivamente su stream di java.io.
 *
 * Gestisce lettura, validazione, escape/unescape carattere per carattere,
 * recupero da file di backup (.bak) e salvataggio sicuro tramite file
 * temporaneo (.tmp) verificato prima della pubblicazione (FI21–FI21.4).
 * Utilizza esclusivamente classi, stream e decorator del package java.io
 * all'interno di costrutti try-with-resources.
 *
 * @author Christian Raimo
 * @date 07/12/2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gestionale.persistence;

import it.unisa.diem.softeng.gestionale.model.*;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.time.format.*;

/**
 * @brief Repository su file testuale UTF-8 basato esclusivamente su java.io.
 *
 * Serializza e deserializza l'archivio nel formato versionato ARCHIVIO|1,
 * un record per riga con separatore | e sequenze di escape
 * ( \\, \|, \n, \r):
 * -  AULA|codice|nome|edificio|piano|capienza
 * - DOCENTE|email|nome|cognome
 * - PRENOTAZIONE|idOccorrenza|idSerie|dataTermineRicorrenza|codiceAula|emailDocente|tipo|denominazione|inizio|fine
 *
 * Delega la verifica degli invarianti di singola entità (ED1.1–ED1.3, PR-01, FI19,
 * PR-02, PR-03) ai costruttori del package model e applica in proprio i
 * controlli trasversali (unicità chiavi, integrità referenziale, sovrapposizioni
 * tramite Prenotazione.siSovrapponeA(...) e coerenza di dataTermineRicorrenza
 * per ciascun idSerie).
 *
 * @invariant percorsoFile != null
 * @invariant Tutte le operazioni di I/O utilizzano esclusivamente classi di java.io
 *            in blocchi try-with-resources con codifica UTF-8.
 * @invariant Se solaLettura == true, ogni chiamata a salva(ArchivioDipartimento)
 *            viene rifiutata con ArchivioException.
 *
 * @see ArchivioRepository
 * @see ArchivioException
 * @see model.ArchivioDipartimento
 * @see model.Aula
 */
public class StreamArchivioRepository implements ArchivioRepository {

    /** Intestazione obbligatoria della prima riga del file archivio. */
    private static final String INTESTAZIONE = "ARCHIVIO|1";

    /** Codifica caratteri obbligatoria per lettura e scrittura su stream. */
    private static final String CODIFICA_UTF8 = "UTF-8";

    /** Suffisso utilizzato per il file di backup di recupero. */
    private static final String SUFFISSO_BACKUP = ".bak";

    /** Suffisso utilizzato per il file temporaneo di scrittura verificata. */
    private static final String SUFFISSO_TMP = ".tmp";

    /** Nome file predefinito nella directory di lavoro user.dir. */
    private static final String NOME_FILE_DEFAULT = "archivio_dipartimento.txt";
    
    /** Formattatore data per dataTermineRicorrenza (yyyy-MM-dd). */
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ISO_LOCAL_DATE;

    /** Formattatore data-ora per inizio e fine (yyyy-MM-dd'T'HH:mm). */
    private static final DateTimeFormatter FORMATO_DATA_ORA = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    /** Percorso del file principale dell'archivio fornito da MainApp. */
    private final File percorsoFile;

    /** Flag che indica se il repository è avviato in modalità sola lettura. */
    private boolean solaLettura;

    /**
     * @brief Costruisce il repository puntando al file predefinito in user.dir.
     *
     * Imposta percorsoFile a archivio_dipartimento.txt nella directory
     * di lavoro corrente e inizializza il repository in modalità lettura/scrittura.
     *
     * @pre La proprietà di sistema user.dir è valorizzata.
     * @post getPercorsoFile().getName().equals("archivio_dipartimento.txt")
     * @post !isSolaLettura()
     *
     * @see StreamArchivioRepository(File)
     */
    public StreamArchivioRepository() {
        this(new File(System.getProperty("user.dir"), NOME_FILE_DEFAULT));
    }

    /**
     * @brief Costruisce il repository associato a un percorso file specifico.
     *
     * @param[in] percorsoFile File principale dell'archivio fornito da MainApp.
     *
     * @throws IllegalArgumentException Se percorsoFile è nullo.
     *
     * @pre percorsoFile != null
     * @post getPercorsoFile().equals(percorsoFile)
     * @post !isSolaLettura()
     *
     * @see StreamArchivioRepository()
     */
    public StreamArchivioRepository(File percorsoFile) {
        if (percorsoFile == null) {
            throw new IllegalArgumentException("Il percorso del file di archivio non può essere nullo.");
        }
        this.percorsoFile = percorsoFile;
        this.solaLettura = false;
    }

    /**
     * @brief Carica l'archivio dal file principale o, se assente, dal backup .bak.
     *
     * Esegue in ordine i seguenti passi:
     * 1. Se percorsoFile è una directory, solleva ArchivioException.
     * 2. Se percorsoFile esiste, invoca leggiEValida(File); qualsiasi anomalia
     *    solleva ArchivioException senza modificare alcun file (FI21.3).
     * 3. Se manca il file principale ma esiste .bak, legge e valida il backup con
     *    leggiEValida(File): se valido restituisce lo stato recuperato mantenendo intatto
     *    .bak fino alla pubblicazione del salvataggio successivo; se non valido imposta
     *    solaLettura = true e solleva ArchivioException.
     * 4. Se non esistono né il file principale né .bak, restituisce un nuovo
     *    ArchivioDipartimento vuoto e operativo (FI21.1).
     *
     * @return L'istanza di ArchivioDipartimento caricata o appena inizializzata.
     *
     * @throws ArchivioException In caso di percorso directory, errore di I/O, formato corrotto,
     *                           violazione di integrità o backup di recupero non valido (FI21.3).
     *
     * @pre percorsoFile != null
     * @post \result != null
     * @post Nessun file su disco viene modificato o eliminato durante il caricamento.
     * @post Se il backup di recupero è corrotto/illeggibile, isSolaLettura() == true.
     *
     * @see leggiEValida(File)
     * @see salva(ArchivioDipartimento)
     */
    @Override
    public ArchivioDipartimento carica() throws ArchivioException {
        // TODO: implementare i 4 casi della logica di caricamento (FI21.1, FI21.3)
        if (percorsoFile.isDirectory()) {
            this.solaLettura = true;
            throw new ArchivioException("Il percorso dell'archivio punta a una directory: " + percorsoFile.getPath());
        }

        if (percorsoFile.exists()) {
            try {
                ArchivioDipartimento caricato = leggiEValida(percorsoFile);
                this.solaLettura = false;
                return caricato;
            } catch (ArchivioException e) {
                this.solaLettura = true;
                throw e;
            }
        }

        File fileBackup = getFileBackup();
        if (fileBackup.exists()) {
            if (fileBackup.isDirectory()) {
                this.solaLettura = true;
                throw new ArchivioException("Il file di backup punta a una directory: " + fileBackup.getPath());
            }
            try {
                ArchivioDipartimento recuperato = leggiEValida(fileBackup);
                this.solaLettura = false;
                return recuperato;
            } catch (ArchivioException e) {
                this.solaLettura = true;
                throw new ArchivioException("Backup di recupero non valido o corrotto: " + e.getMessage(), e);
            }
        }

        this.solaLettura = false;
        return new ArchivioDipartimento();
    }

    /**
     * @brief Salva in modo atomico e verificato l'intero stato dell'archivio su disco.
     *
     * Protocollo di salvataggio sicuro (FI21.4):
     * - Rifiuta l'operazione se solaLettura == true.
     * - Crea la directory padre se necessaria e scrive lo stato completo sul file .tmp.
     * - Chiude lo stream di scrittura e rilegge/valida il file .tmp tramite
     *   leggiEValida(File) su un archivio temporaneo separato, senza alterare
     *   archivio in memoria. Se la verifica fallisce, elimina .tmp e solleva
     *   ArchivioException lasciando intatto il file persistito.
     * - Se esiste il file principale, elimina prima un eventuale .bak obsoleto residuo
     *   (compatibilità Windows per File.renameTo) e sposta il principale in .bak,
     *   interrompendo l'operazione se lo spostamento fallisce. Se il principale manca e si opera
     *   da backup, conserva tale .bak.
     * - Pubblica il .tmp verificato rinominandolo in percorsoFile.
     * - Solo dopo la pubblicazione riuscita tenta la pulizia di .bak (un fallimento nella
     *   rimozione del backup non annulla il salvataggio).
     * - In caso di fallimento della pubblicazione, ripristina il principale da .bak quando
     *   possibile (altrimenti preserva .bak), scarta .tmp e solleva ArchivioException.
     *
     * @param[in] archivio Stato completo dell'archivio da persistere.
     *
     * @throws ArchivioException Se il repository è in sola lettura, se archivio è nullo,
     *                           se la rilettura di verifica fallisce o in caso di errori di I/O/rinomina (FI21.4).
     *
     * @pre archivio != null
     * @pre !isSolaLettura()
     * @post In caso di successo, percorsoFile contiene uno stato verificato equivalente ad archivio.
     * @post In caso di fallimento, lo stato in memoria di archivio non è alterato e
     *       il precedente file principale (o un .bak valido) rimane integro; il file .tmp è scartato.
     *
     * @see scriviSuFile(File, ArchivioDipartimento)
     * @see leggiEValida(File)
     */
    @Override
    public void salva(ArchivioDipartimento archivio) throws ArchivioException {
        // TODO: implementare salvataggio su .tmp, rilettura di verifica, rotazione .bak e pubblicazione (FI21.4)
        if (this.solaLettura) {
            throw new ArchivioException("Impossibile salvare: repository in modalità sola lettura.");
        }
        if (archivio == null) {
            throw new ArchivioException("Impossibile salvare: l'archivio non può essere nullo.");
        }
        if (percorsoFile.isDirectory()) {
            throw new ArchivioException("Impossibile salvare: percorsoFile è una directory (" + percorsoFile.getPath() + ").");
        }

        File directoryPadre = percorsoFile.getParentFile();
        if (directoryPadre != null && !directoryPadre.exists()) {
            if (!directoryPadre.mkdirs()) {
                throw new ArchivioException("Impossibile creare la directory di destinazione: " + directoryPadre.getPath());
            }
        }

        File fileTmp = getFileTemporaneo();
        File fileBak = getFileBackup();

        if (fileTmp.exists() && !fileTmp.delete()) {
            throw new ArchivioException("Impossibile eliminare il file temporaneo residuo: " + fileTmp.getPath());
        }

        scriviSuFile(fileTmp, archivio);

        try {
            leggiEValida(fileTmp);
        } catch (ArchivioException e) {
            eliminaSilenziosamente(fileTmp);
            throw new ArchivioException("Verifica di integrità del file temporaneo fallita: " + e.getMessage(), e);
        }

        boolean principaleEsisteva = percorsoFile.exists();
        boolean spostatoInBak = false;

        if (principaleEsisteva) {
            if (fileBak.exists() && !fileBak.delete()) {
                eliminaSilenziosamente(fileTmp);
                throw new ArchivioException("Impossibile rimuovere il file di backup obsoleto: " + fileBak.getPath());
            }
            if (!percorsoFile.renameTo(fileBak)) {
                eliminaSilenziosamente(fileTmp);
                throw new ArchivioException("Impossibile spostare il file principale in backup (.bak).");
            }
            spostatoInBak = true;
        }

        if (!fileTmp.renameTo(percorsoFile)) {
            eliminaSilenziosamente(fileTmp);
            if (spostatoInBak && fileBak.exists() && !percorsoFile.exists()) {
                if (!fileBak.renameTo(percorsoFile)) {
                    throw new ArchivioException(
                            "Pubblicazione fallita e ripristino da .bak non riuscito; backup preservato in: " + fileBak.getPath());
                }
            }
            throw new ArchivioException("Impossibile pubblicare il file temporaneo nel percorso principale.");
        }

        if (spostatoInBak && fileBak.exists()) {
            eliminaSilenziosamente(fileBak);
        }
    }

    /**
     * @brief Restituisce il percorso del file principale gestito dal repository.
     *
     * @return Istanza File corrispondente al percorso dell'archivio principale.
     *
     * @pre Nessuna precondizione specifica oltre all'invariante di classe.
     * @post \result != null
     */
    public File getPercorsoFile() {
        return percorsoFile;
    }

    /**
     * @brief Indica se il repository opera in modalità sola lettura.
     *
     * @return true se i salvataggi sono disabilitati, false altrimenti.
     *
     * @pre Nessuna precondizione specifica oltre all'invariante di classe.
     * @post Restituisce lo stato corrente del flag solaLettura.
     */
    public boolean isSolaLettura() {
        return solaLettura;
    }

    /**
     * @brief Legge un file archivio UTF-8 e ne verifica integralmente sintassi, dominio e vincoli trasversali.
     *
     * Apre il file tramite BufferedReader(new InputStreamReader(new FileInputStream(sorgente), "UTF-8"))
     * in try-with-resources. Controlla l'intestazione ARCHIVIO|1, decodifica le sequenze
     * di escape, verifica il numero di colonne per ogni tipo di record (AULA, DOCENTE,
     * PRENOTAZIONE), effettua il parsing di tipi primitivi e temporali
     * (yyyy-MM-dd e yyyy-MM-dd'T'HH:mm) e istanzia le entità tramite i costruttori del
     * package model, traducendo eventuali IllegalArgumentException in ArchivioException
     * con indicazione del record non valido.
     * Applica infine i controlli trasversali: unicità delle chiavi, integrità referenziale,
     * assenza di sovrapposizioni tramite Prenotazione.siSovrapponeA(...) (PR-02) e identità di
     * dataTermineRicorrenza tra tutte le occorrenze aventi lo stesso idSerie.
     *
     * @param[in] sorgente File sorgente da leggere e validare (principale, .bak o .tmp).
     * @return Nuovo ArchivioDipartimento popolato e completamente validato.
     *
     * @throws ArchivioException Se il file non è leggibile, viola la sintassi, contiene entità
     *                           invalide o viola vincoli trasversali di integrità.
     *
     * @pre sorgente != null && sorgente.isFile()
     * @post \result != null
     * @post Il file sorgente non viene modificato in alcun modo.
     *
     * @see validaEInserisciRecord(String, int, ArchivioDipartimento)
     * @see decodificaRiga(String, int)
     */
    private ArchivioDipartimento leggiEValida(File sorgente) throws ArchivioException {
        // TODO: leggere con BufferedReader(InputStreamReader(FileInputStream, "UTF-8")) e validare
        if (sorgente == null || !sorgente.isFile() || !sorgente.canRead()) {
            throw new ArchivioException("File sorgente non leggibile o inesistente: "
                    + (sorgente == null ? "null" : sorgente.getPath()));
        }

        ArchivioDipartimento archivioLetto = new ArchivioDipartimento();
        Map<String, LocalDate> terminiSerie = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(sorgente), CODIFICA_UTF8))) {

            String primaRiga = reader.readLine();
            if (primaRiga == null) {
                throw new ArchivioException("File archivio vuoto: manca l'intestazione " + INTESTAZIONE + ".");
            }
            if (!INTESTAZIONE.equals(primaRiga)) {
                throw new ArchivioException("Intestazione non valida alla riga 1: atteso '"
                        + INTESTAZIONE + "', trovato '" + primaRiga + "'.");
            }

            String riga;
            int numeroRiga = 1;
            while ((riga = reader.readLine()) != null) {
                numeroRiga++;
                if (riga.trim().isEmpty()) {
                    throw new ArchivioException("Riga vuota non consentita alla riga " + numeroRiga + ".");
                }
                validaEInserisciRecord(riga, numeroRiga, archivioLetto, terminiSerie);
            }
            return archivioLetto;
        } catch (IOException e) {
            throw new ArchivioException("Errore di I/O durante la lettura del file '" + sorgente.getPath() + "'.", e);
        }
    }

    /**
     * @brief Effettua il parsing di una singola riga di record e aggiorna l'archivio in costruzione.
     *
     * Decodifica i campi del record, costruisce l'entità del package model, verifica
     * i vincoli trasversali rispetto ai dati già caricati e inserisce l'entità nell'archivio
     * passato come parametro.
     *
     * @param[in]    riga                 Riga testuale letta dal file (esclusa l'intestazione).
     * @param[in]    numeroRiga           Numero progressivo della riga nel file (1-based) per la diagnostica.
     * @param[inout] archivioDestinazione Archivio temporaneo interrogato per i controlli trasversali
     *                                    e aggiornato con l'inserimento della nuova entità valida.
     *
     * @throws ArchivioException Se il record presenta formato errato, errori di parsing,
     *                           violazioni degli invarianti del model o conflitti trasversali.
     *
     * @pre riga != null
     * @pre numeroRiga >= 2
     * @pre archivioDestinazione != null
     * @post In caso di successo, archivioDestinazione contiene il nuovo record in stato consistente.
     *
     * @see leggiEValida(File)
     * @see decodificaRiga(String, int)
     */
    private void validaEInserisciRecord(String riga, int numeroRiga, ArchivioDipartimento archivioDestinazione)
            throws ArchivioException {
        // TODO: gestire record AULA, DOCENTE, PRENOTAZIONE e controlli trasversali
        validaEInserisciRecord(riga, numeroRiga, archivioDestinazione, new HashMap<>());
    }

    private void validaEInserisciRecord(String riga,
                                         int numeroRiga,
                                         ArchivioDipartimento archivioDestinazione,
                                         Map<String, LocalDate> terminiSerie) throws ArchivioException {
        List<String> campi = decodificaRiga(riga, numeroRiga);
        String tipoRecord = campi.get(0);

        if ("AULA".equals(tipoRecord)) {
            if (campi.size() != 6) {
                throw new ArchivioException("Record AULA malformato alla riga " + numeroRiga
                        + ": attesi 6 campi, trovati " + campi.size() + ".");
            }
            final int piano;
            final int capienza;
            try {
                piano = Integer.parseInt(campi.get(4));
                capienza = Integer.parseInt(campi.get(5));
            } catch (NumberFormatException e) {
                throw new ArchivioException("Valori numerici non validi per AULA alla riga " + numeroRiga + ".", e);
            }
            try {
                Aula aula = new Aula(campi.get(1), campi.get(2), campi.get(3), piano, capienza);
                if (archivioDestinazione.esisteAula(aula.getCodice())) {
                    throw new ArchivioException("Codice aula duplicato '" + aula.getCodice()
                            + "' alla riga " + numeroRiga + ".");
                }
                archivioDestinazione.aggiungiAula(aula);
            } catch (IllegalArgumentException e) {
                throw new ArchivioException("Record AULA non valido alla riga " + numeroRiga + ": " + e.getMessage(), e);
            }
        } else if ("DOCENTE".equals(tipoRecord)) {
            if (campi.size() != 4) {
                throw new ArchivioException("Record DOCENTE malformato alla riga " + numeroRiga
                        + ": attesi 4 campi, trovati " + campi.size() + ".");
            }
            try {
                Docente docente = new Docente(campi.get(1), campi.get(2), campi.get(3));
                if (archivioDestinazione.esisteDocente(docente.getEmail())) {
                    throw new ArchivioException("Email docente duplicata '" + docente.getEmail()
                            + "' alla riga " + numeroRiga + ".");
                }
                archivioDestinazione.aggiungiDocente(docente);
            } catch (IllegalArgumentException e) {
                throw new ArchivioException("Record DOCENTE non valido alla riga " + numeroRiga + ": " + e.getMessage(), e);
            }
        } else if ("PRENOTAZIONE".equals(tipoRecord)) {
            if (campi.size() != 10) {
                throw new ArchivioException("Record PRENOTAZIONE malformato alla riga " + numeroRiga
                        + ": attesi 10 campi, trovati " + campi.size() + ".");
            }
            String idOccorrenza = campi.get(1);
            String idSerieRaw = campi.get(2);
            String dataTermineRaw = campi.get(3);
            String codiceAulaRaw = campi.get(4);
            String emailDocenteRaw = campi.get(5);
            String tipoRaw = campi.get(6);
            String denominazione = campi.get(7);
            String inizioRaw = campi.get(8);
            String fineRaw = campi.get(9);

            String idSerie = idSerieRaw.isEmpty() ? null : idSerieRaw;
            final LocalDate dataTermine;
            if (dataTermineRaw.isEmpty()) {
                dataTermine = null;
            } else {
                try {
                    dataTermine = LocalDate.parse(dataTermineRaw, FORMATO_DATA);
                } catch (DateTimeParseException e) {
                    throw new ArchivioException("Data termine non valida alla riga " + numeroRiga + ".", e);
                }
            }

            final TipoAttivita tipoAttivita;
            try {
                tipoAttivita = TipoAttivita.valueOf(tipoRaw);
            } catch (IllegalArgumentException e) {
                throw new ArchivioException("Tipo attività non valido '" + tipoRaw
                        + "' alla riga " + numeroRiga + ".", e);
            }

            final LocalDateTime inizio;
            final LocalDateTime fine;
            try {
                inizio = LocalDateTime.parse(inizioRaw, FORMATO_DATA_ORA);
                fine = LocalDateTime.parse(fineRaw, FORMATO_DATA_ORA);
            } catch (DateTimeParseException e) {
                throw new ArchivioException("Intervallo temporale non valido alla riga " + numeroRiga + ".", e);
            }

            Aula aulaRef;
            try {
                String codiceNorm = Aula.normalizzaCodice(codiceAulaRaw);
                aulaRef = archivioDestinazione.trovaAula(codiceNorm)
                        .orElseThrow(() -> new ArchivioException(
                                "Riferimento ad aula inesistente '" + codiceNorm + "' alla riga " + numeroRiga + "."));
            } catch (IllegalArgumentException e) {
                throw new ArchivioException("Codice aula non valido alla riga " + numeroRiga + ": " + e.getMessage(), e);
            }

            Docente docenteRef;
            try {
                String emailNorm = Docente.normalizzaEmail(emailDocenteRaw);
                docenteRef = archivioDestinazione.trovaDocente(emailNorm)
                        .orElseThrow(() -> new ArchivioException(
                                "Riferimento a docente inesistente '" + emailNorm + "' alla riga " + numeroRiga + "."));
            } catch (IllegalArgumentException e) {
                throw new ArchivioException("Email docente non valida alla riga " + numeroRiga + ": " + e.getMessage(), e);
            }

            final Prenotazione prenotazione;
            try {
                prenotazione = new Prenotazione(
                        idOccorrenza,
                        idSerie,
                        dataTermine,
                        aulaRef,
                        docenteRef,
                        tipoAttivita,
                        denominazione,
                        inizio,
                        fine
                );
            } catch (IllegalArgumentException e) {
                throw new ArchivioException("Record PRENOTAZIONE non valido alla riga " + numeroRiga
                        + ": " + e.getMessage(), e);
            }

            for (Prenotazione esistente : archivioDestinazione.getTutteLePrenotazioni()) {
                if (esistente.equals(prenotazione)) {
                    throw new ArchivioException("ID occorrenza duplicato '" + prenotazione.getIdOccorrenza()
                            + "' alla riga " + numeroRiga + ".");
                }
                boolean stessaAula = esistente.getAula().getCodice().equals(prenotazione.getAula().getCodice());
                boolean stessoDocente = esistente.getDocente().getEmail().equals(prenotazione.getDocente().getEmail());
                if ((stessaAula || stessoDocente) && esistente.siSovrapponeA(prenotazione)) {
                    throw new ArchivioException("Conflitto di prenotazione rilevato alla riga " + numeroRiga
                            + " per occorrenza '" + prenotazione.getIdOccorrenza() + "'.");
                }
            }

            if (prenotazione.appartieneASerie()) {
                String serieKey = prenotazione.getIdSerie();
                LocalDate termineAtteso = terminiSerie.get(serieKey);
                if (termineAtteso == null) {
                    terminiSerie.put(serieKey, prenotazione.getDataTermineRicorrenza());
                } else if (!termineAtteso.equals(prenotazione.getDataTermineRicorrenza())) {
                    throw new ArchivioException("Data termine incoerente per la serie '" + serieKey
                            + "' alla riga " + numeroRiga + ".");
                }
            }

            try {
                List<Prenotazione> singola = new ArrayList<>();
                singola.add(prenotazione);
                archivioDestinazione.aggiungiPrenotazioni(singola);
            } catch (IllegalArgumentException e) {
                throw new ArchivioException("Errore inserimento prenotazione alla riga " + numeroRiga
                        + ": " + e.getMessage(), e);
            }
        } else {
            throw new ArchivioException("Tipo di record sconosciuto '" + tipoRecord
                    + "' alla riga " + numeroRiga + ".");
        }
    }

    /**
     * @brief Scrive l'intero contenuto dell'archivio su un file di destinazione in codifica UTF-8.
     *
     * Utilizza esclusivamente stream e decorator di java.io
     * (BufferedWriter(new OutputStreamWriter(new FileOutputStream(destinazione), "UTF-8")))
     * in try-with-resources, emettendo l'intestazione ARCHIVIO|1 seguita da tutti i record
     * opportunamente codificati con escapeCampo(String).
     *
     * @param[in] destinazione File di destinazione (tipicamente il file .tmp).
     * @param[in] archivio     Archivio sorgente da serializzare.
     *
     * @throws ArchivioException Se si verifica un errore di I/O durante la scrittura o la chiusura dello stream.
     *
     * @pre destinazione != null
     * @pre archivio != null
     * @post Il file destinazione esiste, è chiuso e contiene tutti i record di archivio.
     *
     * @see escapeCampo(String)
     * @see salva(ArchivioDipartimento)
     */
    private void scriviSuFile(File destinazione, ArchivioDipartimento archivio) throws ArchivioException {
        // TODO: scrivere intestazione e record AULA, DOCENTE, PRENOTAZIONE su stream UTF-8
        if (destinazione == null || archivio == null) {
            throw new ArchivioException("Destinazione o archivio non validi per la scrittura.");
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(destinazione), CODIFICA_UTF8))) {

            writer.write(INTESTAZIONE);
            writer.newLine();

            for (Aula aula : archivio.getTutteLeAule()) {
                writer.write("AULA|"
                        + escapeCampo(aula.getCodice()) + "|"
                        + escapeCampo(aula.getNome()) + "|"
                        + escapeCampo(aula.getEdificio()) + "|"
                        + aula.getPiano() + "|"
                        + aula.getCapienza());
                writer.newLine();
            }

            for (Docente docente : archivio.getTuttiIDocenti()) {
                writer.write("DOCENTE|"
                        + escapeCampo(docente.getEmail()) + "|"
                        + escapeCampo(docente.getNome()) + "|"
                        + escapeCampo(docente.getCognome()));
                writer.newLine();
            }

            for (Prenotazione p : archivio.getTutteLePrenotazioni()) {
                String idSerieEsc = p.getIdSerie() == null ? "" : escapeCampo(p.getIdSerie());
                String dataTermineEsc = p.getDataTermineRicorrenza() == null
                        ? ""
                        : escapeCampo(p.getDataTermineRicorrenza().format(FORMATO_DATA));
                writer.write("PRENOTAZIONE|"
                        + escapeCampo(p.getIdOccorrenza()) + "|"
                        + idSerieEsc + "|"
                        + dataTermineEsc + "|"
                        + escapeCampo(p.getAula().getCodice()) + "|"
                        + escapeCampo(p.getDocente().getEmail()) + "|"
                        + escapeCampo(p.getTipoAttivita().name()) + "|"
                        + escapeCampo(p.getDenominazione()) + "|"
                        + escapeCampo(p.getInizio().format(FORMATO_DATA_ORA)) + "|"
                        + escapeCampo(p.getFine().format(FORMATO_DATA_ORA)));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new ArchivioException("Errore di I/O durante la scrittura del file '"
                    + destinazione.getPath() + "'.", e);
        }
    }

    /**
     * @brief Applica le sequenze di escape a un singolo campo testuale prima della scrittura.
     *
     * Trasforma \ in \\, | in \|, fine riga (\n)
     * in \n letterale e ritorno a capo (\r) in \r letterale,
     * evitando di limitare i caratteri utilizzabili dall'utente.
     *
     * @param[in] valore Testo grezzo del campo (eventualmente vuoto).
     * @return Stringa con caratteri speciali opportunamente escapati.
     *
     * @pre valore != null
     * @post \result != null
     * @post La stringa restituita non contiene separatori | non escapati né ritorni a capo grezzi.
     *
     * @see decodificaRiga(String, int)
     */
    private String escapeCampo(String valore) {
        // TODO: eseguire escape di \, |, \n e \r
        if (valore == null) {
            throw new IllegalArgumentException("Il campo da codificare non può essere nullo.");
        }
        StringBuilder sb = new StringBuilder(valore.length());
        for (int i = 0; i < valore.length(); i++) {
            char c = valore.charAt(i);
            switch (c) {
                case '\\':
                    sb.append("\\\\");
                    break;
                case '|':
                    sb.append("\\|");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                default:
                    sb.append(c);
                    break;
            }
        }
        return sb.toString();
    }

    /**
     * @brief Suddivide una riga del file nei suoi campi eseguendo la scansione carattere per carattere.
     *
     * Riconosce il separatore | non escapato e decodifica le sequenze di escape
     * \\, \|, \n e \r, segnalando eventuali sequenze
     * di escape malformate o troncate a fine riga.
     *
     * @param[in] riga       Riga grezza letta dallo stream.
     * @param[in] numeroRiga Numero di riga nel file (1-based) per i messaggi di errore.
     * @return Lista ordinata dei campi decodificati presenti nella riga.
     *
     * @throws ArchivioException Se la riga contiene una sequenza di escape non riconosciuta o incompleta.
     *
     * @pre riga != null
     * @pre numeroRiga >= 1
     * @post \result != null && !\result.isEmpty()
     *
     * @see escapeCampo(String)
     */
    private List<String> decodificaRiga(String riga, int numeroRiga) throws ArchivioException {
        // TODO: implementare scansione carattere per carattere con gestione escape
        if (riga == null) {
            throw new ArchivioException("Riga nulla alla riga " + numeroRiga + ".");
        }

        List<String> campi = new ArrayList<>();
        StringBuilder campoCorrente = new StringBuilder();
        boolean inEscape = false;

        for (int i = 0; i < riga.length(); i++) {
            char c = riga.charAt(i);
            if (inEscape) {
                switch (c) {
                    case '\\':
                        campoCorrente.append('\\');
                        break;
                    case '|':
                        campoCorrente.append('|');
                        break;
                    case 'n':
                        campoCorrente.append('\n');
                        break;
                    case 'r':
                        campoCorrente.append('\r');
                        break;
                    default:
                        throw new ArchivioException("Sequenza di escape non valida '\\" + c
                                + "' alla riga " + numeroRiga + ".");
                }
                inEscape = false;
            } else {
                if (c == '\\') {
                    inEscape = true;
                } else if (c == '|') {
                    campi.add(campoCorrente.toString());
                    campoCorrente.setLength(0);
                } else {
                    campoCorrente.append(c);
                }
            }
        }

        if (inEscape) {
            throw new ArchivioException("Sequenza di escape incompleta a fine riga " + numeroRiga + ".");
        }

        campi.add(campoCorrente.toString());
        return campi;
    }

    /**
     * @brief Restituisce il riferimento al file di backup (.bak) associato al file principale.
     *
     * @return Oggetto File con percorso percorsoFile + ".bak".
     *
     * @pre percorsoFile != null
     * @post \result != null && \result.getPath().endsWith(".bak")
     *
     * @see getFileTemporaneo()
     */
    private File getFileBackup() {
        return new File(percorsoFile.getPath() + SUFFISSO_BACKUP);
    }

    /**
     * @brief Restituisce il riferimento al file temporaneo (.tmp) usato in fase di salvataggio.
     *
     * @return Oggetto File con percorso percorsoFile + ".tmp".
     *
     * @pre percorsoFile != null
     * @post \result != null && \result.getPath().endsWith(".tmp")
     *
     * @see getFileBackup()
     */
    private File getFileTemporaneo() {
        return new File(percorsoFile.getPath() + SUFFISSO_TMP);
    }
    
    private void eliminaSilenziosamente(File file) {
        if (file != null && file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }
}