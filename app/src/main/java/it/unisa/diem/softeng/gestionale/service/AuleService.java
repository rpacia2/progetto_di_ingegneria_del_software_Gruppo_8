/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestionale.service;

import java.util.*;
import it.unisa.diem.softeng.gestionale.model.Aula;
import it.unisa.diem.softeng.gestionale.model.ArchivioDipartimento;
import it.unisa.diem.softeng.gestionale.persistence.ArchivioRepository;
import it.unisa.diem.softeng.gestionale.persistence.ArchivioException;

/**
 * @file AuleService.java
 *
 * @brief Servizio applicativo per la gestione, ricerca e consultazione delle aule.
 *
 * Coordina validazione, regole di dominio, snapshot/rollback in memoria e persistenza
 * atomica per le operazioni sulle aule, restituendo sempre risultati deterministici.
 *
 * @author Raffaele Pacia
 * @date 2026-12-07
 * @version 1.0
 *
 * @invariant archivio, repository e validatore sono non nulli; le operazioni di scrittura
 * rispettano la modalità sola lettura e il rollback su ArchivioException.
 * @see ArchivioDipartimento
 * @see ValidazioneService
 * @see DominioException
 * @see SalvataggioException
 */
public class AuleService {

    private final ArchivioDipartimento archivio;
    private final ArchivioRepository repository;
    private final ValidazioneService validatore;

    /**
     * @brief Costruisce il servizio per la gestione delle aule.
     *
     * @param[in] archivio Stato in memoria dell'archivio dipartimentale.
     * @param[in] repository Componente di persistenza su cui salvare l'archivio.
     * @param[in] validatore Servizio di validazione e normalizzazione dati.
     *
     * @pre archivio, repository e validatore non devono essere null.
     * @post L'istanza di AuleService è inizializzata con le dipendenze fornite.
     */
    public AuleService(
            ArchivioDipartimento archivio,
            ArchivioRepository repository,
            ValidazioneService validatore) {
        this.archivio = archivio;
        this.repository = repository;
        this.validatore = validatore;
    }
    /**
    * Verifica che l'archivio non sia in modalita' sola lettura prima di una scrittura.
    *
    * @throws DominioException Se l'archivio si trova in modalita' sola lettura.
    */
    private void verificaOperativo() throws DominioException {
        if (archivio.isSolaLettura()) {
            throw new DominioException("Operazione non consentita: l'archivio è in modalità sola lettura.");
        }
    }


    /**
     * @brief Inserisce una nuova aula nell'archivio e persiste la modifica.
     *
     * @param[in] codice Codice identificativo dell'aula.
     * @param[in] nome Nome dell'aula.
     * @param[in] edificio Edificio di ubicazione.
     * @param[in] piano Piano dell'edificio.
     * @param[in] capienza Capienza massima dell'aula.
     * @throws ValidazioneException Se i dati dell'aula non sono validi.
     * @throws DominioException Se l'archivio è in sola lettura o il codice aula esiste già.
     * @throws SalvataggioException Se il salvataggio fallisce dopo il rollback in memoria.
     *
     * @pre !archivio.isSolaLettura() e codice non già presente in archivio.
     * @post L'aula è presente in archivio e salvata su repository, oppure ripristinata in caso di errore.
     * @see ValidazioneService::validaDatiAula(String, String, String, int, int)
     * @see SalvataggioException
     */
    public void inserisciAula(String codice, String nome, String edificio, int piano, int capienza)
            throws ValidazioneException, DominioException, SalvataggioException {
        verificaOperativo();
        validatore.validaDatiAula(codice, nome, edificio, piano, capienza);
        Aula nuova = new Aula(codice, nome, edificio, piano, capienza);
        if (archivio.esisteAula(nuova.getCodice())) {
            throw new DominioException("Esiste già un'aula con codice '" + nuova.getCodice() + "'.");
        }

        ArchivioDipartimento backup = archivio.creaCopiaDiSicurezza();
        archivio.aggiungiAula(nuova);
        try {
            repository.salva(archivio);
        } catch (ArchivioException e) {
            archivio.ripristinaDa(backup);
            throw new SalvataggioException("Salvataggio fallito durante l'inserimento dell'aula: " + e.getMessage(), e);
        }

 
    }

    /**
     * @brief Modifica i dati di un'aula esistente e persiste l'aggiornamento.
     *
     * @param[in] codiceEsistente Codice dell'aula da modificare.
     * @param[in] nuovoNome Nuovo nome dell'aula.
     * @param[in] nuovoEdificio Nuovo edificio dell'aula.
     * @param[in] nuovoPiano Nuovo piano dell'aula.
     * @param[in] nuovaCapienza Nuova capienza dell'aula.
     * @throws ValidazioneException Se i parametri non sono validi.
     * @throws DominioException Se l'archivio è in sola lettura o l'aula non esiste.
     * @throws SalvataggioException Se il salvataggio fallisce dopo il rollback in memoria.
     *
     * @pre !archivio.isSolaLettura() e l'aula identificata da codiceEsistente esiste.
     * @post I dati dell'aula sono aggiornati e persistiti, oppure ripristinati tramite snapshot.
     * @see inserisciAula(String, String, String, int, int)
     */
    public void modificaAula(
            String codiceEsistente,
            String nuovoNome,
            String nuovoEdificio,
            int nuovoPiano,
            int nuovaCapienza)
            throws ValidazioneException, DominioException, SalvataggioException {
        verificaOperativo();
        String codiceNorm = validatore.validaENormalizzaCodiceAula(codiceEsistente);
        validatore.validaDatiAula(codiceNorm, nuovoNome, nuovoEdificio, nuovoPiano, nuovaCapienza);
        if (!archivio.esisteAula(codiceNorm)) {
            throw new DominioException("Nessuna aula trovata con codice '" + codiceNorm + "'.");
        }

        ArchivioDipartimento backup = archivio.creaCopiaDiSicurezza();
        archivio.modificaAula(codiceNorm, nuovoNome, nuovoEdificio, nuovoPiano, nuovaCapienza);
        try {
            repository.salva(archivio);
        } catch (ArchivioException e) {
            archivio.ripristinaDa(backup);
            throw new SalvataggioException("Salvataggio fallito durante la modifica dell'aula: " + e.getMessage(), e);
        }


    }

