/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestionale.service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import it.unisa.diem.softeng.gestionale.model.Aula;
import it.unisa.diem.softeng.gestionale.model.Docente;
import it.unisa.diem.softeng.gestionale.model.Prenotazione;
import java.time.format.DateTimeFormatter;
/**
 * @file PianificatoreSerieEConflitti.java
 *
 * @brief Componente di pianificazione delle serie settimanali, filtro temporale e controllo conflitti.
 *
 * Gestisce la generazione delle occorrenze settimanali (PR-03), il rilevamento di
 * sovrapposizioni temporali (PR-02, FI15-FI17) e il filtraggio delle serie a partire
 * da un istante o da una data inclusiva (FI14.1, FI14.2).
 *
 * @author Raffaele Pacia
 * @date 2026-12-07
 * @version 1.0
 *
 * @invariant Tutte le occorrenze generate preservano durata e orari dell'intervallo iniziale.
 * @see Prenotazione
 * @see PrenotazioniService
 * @see DominioException
 */
public class PianificatoreSerieEConflitti {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    



    /**
     * @brief Costruisce un'istanza di PianificatoreSerieEConflitti.
     *
     * @post L'istanza è pronta per generare occorrenze, filtrare serie e rilevare conflitti.
     */
    public PianificatoreSerieEConflitti() {
    }

    /**
     * @brief Verifica se una prenotazione si sovrappone all'intervallo [inizio, fine).
     *
     * Delega direttamente a Prenotazione::siSovrapponeA(LocalDateTime, LocalDateTime).
     *
     * @param[in] p Prenotazione esistente o occorrenza da confrontare.
     * @param[in] inizio Estremo inferiore dell'intervallo da verificare.
     * @param[in] fine Estremo superiore dell'intervallo da verificare.
     * @return True se esiste sovrapposizione temporale, false altrimenti.
     *
     * @pre p, inizio e fine non devono essere null; fine deve essere successiva a inizio.
     * @post L'esito riflette la sovrapposizione calcolata da Prenotazione::siSovrapponeA.
     * @see Prenotazione::siSovrapponeA(LocalDateTime, LocalDateTime)
     */
    public boolean esisteSovrapposizione(Prenotazione p, LocalDateTime inizio, LocalDateTime fine) {
        return p.siSovrapponeA(inizio, fine);
    }

    /**
     * @brief Genera la lista delle occorrenze settimanali a partire da una richiesta validata (PR-03).
     *
     * Trasla inizio e fine di 7 giorni alla volta preservando orari e durata; include ogni
     * occorrenza con data di inizio minore o uguale a dataTermineRicorrenza (anche se
     * la data di fine supera il termine), copia il termine originale su ogni occorrenza e
     * assegna UUID a idOccorrenza e un idSerie condiviso se la richiesta è ricorrente.
     *
     * @param[in] richiesta Richiesta di prenotazione già validata e normalizzata.
     * @param[in] aula Entità Aula associata.
     * @param[in] docente Entità Docente associata.
     * @return Lista ordinata delle Prenotazione generate.
     *
     * @pre richiesta è stata validata tramite ValidazioneService::validaRichiesta(RichiestaPrenotazione);
     * aula e docente non sono null.
     * @post Ogni occorrenza ha idOccorrenza univoco; se ricorrente, tutte condividono lo stesso idSerie.
     * @see RichiestaPrenotazione
     * @see Prenotazione
     */
    public List<Prenotazione> generaOccorrenzeSettimanali(
            RichiestaPrenotazione richiesta, Aula aula, Docente docente) {
        List<Prenotazione> risultato = new ArrayList<>();
        if (!richiesta.isRicorrenteSettimanale()) {
            Prenotazione singola = new Prenotazione(
                    UUID.randomUUID().toString(),
                    null,
                    null,
                    aula,
                    docente,
                    richiesta.getTipoAttivita(),
                    richiesta.getDenominazione(),
                    richiesta.getInizio(),
                    richiesta.getFine()
            );
            risultato.add(singola);
            return risultato;
        }

        String idSerie = UUID.randomUUID().toString();
        LocalDate termine = richiesta.getDataTermineRicorrenza();
        LocalDateTime correnteInizio = richiesta.getInizio();
        LocalDateTime correnteFine = richiesta.getFine();

        while (!correnteInizio.toLocalDate().isAfter(termine)) {
            Prenotazione occorrenza = new Prenotazione(
                    UUID.randomUUID().toString(),
                    idSerie,
                    termine,
                    aula,
                    docente,
                    richiesta.getTipoAttivita(),
                    richiesta.getDenominazione(),
                    correnteInizio,
                    correnteFine
            );
            risultato.add(occorrenza);
            correnteInizio = correnteInizio.plusWeeks(1);
            correnteFine = correnteFine.plusWeeks(1);
        }

        return risultato;



    }

