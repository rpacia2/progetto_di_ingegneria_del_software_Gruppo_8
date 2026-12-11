/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestionale.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import it.unisa.diem.softeng.gestionale.model.Aula;
import it.unisa.diem.softeng.gestionale.model.Docente;
import it.unisa.diem.softeng.gestionale.model.Prenotazione;
import it.unisa.diem.softeng.gestionale.model.ArchivioDipartimento;
import it.unisa.diem.softeng.gestionale.persistence.ArchivioRepository;
import it.unisa.diem.softeng.gestionale.persistence.ArchivioException;
/**
 * @file PrenotazioniService.java
 *
 * @brief Servizio applicativo per disponibilità aule, prenotazioni singole/ricorrenti e cancellazioni.
 *
 * Coordina ricerca disponibilità (UC-07), inserimento atomico di serie o singole occorrenze
 * (UC-08), consultazione ordinata con filtro singolo (FI13/FI13.1) e cancellazione di singola
 * occorrenza o di serie da istante/data (FI14, FI14.1, FI14.2, UC-10 4a).
 *
 * @author Raffaele Pacia
 * @date 2026-12-07
 * @version 1.0
 *
 * @invariant Le operazioni di scrittura sono atomiche sull'intera serie o cancellazione,
 * verificano !archivio.isSolaLettura() ed eseguono un solo salvataggio con rollback su errore.
 * @see PianificatoreSerieEConflitti
 * @see ValidazioneService
 * @see RichiestaPrenotazione
 * @see DominioException
 * @see SalvataggioException
 */
public class PrenotazioniService {
    private static final Comparator<Prenotazione> ORDINAMENTO_PRENOTAZIONI = Comparator
            .comparing(Prenotazione::getInizio)
            .thenComparing(Prenotazione::getFine)
            .thenComparing(p -> p.getAula().getCodice())
            .thenComparing(Prenotazione::getIdOccorrenza);


    private final ArchivioDipartimento archivio;
    private final ArchivioRepository repository;
    private final ValidazioneService validatore;
    private final PianificatoreSerieEConflitti pianificatore;

    /**
     * @brief Costruisce il servizio per la gestione delle prenotazioni.
     *
     * @param[in] archivio Stato in memoria dell'archivio dipartimentale.
     * @param[inout] repository Componente di persistenza dell'archivio.
     * @param[in] validatore Servizio di validazione e normalizzazione.
     * @param[in] pianificatore Componente per serie, filtri temporali e conflitti.
     *
     * @pre archivio, repository, validatore e pianificatore non devono essere null.
     * @post Il servizio è inizializzato e pronto all'uso.
     */
    public PrenotazioniService(
            ArchivioDipartimento archivio,
            ArchivioRepository repository,
            ValidazioneService validatore,
            PianificatoreSerieEConflitti pianificatore) {
        this.archivio = archivio;
        this.repository = repository;
        this.validatore = validatore;
        this.pianificatore = pianificatore;


    }
     private void verificaOperativo() throws DominioException {
        if (archivio.isSolaLettura()) {
            throw new DominioException("Operazione non consentita: l'archivio è in modalità sola lettura.");
        }
    }


    /**
     * @brief Cerca le aule disponibili per una data e fascia oraria (UC-07).
     *
     * Valida la fascia oraria, considera prenotazioni multi-giorno o a cavallo della mezzanotte
     * tramite Prenotazione::siSovrapponeA e restituisce le aule libere ordinate
     * lessicograficamente in senso crescente per codice.
     *
     * @param[in] data Data di ricerca.
     * @param[in] oraInizio Ora di inizio della fascia oraria.
     * @param[in] oraFine Ora di fine della fascia oraria.
     * @return Lista delle istanze di Aula disponibili ordinata per codice crescente.
     * @throws ValidazioneException Se data, oraInizio o oraFine sono null oppure se oraFine non è successiva a oraInizio.
     *
     * @pre oraFine.isAfter(oraInizio).
     * @post Le aule restituite non hanno alcuna sovrapposizione nella fascia richiesta.
     * @see ValidazioneService::validaFasciaOraria(LocalDate, LocalTime, LocalTime)
     * @see PianificatoreSerieEConflitti::esisteSovrapposizione(Prenotazione, LocalDateTime, LocalDateTime)
     */
    public List<Aula> cercaAuleDisponibili(
            LocalDate data, LocalTime oraInizio, LocalTime oraFine) throws ValidazioneException {
        validatore.validaFasciaOraria(data, oraInizio, oraFine);
        LocalDateTime inizio = LocalDateTime.of(data, oraInizio);
        LocalDateTime fine = LocalDateTime.of(data, oraFine);

        List<Prenotazione> tuttePrenotazioni = archivio.getTutteLePrenotazioni();
        List<Aula> disponibili = new ArrayList<>();

        for (Aula aula : archivio.getTutteLeAule()) {
            boolean occupata = false;
            for (Prenotazione p : tuttePrenotazioni) {
                if (p.getAula().equals(aula) && pianificatore.esisteSovrapposizione(p, inizio, fine)) {
                    occupata = true;
                    break;
                }
            }
            if (!occupata) {
                disponibili.add(aula);
            }
        }
        disponibili.sort(Comparator.comparing(Aula::getCodice));
        return disponibili;


    }