    /**
     * @brief Elimina un'aula se non ha prenotazioni associate, incluse quelle passate (FI3/Q2).
     *
     * @param[in] codice Codice dell'aula da eliminare.
     * @throws ValidazioneException Se il codice aula non è valido.
     * @throws DominioException Se l'archivio è in sola lettura, l'aula non esiste o ha prenotazioni.
     * @throws SalvataggioException Se il salvataggio fallisce dopo il rollback in memoria.
     *
     * @pre !archivio.isSolaLettura() e !archivio.haPrenotazioniPerAula(codice).
     * @post L'aula è rimossa dall'archivio e la modifica è persistita.
     * @see DominioException
     * @see SalvataggioException
     */
    public void eliminaAula(String codice)
            throws ValidazioneException, DominioException, SalvataggioException {
        verificaOperativo();
        String codiceNorm = validatore.validaENormalizzaCodiceAula(codice);
        if (!archivio.esisteAula(codiceNorm)) {
            throw new DominioException("Nessuna aula trovata con codice '" + codiceNorm + "'.");
        }
        if (archivio.haPrenotazioniPerAula(codiceNorm)) {
            String nomeAula = archivio.trovaAula(codiceNorm)
                    .map(Aula::getNome)
                    .orElse(codiceNorm);
            throw new DominioException("Impossibile eliminare l'aula '" + nomeAula + "' perché è associata a prenotazioni in archivio.");
        }

        ArchivioDipartimento backup = archivio.creaCopiaDiSicurezza();
        archivio.rimuoviAula(codiceNorm);
        try {
            repository.salva(archivio);
        } catch (ArchivioException e) {
            archivio.ripristinaDa(backup);
            throw new SalvataggioException("Salvataggio fallito durante l'eliminazione dell'aula: " + e.getMessage(), e);
        }

 
    }

    /**
     * @brief Restituisce tutte le aule ordinate lessicograficamente in senso crescente per codice.
     *
     * Evita dipendenze dall'ordine di iterazione di strutture hash nella GUI e nei test.
     *
     * @return Lista immutabile o ordinata delle Aula per codice crescente.
     *
     * @pre archivio inizializzato.
     * @post La lista è ordinata in ordine lessicografico crescente sul codice aula.
     * @see cercaAule(String, String, Integer, boolean)
     */
    public List<Aula> getTutteLeAule() {
        List<Aula> lista = new ArrayList<>(archivio.getTutteLeAule());
        lista.sort(Comparator.comparing(Aula::getCodice));
        return lista;

    }

    /**
     * @brief Cerca aule combinando filtri in AND con ordinamento deterministico per codice.
     *
     * Supporta nome (case-insensitive esatto o sottostringa, FI5.1), codice esatto
     * case-sensitive e capienza minima validata (PR-01).
     *
     * @param[in] filtroNome Filtro sul nome dell'aula (opzionale).
     * @param[in] filtroCodice Filtro esatto case-sensitive sul codice aula (opzionale).
     * @param[in] capienzaMinima Capienza minima richiesta (null se assente, non negativa).
     * @param[in] sottostringaNome True per cercare filtroNome come sottostringa, false per match esatto.
     * @return Lista delle aule corrispondenti ordinata per codice crescente.
     * @throws ValidazioneException Se capienzaMinima è negativa o i filtri non sono validi.
     *
     * @pre capienzaMinima null oppure >= 0.
     * @post Le aule restituite soddisfano tutti i filtri attivi e sono ordinate per codice.
     * @see ValidazioneService::validaCapienzaMinima(Integer)
     * @see getTutteLeAule()
     */
    public List<Aula> cercaAule(
            String filtroNome,
            String filtroCodice,
            Integer capienzaMinima,
            boolean sottostringaNome)
            throws ValidazioneException {
        validatore.validaCapienzaMinima(capienzaMinima);

        String codNorm = (filtroCodice != null && !filtroCodice.trim().isEmpty()) ? filtroCodice.trim() : null;
        String nomeNorm = (filtroNome != null && !filtroNome.trim().isEmpty())
                ? filtroNome.trim().toLowerCase(Locale.ROOT)
                : null;

        List<Aula> risultato = new ArrayList<>();
        for (Aula a : getTutteLeAule()) {
            if (codNorm != null && !a.getCodice().equals(codNorm)) {
                continue;
            }
            if (nomeNorm != null) {
                String nomeAula = a.getNome().toLowerCase(Locale.ROOT);
                boolean matchNome = sottostringaNome ? nomeAula.contains(nomeNorm) : nomeAula.equals(nomeNorm);
                if (!matchNome) {
                    continue;
                }
            }
            if (capienzaMinima != null && a.getCapienza() < capienzaMinima) {
                continue;
            }
            risultato.add(a);
        }
        return risultato;
    }

    
}