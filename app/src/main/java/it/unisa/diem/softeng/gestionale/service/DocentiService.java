/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestionale.service;
import java.util.ArrayList;
import it.unisa.diem.softeng.gestionale.model.Docente;
import it.unisa.diem.softeng.gestionale.model.ArchivioDipartimento;
import it.unisa.diem.softeng.gestionale.persistence.ArchivioRepository;
import it.unisa.diem.softeng.gestionale.persistence.ArchivioException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
 
/**
 * @file DocentiService.java
 *
 * @brief Servizio applicativo per la gestione, ricerca e ordinamento dei docenti.
 *
 * Gestisce inserimento, modifica, eliminazione con controllo delle prenotazioni associate
 * (FI8/Q2), ordinamento case-insensitive con spareggio lessicografico (FI9/PR-01) e
 * ricerca filtrata per cognome o e-mail (FI10/FI10.1).
 *
 * @author Raffaele Pacia
 * @date 2026-12-07
 * @version 1.0
 *
 * @invariant Le scritture verificano !archivio.isSolaLettura(), eseguono un singolo salvataggio
 * e ripristinano lo snapshot su errore di persistenza.
 * @see CriterioDocente
 * @see Docente
 * @see ValidazioneService
 * @see DominioException
 * @see SalvataggioException
 */
public class DocentiService {
    
    private static final Comparator<Docente> ORDINAMENTO_DOCENTI = Comparator
            .comparing((Docente d) -> d.getCognome().toLowerCase(Locale.ROOT))
            .thenComparing(d -> d.getNome().toLowerCase(Locale.ROOT))
            .thenComparing(Docente::getEmail)
            .thenComparing(Docente::getCognome)
            .thenComparing(Docente::getNome);

    private final ArchivioDipartimento archivio;
    private final ArchivioRepository repository;
    private final ValidazioneService validatore;

    /**
     * @brief Costruisce il servizio per la gestione dei docenti.
     *
     * @param[in] archivio Stato in memoria dell'archivio dipartimentale.
     * @param[in] repository Componente di persistenza dell'archivio.
     * @param[in] validatore Servizio di validazione e normalizzazione.
     *
     * @pre archivio, repository e validatore non devono essere null.
     * @post Il servizio è pronto per operare sui docenti.
     */
    public DocentiService(
            ArchivioDipartimento archivio,
            ArchivioRepository repository,
            ValidazioneService validatore) {
        this.archivio = archivio;
        this.repository = repository;
        this.validatore = validatore;

    }
    
    private void verificaOperativo() throws DominioException {
        if (archivio.isSolaLettura()) {
            throw new DominioException("Operazione non consentita: l'archivio è in modalità sola lettura.");
        }
    }


    /**
     * @brief Inserisce un nuovo docente nell'archivio e persiste la modifica.
     *
     * @param[in] email Indirizzo e-mail del docente.
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @throws ValidazioneException Se i dati del docente non sono validi.
     * @throws DominioException Se l'archivio è in sola lettura o il docente esiste già.
     * @throws SalvataggioException Se il salvataggio fallisce dopo il rollback in memoria.
     *
     * @pre !archivio.isSolaLettura() e docente non già presente.
     * @post Il docente è inserito nell'archivio e salvato sul repository.
     * @see ValidazioneService::validaDatiDocente(String, String, String)
     */
    public void inserisciDocente(String email, String nome, String cognome)
            throws ValidazioneException, DominioException, SalvataggioException, ArchivioException {
        verificaOperativo();
        validatore.validaDatiDocente(email, nome, cognome);
        Docente nuovo = new Docente(email, nome, cognome);
        if (archivio.esisteDocente(nuovo.getEmail())) {
            throw new DominioException("Esiste già un docente registrato con e-mail '" + nuovo.getEmail() + "'.");
        }

        ArchivioDipartimento backup = archivio.creaCopiaDiSicurezza();
        archivio.aggiungiDocente(nuovo);
        try {
            repository.salva(archivio);
        } catch (ArchivioException e) {
            archivio.ripristinaDa(backup);
            throw new SalvataggioException("Salvataggio fallito durante l'inserimento del docente: " + e.getMessage(), e);
        }

    }

    /**
     * @brief Modifica nome e cognome di un docente esistente e persiste l'aggiornamento.
     *
     * @param[in] emailEsistente Indirizzo e-mail del docente da modificare.
     * @param[in] nuovoNome Nuovo nome del docente.
     * @param[in] nuovoCognome Nuovo cognome del docente.
     * @throws ValidazioneException Se i dati forniti non sono validi.
     * @throws DominioException Se l'archivio è in sola lettura o il docente non esiste.
     * @throws SalvataggioException Se il salvataggio fallisce dopo il rollback in memoria.
     *
     * @pre !archivio.isSolaLettura() e il docente identificato da emailEsistente esiste.
     * @post I dati del docente sono aggiornati e persistiti.
     */
    public void modificaDocente(String emailEsistente, String nuovoNome, String nuovoCognome)
            throws ValidazioneException, DominioException, SalvataggioException {
        verificaOperativo();
        String emailNorm = validatore.validaENormalizzaEmail(emailEsistente);
        validatore.validaDatiDocente(emailNorm, nuovoNome, nuovoCognome);
        if (!archivio.esisteDocente(emailNorm)) {
            throw new DominioException("Nessun docente trovato con e-mail '" + emailNorm + "'.");
        }

        ArchivioDipartimento backup = archivio.creaCopiaDiSicurezza();
        archivio.modificaDocente(emailNorm, nuovoNome, nuovoCognome);
        try {
            repository.salva(archivio);
        } catch (ArchivioException e) {
            archivio.ripristinaDa(backup);
            throw new SalvataggioException("Salvataggio fallito durante la modifica del docente: " + e.getMessage(), e);
        }

    }