    /**
     * @brief Verifica conflitti interni tra le occorrenze di una stessa serie.
     *
     * Controlla sovrapposizioni interne tra occorrenze e intercetta serie con singole
     * occorrenze multi-giorno di durata superiore a 7 giorni, sollevando DominioException
     * con indicazione di risorsa e intervallo.
     *
     * @param[in] serie Lista delle occorrenze della serie da controllare.
     * @throws DominioException Se vengono rilevati conflitti interni o occorrenze oltre i 7 giorni.
     *
     * @pre serie non deve essere null.
     * @post Se non solleva eccezione, non vi sono conflitti interni nella serie.
     * @see verificaConflittiConArchivio(List, List)
     * @see DominioException
     */
    public void verificaConflittiInterni(List<Prenotazione> serie) throws DominioException {
        for (int i = 0; i < serie.size(); i++) {
            Prenotazione p1 = serie.get(i);
            for (int j = i + 1; j < serie.size(); j++) {
                Prenotazione p2 = serie.get(j);
                if (esisteSovrapposizione(p1, p2.getInizio(), p2.getFine())) {
                    throw new DominioException(
                            "Conflitto interno alla serie ricorrente sull'aula " + p1.getAula().getCodice()
                                    + " e docente " + p1.getDocente().getEmail()
                                    + " tra [" + p1.getInizio().format(FMT) + " - " + p1.getFine().format(FMT) + "]"
                                    + " e [" + p2.getInizio().format(FMT) + " - " + p2.getFine().format(FMT) + "].");
                }
            }
        }

    }

    /**
     * @brief Verifica conflitti tra le nuove occorrenze e le prenotazioni già presenti in archivio.
     *
     * Confronta le occorrenze che condividono aula o docente tramite esisteSovrapposizione
     * e solleva DominioException indicando risorsa e intervallo in conflitto.
     *
     * @param[in] nuove Nuove occorrenze da inserire.
     * @param[in] esistenti Prenotazioni già presenti nell'archivio.
     * @throws DominioException Se viene rilevata almeno una sovrapposizione su aula o docente.
     *
     * @pre nuove ed esistenti non devono essere null.
     * @post Se non solleva eccezione, nessuna nuova occorrenza collide con quelle esistenti.
     * @see esisteSovrapposizione(Prenotazione, LocalDateTime, LocalDateTime)
     * @see DominioException
     */
    public void verificaConflittiConArchivio(List<Prenotazione> nuove, List<Prenotazione> esistenti)
            throws DominioException {
         for (Prenotazione nuova : nuove) {
            for (Prenotazione esistente : esistenti) {
                boolean stessaAula = esistente.getAula().equals(nuova.getAula());
                boolean stessoDocente = esistente.getDocente().equals(nuova.getDocente());
                if ((stessaAula || stessoDocente)
                        && esisteSovrapposizione(esistente, nuova.getInizio(), nuova.getFine())) {
                    String risorsa = stessaAula
                            ? "Aula " + nuova.getAula().getCodice()
                            : "Docente " + nuova.getDocente().getEmail();
                    throw new DominioException(
                            "Conflitto rilevato per " + risorsa
                                    + " nell'intervallo [" + esistente.getInizio().format(FMT)
                                    + " - " + esistente.getFine().format(FMT) + "].");
                }
            }
        }

    }

    /**
     * @brief Filtra le occorrenze di una serie con inizio maggiore o uguale a una soglia temporale (FI14.1).
     *
     * @param[in] serie Lista di prenotazioni da filtrare.
     * @param[in] soglia Istante minimo inclusivo (inizio >= soglia).
     * @return Lista delle prenotazioni che soddisfano la condizione temporale.
     *
     * @pre serie e soglia non devono essere null.
     * @post Ogni elemento restituito ha !p.getInizio().isBefore(soglia).
     * @see PrenotazioniService::cancellaSerieDaIstanteConferma(String, LocalDateTime)
     */
    public List<Prenotazione> filtraDaIstanteInclusivo(List<Prenotazione> serie, LocalDateTime soglia) {
        List<Prenotazione> filtrate = new ArrayList<>();
        for (Prenotazione p : serie) {
            if (!p.getInizio().isBefore(soglia)) {
                filtrate.add(p);
            }
        }
        return filtrate;

    }

    /**
     * @brief Filtra le occorrenze di una serie a partire da una data inclusiva (FI14.2).
     *
     * Mantiene le occorrenze per cui !p.getInizio().toLocalDate().isBefore(dataDa).
     *
     * @param[in] serie Lista di prenotazioni da filtrare.
     * @param[in] dataDa Data minima inclusiva.
     * @return Lista delle prenotazioni a partire da dataDa.
     *
     * @pre serie e dataDa non devono essere null.
     * @post Ogni elemento restituito ha data di inizio maggiore o uguale a dataDa.
     * @see PrenotazioniService::cancellaSerieDaData(String, LocalDate)
     */
    public List<Prenotazione> filtraDaDataInclusiva(List<Prenotazione> serie, LocalDate dataDa) {
        List<Prenotazione> filtrate = new ArrayList<>();
        for (Prenotazione p : serie) {
            if (!p.getInizio().toLocalDate().isBefore(dataDa)) {
                filtrate.add(p);
            }
        }
        return filtrate;

    }
}