    /**
     * @brief Inserisce una prenotazione singola o un'intera serie settimanale in modo atomico (UC-08).
     *
     * Valida la richiesta, verifica l'esistenza di aula e docente, genera le occorrenze,
     * controlla conflitti interni e con l'archivio, aggiorna l'archivio e salva su repository.
     *
     * @param[in] richiesta Richiesta di prenotazione da inserire.
     * @throws ValidazioneException Se la richiesta non è valida.
     * @throws DominioException Se l'archivio è in sola lettura, aula/docente mancano o ci sono conflitti.
     * @throws SalvataggioException Se il salvataggio fallisce dopo il rollback in memoria.
     *
     * @pre !archivio.isSolaLettura() e richiesta valida.
     * @post Tutte le occorrenze della serie sono inserite e persistite insieme, oppure nessuna.
     * @see ValidazioneService::validaRichiesta(RichiestaPrenotazione)
     * @see PianificatoreSerieEConflitti::generaOccorrenzeSettimanali(RichiestaPrenotazione, Aula, model.Docente)
     * @see PianificatoreSerieEConflitti::verificaConflittiInterni(List)
     * @see PianificatoreSerieEConflitti::verificaConflittiConArchivio(List, List)
     */
    public void inserisciPrenotazione(RichiestaPrenotazione richiesta)
            throws ValidazioneException, DominioException, SalvataggioException {
        verificaOperativo();
        RichiestaPrenotazione richiestaNorm = validatore.validaRichiesta(richiesta);

        Aula aula = archivio.trovaAula(richiestaNorm.getCodiceAula()).orElseThrow(() ->
                new DominioException("Aula non trovata in archivio: '" + richiestaNorm.getCodiceAula() + "'."));
        Docente docente = archivio.trovaDocente(richiestaNorm.getEmailDocente()).orElseThrow(() ->
                new DominioException("Docente non trovato in archivio: '" + richiestaNorm.getEmailDocente() + "'."));

        List<Prenotazione> nuoveOccorrenze = pianificatore.generaOccorrenzeSettimanali(richiestaNorm, aula, docente);
        pianificatore.verificaConflittiInterni(nuoveOccorrenze);
        pianificatore.verificaConflittiConArchivio(nuoveOccorrenze, archivio.getTutteLePrenotazioni());

        ArchivioDipartimento backup = archivio.creaCopiaDiSicurezza();
        archivio.aggiungiPrenotazioni(nuoveOccorrenze);
        try {
            repository.salva(archivio);
        } catch (ArchivioException e) {
            archivio.ripristinaDa(backup);
            throw new SalvataggioException("Salvataggio fallito durante l'inserimento della prenotazione: " + e.getMessage(), e);
        }


    }