    /**
     * @brief Elimina un docente se non ha prenotazioni associate, incluse quelle passate (FI8/Q2).
     *
     * @param[in] email Indirizzo e-mail del docente da eliminare.
     * @throws ValidazioneException Se l'e-mail non è valida.
     * @throws DominioException Se l'archivio è in sola lettura, il docente non esiste o ha prenotazioni.
     * @throws SalvataggioException Se il salvataggio fallisce dopo il rollback in memoria.
     *
     * @pre !archivio.isSolaLettura() e !archivio.haPrenotazioniPerDocente(email).
     * @post Il docente è rimosso dall'archivio e la modifica è salvata.
     */
    public void eliminaDocente(String email)
            throws ValidazioneException, DominioException, SalvataggioException {
        verificaOperativo();
        String emailNorm = validatore.validaENormalizzaEmail(email);
        if (!archivio.esisteDocente(emailNorm)) {
            throw new DominioException("Nessun docente trovato con e-mail '" + emailNorm + "'.");
        }
        if (archivio.haPrenotazioniPerDocente(emailNorm)) {
            throw new DominioException("Impossibile eliminare il docente '" + emailNorm + "' perché associato a prenotazioni in archivio.");
        }

        ArchivioDipartimento backup = archivio.creaCopiaDiSicurezza();
        archivio.rimuoviDocente(emailNorm);
        try {
            repository.salva(archivio);
        } catch (ArchivioException e) {
            archivio.ripristinaDa(backup);
            throw new SalvataggioException("Salvataggio fallito durante l'eliminazione del docente: " + e.getMessage(), e);
        }

    }

    /**
     * @brief Restituisce i docenti ordinati case-insensitive per cognome, nome ed e-mail (FI9/PR-01).
     *
     * In caso di parità usa spareggio lessicografico deterministico.
     *
     * @return Lista ordinata dei  Docente.
     *
     * @pre archivio inizializzato.
     * @post La lista è ordinata secondo le regole FI9/PR-01.
     * @see cercaDocenti(CriterioDocente, String, boolean)
     */
    public List<Docente> getDocentiOrdinati() {
        List<Docente> lista = new ArrayList<>(archivio.getTuttiIDocenti());
        lista.sort(ORDINAMENTO_DOCENTI);
        return lista;


    }

    /**
     * @brief Cerca docenti in base al criterio selezionato preservando l'ordinamento FI9.
     *
     * Se testo è vuoto o nullo ripristina l'elenco completo; il confronto è case-insensitive
     * e la ricerca per sottostringa è abilitata solo per CriterioDocente::COGNOME (FI10.1).
     *
     * @param[in] criterio Criterio di ricerca (CriterioDocente::COGNOME} o CriterioDocente::EMAIL}).
     * @param[in] testo Testo di ricerca.
     * @param[in] sottostringaCognome True per cercare come sottostringa quando il criterio è COGNOME.
     * @return Lista filtrata dei Docente nell'ordine FI9.
     *
     * @pre criterio non nullo quando si applica un filtro non vuoto.
     * @post I docenti restituiti rispettano criterio e filtro e mantengono l'ordinamento FI9.
     * @see CriterioDocente
     * @see getDocentiOrdinati()
     */
    public List<Docente> cercaDocenti(
            CriterioDocente criterio, String testo, boolean sottostringaCognome) throws ValidazioneException {
       if (criterio == null) {
            throw new ValidazioneException("Il criterio di ricerca docente è obbligatorio.");
        }
        List<Docente> ordinati = getDocentiOrdinati();
        if (testo == null || testo.trim().isEmpty()) {
            return ordinati;
        }
        String filtroNorm = testo.trim().toLowerCase(Locale.ROOT);
        List<Docente> risultato = new ArrayList<>();

        for (Docente d : ordinati) {
            if (criterio == CriterioDocente.COGNOME) {
                String cognomeDocente = d.getCognome().toLowerCase(Locale.ROOT);
                boolean match = sottostringaCognome
                        ? cognomeDocente.contains(filtroNorm)
                        : cognomeDocente.equals(filtroNorm);
                if (match) {
                    risultato.add(d);
                }
            } else if (criterio == CriterioDocente.EMAIL) {
                if (d.getEmail().equals(filtroNorm)) {
                    risultato.add(d);
                }
            }
        }
        return risultato;
    }
 
    }
}