    /**
     * @brief Restituisce le prenotazioni ordinate cronologicamente con filtro singolo opzionale (FI13/FI13.1).
     *
     * Ordina per inizio crescente, poi fine, codiceAula e idOccorrenza. Stringhe null, vuote o di
     * soli spazi equivalgono a filtro assente. Ammette al più un filtro attivo alla volta; se
     * entrambi sono valorizzati solleva ValidazioneException; se filtro assente in archivio
     * restituisce lista vuota.
     *
     * @param[in] codiceAulaFiltro Codice aula opzionale per il filtro.
     * @param[in] emailDocenteFiltro E-mail docente opzionale per il filtro.
     * @return Lista ordinata delle Prenotazione corrispondenti.
     * @throws ValidazioneException Se sia codiceAulaFiltro sia emailDocenteFiltro sono valorizzati.
     *
     * @pre Al massimo uno tra codiceAulaFiltro e emailDocenteFiltro contiene testo non bianco.
     * @post Le prenotazioni sono ordinate secondo FI13/FI13.1.
     */
    public List<Prenotazione> getPrenotazioniOrdinate(
            String codiceAulaFiltro, String emailDocenteFiltro) throws ValidazioneException {
        String aulaNorm = (codiceAulaFiltro != null && !codiceAulaFiltro.trim().isEmpty())
                ? codiceAulaFiltro.trim()
                : null;
        String docenteNorm = (emailDocenteFiltro != null && !emailDocenteFiltro.trim().isEmpty())
                ? validatore.validaENormalizzaEmail(emailDocenteFiltro)
                : null;

        if (aulaNorm != null && docenteNorm != null) {
            throw new ValidazioneException("È possibile filtrare per aula oppure per docente, non contemporaneamente.");
        }

        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : archivio.getTutteLePrenotazioni()) {
            if (aulaNorm != null && !p.getAula().getCodice().equals(aulaNorm)) {
                continue;
            }
            if (docenteNorm != null && !p.getDocente().getEmail().equals(docenteNorm)) {
                continue;
            }
            risultato.add(p);
        }
        risultato.sort(ORDINAMENTO_PRENOTAZIONI);
        return risultato;

    }

    /**
     * @brief Cancella una singola occorrenza di prenotazione dato il suo idOccorrenza (FI14).
     *
     * @param[in] idOccorrenza Identificativo dell'occorrenza da rimuovere.
     * @throws ValidazioneException Se idOccorrenza è null o vuoto.
     * @throws DominioException Se l'archivio è in sola lettura o l'occorrenza non esiste.
     * @throws SalvataggioException Se il salvataggio fallisce dopo il rollback in memoria.
     *
     * @pre idOccorrenza non nullo/vuoto e !archivio.isSolaLettura().
     * @post L'occorrenza è rimossa dall'archivio e la modifica è persistita.
     */
    public void cancellaSingolaOccorrenza(String idOccorrenza)
            throws ValidazioneException, DominioException, SalvataggioException {
        verificaOperativo();
        String idNorm = validatore.validaENormalizzaTesto(idOccorrenza, "ID occorrenza");

        Prenotazione trovata = null;
        for (Prenotazione p : archivio.getTutteLePrenotazioni()) {
            if (p.getIdOccorrenza().equals(idNorm)) {
                trovata = p;
                break;
            }
        }
        if (trovata == null) {
            throw new DominioException("Nessuna prenotazione trovata con ID '" + idNorm + "'.");
        }

        ArchivioDipartimento backup = archivio.creaCopiaDiSicurezza();
        archivio.rimuoviPrenotazioni(Collections.singletonList(trovata));
        try {
            repository.salva(archivio);
        } catch (ArchivioException e) {
            archivio.ripristinaDa(backup);
            throw new SalvataggioException("Salvataggio fallito durante la cancellazione della prenotazione: " + e.getMessage(), e);
        }


    }

    /**
     * @brief Cancella le occorrenze di una serie a partire da un istante inclusivo (FI14.1, UC-10 4a).
     *
     * Se la serie esiste ma nessuna occorrenza soddisfa il filtro rispetto a istanteConferma,
     * restituisce 0 senza modificare l'archivio né invocare il salvataggio.
     *
     * @param[in] idSerie Identificativo della serie di prenotazioni.
     * @param[in] istanteConferma Istante soglia inclusivo di conferma.
     * @return Numero di occorrenze effettivamente cancellate.
     * @throws ValidazioneException Se idSerie è null/vuoto oppure istanteConferma è null.
     * @throws DominioException Se l'archivio è in sola lettura o idSerie non esiste in archivio.
     * @throws SalvataggioException Se il salvataggio fallisce dopo il rollback in memoria.
     *
     * @pre idSerie non nullo/vuoto e istanteConferma non nullo.
     * @post Se count > 0, le occorrenze filtrate sono rimosse e salvate; se count == 0, archivio intatto.
     * @see PianificatoreSerieEConflitti::filtraDaIstanteInclusivo(List, LocalDateTime)
     */
    public int cancellaSerieDaIstanteConferma(String idSerie, LocalDateTime istanteConferma)
            throws ValidazioneException, DominioException, SalvataggioException {
        verificaOperativo();
        String serieNorm = validatore.validaENormalizzaTesto(idSerie, "ID serie");
        if (istanteConferma == null) {
            throw new ValidazioneException("L'istante di conferma non può essere nullo.");
        }

        List<Prenotazione> serie = trovaOccorrenzeSerie(serieNorm);
        List<Prenotazione> daRimuovere = pianificatore.filtraDaIstanteInclusivo(serie, istanteConferma);
        if (daRimuovere.isEmpty()) {
            return 0;
        }

        rimuoviESalva(daRimuovere);
        return daRimuovere.size();
    }

   

    /**
     * @brief Cancella le occorrenze di una serie a partire da una data inclusiva (FI14.2, UC-10 4a).
     *
     * Se la serie esiste ma nessuna occorrenza ricade a partire da dataDa, restituisce 0 senza
     * modificare l'archivio né salvare.
     *
     * @param[in] idSerie Identificativo della serie di prenotazioni.
     * @param[in] dataDa Data minima inclusiva a partire dalla quale cancellare.
     * @return Numero di occorrenze effettivamente cancellate.
     * @throws ValidazioneException Se idSerie è null/vuoto oppure dataDa è null.
     * @throws DominioException Se l'archivio è in sola lettura o idSerie non esiste in archivio.
     * @throws SalvataggioException Se il salvataggio fallisce dopo il rollback in memoria.
     *
     * @pre idSerie non nullo/vuoto e dataDa non nulla.
     * @post Se count > 0, le occorrenze a partire da dataDa sono rimosse e salvate; se count == 0, archivio intatto.
     * @see PianificatoreSerieEConflitti::filtraDaDataInclusiva(List, LocalDate)
     */
    public int cancellaSerieDaData(String idSerie, LocalDate dataDa)
            throws ValidazioneException, DominioException, SalvataggioException {
        verificaOperativo();
        String serieNorm = validatore.validaENormalizzaTesto(idSerie, "ID serie");
        if (dataDa == null) {
            throw new ValidazioneException("La data di inizio cancellazione non può essere nulla.");
        }

        List<Prenotazione> serie = trovaOccorrenzeSerie(serieNorm);
        List<Prenotazione> daRimuovere = pianificatore.filtraDaDataInclusiva(serie, dataDa);
        if (daRimuovere.isEmpty()) {
            return 0;
        }

        rimuoviESalva(daRimuovere);
        return daRimuovere.size();


    }
    /**
     * @brief Recupera tutte le occorrenze di prenotazione associate a una serie.
     *
     * Scorre le prenotazioni presenti nell'archivio raccogliendo quelle con
     * identificativo di serie coincidente con idSerie.
     *
     * @param[in] idSerie Identificativo della serie di prenotazioni da cercare.
     * @return Lista non vuota delle prenotazioni appartenenti alla serie indicata.
     *
     * @throws DominioException Se non risulta presente alcuna occorrenza per idSerie.
     *
     * @pre idSerie != null && !idSerie.trim().isEmpty()
     * @pre archivio != null
     * @post \result != null && !\result.isEmpty()
     *
     * @see Prenotazione::getIdSerie()
     */
    private List<Prenotazione> trovaOccorrenzeSerie(String idSerie) throws DominioException {
        List<Prenotazione> serie = new ArrayList<>();
        for (Prenotazione p : archivio.getTutteLePrenotazioni()) {
            if (idSerie.equals(p.getIdSerie())) {
                serie.add(p);
            }
        }
        if (serie.isEmpty()) {
            throw new DominioException("Nessuna serie di prenotazioni trovata con ID '" + idSerie + "'.");
        }
        return serie;
    }
    
    /**
     * @brief Rimuove le prenotazioni indicate dall'archivio e persiste il nuovo stato.
     *
     * Crea una copia di sicurezza dell'archivio prima della rimozione, applica la
     * cancellazione in memoria e tenta il salvataggio tramite repository; in caso di
     * errore di persistenza ripristina lo stato precedente e solleva SalvataggioException.
     *
     * @param[in] daRimuovere Lista delle prenotazioni da eliminare dall'archivio.
     *
     * @throws SalvataggioException Se il salvataggio sul repository fallisce dopo la rimozione.
     *
     * @pre daRimuovere != null
     * @pre archivio != null && repository != null
     * @post In caso di successo, le prenotazioni indicate sono rimosse e salvate su disco;
     *       in caso di errore, lo stato dell'archivio in memoria e' ripristinato da backup.
     *
     * @see ArchivioDipartimento::creaCopiaDiSicurezza()
     * @see ArchivioDipartimento::ripristinaDa(ArchivioDipartimento)
     * @see ArchivioRepository::salva(ArchivioDipartimento)
     */
    private void rimuoviESalva(List<Prenotazione> daRimuovere) throws SalvataggioException {
        ArchivioDipartimento backup = archivio.creaCopiaDiSicurezza();
        archivio.rimuoviPrenotazioni(daRimuovere);
        try {
            repository.salva(archivio);
        } catch (ArchivioException e) {
            archivio.ripristinaDa(backup);
            throw new SalvataggioException("Salvataggio fallito durante la cancellazione della serie: " + e.getMessage(), e);
        }
    }

}