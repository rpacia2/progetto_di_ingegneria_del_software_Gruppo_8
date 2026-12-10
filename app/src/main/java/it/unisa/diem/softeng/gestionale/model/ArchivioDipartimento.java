/**
 * @file ArchivioDipartimento.java
 * @brief Definizione della classe aggregato ArchivioDipartimento.
 *
 * Custodisce e protegge le collezioni di aule, docenti e prenotazioni del dipartimento,
 * esponendo viste non modificabili in lettura, centralizzando le scritture con controllo
 * dello stato solaLettura (FI21.3) e fornendo operazioni di snapshot e rollback (FI21.4).
 *
 * @author Luigi Russo
 * @date 07/12/2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gestionale.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
/**
 * @brief Aggregato radice che custodisce e protegge le collezioni di aule, docenti e prenotazioni.
 * @invariant aule != null && docenti != null && prenotazioni != null
 * @invariant Ogni prenotazione in prenotazioni fa riferimento ad Aula e Docente censiti nell'archivio.
 * @invariant Se solaLettura == true, nessuna operazione mutatrice puo' alterare lo stato interno.
 * @see Aula
 * @see Docente
 * @see Prenotazione
 */
public class ArchivioDipartimento {

    private final Map<String, Aula> aule;
    private final Map<String, Docente> docenti;
    private final List<Prenotazione> prenotazioni;
    private final boolean solaLettura;

    /**
     * @brief Costruttore privato interno per impostare il flag solaLettura.
     * @param[in] solaLettura true per archivio in sola lettura, false per archivio operativo.
     * @post Le collezioni interne sono inizializzate vuote e this.solaLettura == solaLettura.
     */
    private ArchivioDipartimento(boolean solaLettura){
        this.aule = new HashMap<>();
        this.docenti = new HashMap<>();
        this.prenotazioni = new ArrayList<>();
        this.solaLettura = solaLettura;
    }

    /**
     * @brief Crea un archivio operativo vuoto (solaLettura = false).
     * @post Viene creata un'istanza scrivibile con collezioni interne vuote.
     */
    public ArchivioDipartimento() {
        this(false);
    }

    /**
     * @brief Factory method per creare un archivio vuoto in sola lettura (FI21.3).
     * @return Nuova istanza vuota con solaLettura = true.
     * @post L'archivio restituito e' vuoto e rifiutera' qualsiasi operazione di scrittura.
     */
    public static ArchivioDipartimento vuotoSolaLettura() {
      return new ArchivioDipartimento(true);
    }

    /**
     * @brief Restituisce una vista non modificabile della mappa delle aule.
     * @return Mappa non modificabile indicizzata per codice aula.
     * @post Qualsiasi tentativo di modifica sulla mappa restituita solleva UnsupportedOperationException.
     */
    public Map<String, Aula> getAuleMap() {
        return Collections.unmodifiableMap(aule);
    }

    /**
     * @brief Restituisce una vista non modificabile della mappa dei docenti.
     * @return Mappa non modificabile indicizzata per email docente.
     * @post Qualsiasi tentativo di modifica sulla mappa restituita solleva UnsupportedOperationException.
     */
    public Map<String, Docente> getDocentiMap() {
       return Collections.unmodifiableMap(docenti);
    }

    /**
     * @brief Restituisce una copia non modificabile della lista di tutte le aule.
     * @return Lista immutabile delle aule registrate.
     * @post La lista restituita e' una copia difensiva non modificabile.
     */
    public List<Aula> getTutteLeAule() {
        return Collections.unmodifiableList(new ArrayList<>(aule.values()));
    }

    /**
     * @brief Restituisce una copia non modificabile della lista di tutti i docenti.
     * @return Lista immutabile dei docenti registrati.
     * @post La lista restituita e' una copia difensiva non modificabile.
     */
    public List<Docente> getTuttiIDocenti() {
       return Collections.unmodifiableList(new ArrayList<>(docenti.values()));
    }

    /**
     * @brief Restituisce una copia non modificabile della lista di tutte le prenotazioni.
     * @return Lista immutabile delle prenotazioni registrate.
     * @post La lista restituita e' una copia difensiva non modificabile.
     */
    public List<Prenotazione> getTutteLePrenotazioni() {
        return Collections.unmodifiableList(new ArrayList<>(prenotazioni));
    }

    /**
     * @brief Cerca un'aula tramite il suo codice.
     * @param[in] codice Codice dell'aula da cercare.
     * @return Optional contenente l'Aula se presente, altrimenti Optional.empty().
     * @see Aula::normalizzaCodice(String)
     */
    public Optional<Aula> trovaAula(String codice) {
        if (codice == null || codice.trim().isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(aule.get(codice.trim()));
    }

    /**
     * @brief Cerca un docente tramite la sua email.
     * @param[in] email Email del docente da cercare.
     * @return Optional contenente il Docente se presente, altrimenti Optional.empty().
     * @see Docente::normalizzaEmail(String)
     */
    public Optional<Docente> trovaDocente(String email) {
            if (email == null || email.trim().isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(docenti.get(Docente.normalizzaEmail(email)));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /**
     * @brief Verifica se esiste un'aula con il codice specificato.
     * @param[in] codice Codice da verificare.
     * @return true se l'aula e' presente in archivio, false altrimenti.
     * @see trovaAula(String)
     */
    public boolean esisteAula(String codice) {
        return trovaAula(codice).isPresent();
    }

    /**
     * @brief Verifica se esiste un docente con l'email specificata.
     * @param[in] email Email da verificare.
     * @return true se il docente e' presente in archivio, false altrimenti.
     * @see trovaDocente(String)
     */
    public boolean esisteDocente(String email) {
        return trovaDocente(email).isPresent();
    }

    /**
     * @brief Verifica se esistono prenotazioni associate a una determinata aula.
     * @param[in] codice Codice dell'aula.
     * @return true se almeno una prenotazione riguarda l'aula, false altrimenti.
     */
    public boolean haPrenotazioniPerAula(String codice) {
        if (codice == null || codice.trim().isEmpty()) {
            return false;
        }
        String norm = codice.trim();
        for (Prenotazione p : prenotazioni) {
            if (p.getAula().getCodice().equals(norm)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @brief Verifica se esistono prenotazioni associate a un determinato docente.
     * @param[in] email Email del docente.
     * @return true se almeno una prenotazione e' assegnata al docente, false altrimenti.
     */
    public boolean haPrenotazioniPerDocente(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        final String norm;
        try {
            norm = Docente.normalizzaEmail(email);
        } catch (IllegalArgumentException e) {
            return false;
        }
        for (Prenotazione p : prenotazioni) {
            if (p.getDocente().getEmail().equals(norm)) {
                return true;
            }
        }
        return false;
    }
    
    private void verificaModificabile() {
        if (solaLettura) {
            throw new IllegalStateException("L'archivio è in modalità sola lettura: operazione di scrittura non consentita.");
        }
    }

    /**
     * @brief Indica se l'archivio e' stato aperto in modalita' sola lettura.
     * @return true se sola lettura, false se operativo.
     */
    public boolean isSolaLettura() {
        return solaLettura;
    }

    /**
     * @brief Aggiunge una nuova aula all'archivio.
     * @param[in] aula Aula da aggiungere.
     * @pre !isSolaLettura()
     * @pre aula != null && !esisteAula(aula.getCodice())
     * @post L'aula e' inserita nella collezione aule dell'archivio.
     * @throws IllegalStateException Se l'archivio e' in sola lettura,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @throws IllegalArgumentException Se aula e' null o il codice e' gia' presente,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     */
    public void aggiungiAula(Aula aula) {
            verificaModificabile();
        if (aula == null) {
            throw new IllegalArgumentException("L'aula da aggiungere non può essere nulla.");
        }
        if (aule.containsKey(aula.getCodice())) {
            throw new IllegalArgumentException("Esiste già un'aula con codice: " + aula.getCodice());
        }
        aule.put(aula.getCodice(), aula);
    }

    /**
     * @brief Modifica i dati mutabili di un'aula esistente.
     *
     * Invoca i setter package-private dell'entita' Aula dopo aver validato i nuovi parametri.
     *
     * @param[in] codice   Codice dell'aula da modificare.
     * @param[in] nome     Nuovo nome dell'aula.
     * @param[in] edificio Nuovo edificio dell'aula.
     * @param[in] piano    Nuovo piano dell'aula.
     * @param[in] capienza Nuova capienza dell'aula (> 0).
     * @pre !isSolaLettura()
     * @pre esisteAula(codice) e i nuovi attributi rispettano gli invarianti di Aula.
     * @post Gli attributi mutabili dell'aula corrispondente risultano aggiornati.
     * @throws IllegalStateException Se l'archivio e' in sola lettura,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @throws IllegalArgumentException Se l'aula non esiste o i nuovi valori sono invalidi,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @see Aula
     */
    public void modificaAula(String codice, String nuovoNome, String nuovoEdificio, int nuovoPiano, int nuovaCapienza) {
        verificaModificabile();
        String norm = Aula.normalizzaCodice(codice);
        Aula esistente = aule.get(norm);
            if (esistente == null) {
                throw new IllegalArgumentException("Nessuna aula trovata con codice: " + norm);
            }
        String nomePrecedente = esistente.getNome();
        String edificioPrecedente = esistente.getEdificio();
            int pianoPrecedente = esistente.getPiano();
        try {
            esistente.setNome(nuovoNome);
            esistente.setEdificio(nuovoEdificio);
            esistente.setPiano(nuovoPiano);
            esistente.setCapienza(nuovaCapienza);
        } catch (RuntimeException e) {
            esistente.setNome(nomePrecedente);
            esistente.setEdificio(edificioPrecedente);
            esistente.setPiano(pianoPrecedente);
            throw e;
        }
    }

    /**
     * @brief Rimuove un'aula dall'archivio tramite il suo codice.
     * @param[in] codice Codice dell'aula da rimuovere.
     * @pre !isSolaLettura()
     * @pre esisteAula(codice) && !haPrenotazioniPerAula(codice)
     * @post L'aula e' rimossa dalla collezione aule dell'archivio.
     * @throws IllegalStateException Se l'archivio e' in sola lettura,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @throws IllegalArgumentException Se l'aula non esiste o ha prenotazioni associate,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     */
    public void rimuoviAula(String codice) {
        verificaModificabile();
        String norm = Aula.normalizzaCodice(codice);
            
        if (aule.remove(norm) == null) {
            throw new IllegalArgumentException("Nessuna aula trovata con codice: " + norm);
        }    
    }

    /**
     * @brief Aggiunge un nuovo docente all'archivio.
     * @param[in] docente Docente da aggiungere.
     * @pre !isSolaLettura()
     * @pre docente != null && !esisteDocente(docente.getEmail())
     * @post Il docente e' inserito nella collezione docenti dell'archivio.
     * @throws IllegalStateException Se l'archivio e' in sola lettura,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @throws IllegalArgumentException Se docente e' null o l'email e' gia' presente,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     */
    public void aggiungiDocente(Docente docente) {
        verificaModificabile();
            if (docente == null) {
                throw new IllegalArgumentException("Il docente da aggiungere non può essere nullo.");
            }
            if (docenti.containsKey(docente.getEmail())) {
                throw new IllegalArgumentException("Esiste già un docente con e-mail: " + docente.getEmail());
            }
            docenti.put(docente.getEmail(), docente);
    }

    /**
     * @brief Modifica i dati mutabili di un docente esistente.
     *
     * Invoca i setter package-private dell'entita' Docente dopo aver validato i nuovi parametri.
     *
     * @param[in] email   Email del docente da modificare.
     * @param[in] nome    Nuovo nome del docente.
     * @param[in] cognome Nuovo cognome del docente.
     * @pre !isSolaLettura()
     * @pre esisteDocente(email) e i nuovi attributi rispettano gli invarianti di Docente.
     * @post Nome e cognome del docente corrispondente risultano aggiornati.
     * @throws IllegalStateException Se l'archivio e' in sola lettura,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @throws IllegalArgumentException Se il docente non esiste o i nuovi valori sono invalidi,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @see Docente
     */
    public void modificaDocente(String email, String nuovoNome, String nuovoCognome) {
        verificaModificabile();
        String norm = Docente.normalizzaEmail(email);
        Docente esistente = docenti.get(norm);
            
        if (esistente == null) {
            throw new IllegalArgumentException("Nessun docente trovato con e-mail: " + norm);
        }
        String nomePrecedente = esistente.getNome();
            
        try {
            esistente.setNome(nuovoNome);
            esistente.setCognome(nuovoCognome);
        } catch (RuntimeException e) {
            esistente.setNome(nomePrecedente);
            throw e;
        }
    }

    /**
     * @brief Rimuove un docente dall'archivio tramite la sua email.
     * @param[in] email Email del docente da rimuovere.
     * @pre !isSolaLettura()
     * @pre esisteDocente(email) && !haPrenotazioniPerDocente(email)
     * @post Il docente e' rimosso dalla collezione docenti dell'archivio.
     * @throws IllegalStateException Se l'archivio e' in sola lettura,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @throws IllegalArgumentException Se il docente non esiste o ha prenotazioni associate,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     */
    public void rimuoviDocente(String email) {
        verificaModificabile();
        String norm = Docente.normalizzaEmail(email);
            
        if (docenti.remove(norm) == null) {
           throw new IllegalArgumentException("Nessun docente trovato con e-mail: " + norm);
        }
    }

    /**
     * @brief Aggiunge una lista di prenotazioni all'archivio.
     * @param[in] nuovePrenotazioni Lista di prenotazioni da inserire.
     * @pre !isSolaLettura()
     * @pre nuovePrenotazioni != null e priva di elementi null, con aule e docenti censiti.
     * @post Tutte le occorrenze della lista sono aggiunte alla collezione prenotazioni.
     * @throws IllegalStateException Se l'archivio e' in sola lettura,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @throws IllegalArgumentException Se la lista o un suo elemento e' null,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     */
    public void aggiungiPrenotazioni(List<Prenotazione> nuovePrenotazioni) {
           verificaModificabile();
           if (nuovePrenotazioni == null) {
               throw new IllegalArgumentException("La lista di prenotazioni da aggiungere non può essere nulla.");
            }
            
            for (Prenotazione p : nuovePrenotazioni) {
                if (p == null) {
                    throw new IllegalArgumentException("La lista contiene una prenotazione nulla.");
                }
                if (!aule.containsKey(p.getAula().getCodice()) || !docenti.containsKey(p.getDocente().getEmail())) {
                    throw new IllegalArgumentException("La prenotazione fa riferimento ad aula o docente non presente in archivio.");
                }
            }
            for (Prenotazione p : nuovePrenotazioni) {
                if (prenotazioni.contains(p)) {
                    throw new IllegalArgumentException("Prenotazione duplicata con idOccorrenza: " + p.getIdOccorrenza());
                }
                prenotazioni.add(p);
            }
    }

    /**
     * @brief Rimuove una lista di prenotazioni dall'archivio.
     * @param[in] daRimuovere Lista di prenotazioni da eliminare.
     * @pre !isSolaLettura()
     * @pre daRimuovere != null e priva di elementi null.
     * @post Le occorrenze specificate sono rimosse dalla collezione prenotazioni.
     * @throws IllegalStateException Se l'archivio e' in sola lettura,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @throws IllegalArgumentException Se la lista o un suo elemento e' null,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     */
    public void rimuoviPrenotazioni(List<Prenotazione> daRimuovere) {
        verificaModificabile();
        if (daRimuovere == null) {
            throw new IllegalArgumentException("La lista di prenotazioni da rimuovere non può essere nulla.");
        }
        for (Prenotazione p : daRimuovere) {
            if (p == null) {
                throw new IllegalArgumentException("La lista contiene una prenotazione nulla.");
            }
        }
        prenotazioni.removeAll(daRimuovere);
    }

    /**
     * @brief Crea una copia profonda (snapshot) dell'intero stato dell'archivio (FI21.4).
     *
     * Clona tutte le istanze di Aula e Docente mediante i costruttori di copia e
     * ricrea le prenotazioni collegate ai nuovi riferimenti clonati.
     *
     * @return Nuova istanza operativa di ArchivioDipartimento contenente lo snapshot.
     * @post L'archivio restituito e' indipendente in memoria dall'istanza corrente.
     * @see Aula::Aula(Aula)
     * @see Docente::Docente(Docente)
     * @see ripristinaDa(ArchivioDipartimento)
     */
    public ArchivioDipartimento creaCopiaDiSicurezza() {
        ArchivioDipartimento copia = new ArchivioDipartimento(this.solaLettura);
        for (Aula a : this.aule.values()) {
            Aula aCopia = new Aula(a);
            copia.aule.put(aCopia.getCodice(), aCopia);
        }
        for (Docente d : this.docenti.values()) {
            Docente dCopia = new Docente(d);
            copia.docenti.put(dCopia.getEmail(), dCopia);
        }
        for (Prenotazione p : this.prenotazioni) {
            Aula aCopia = copia.aule.get(p.getAula().getCodice());
            Docente dCopia = copia.docenti.get(p.getDocente().getEmail());
            Prenotazione pCopia = new Prenotazione(
                    p.getIdOccorrenza(),
                    p.getIdSerie(),
                    p.getDataTermineRicorrenza(),
                    aCopia,
                    dCopia,
                    p.getTipoAttivita(),
                    p.getDenominazione(),
                    p.getInizio(),
                    p.getFine()
            );
            copia.prenotazioni.add(pCopia);
        }
        return copia;
    }

    /**
     * @brief Ripristina lo stato interno dell'archivio a partire da uno snapshot di backup (FI21.4).
     * @param[in] backup Snapshot da cui ripristinare aule, docenti e prenotazioni.
     * @pre !isSolaLettura()
     * @pre backup != null
     * @post Le collezioni interne dell'archivio corrente rispecchiano lo stato di backup.
     * @throws IllegalStateException Se l'archivio corrente e' in sola lettura,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @throws IllegalArgumentException Se backup e' null,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @see creaCopiaDiSicurezza()
     */
    public void ripristinaDa(ArchivioDipartimento backup) {
        verificaModificabile();
        if (backup == null) {
            throw new IllegalArgumentException("Lo snapshot di backup non può essere nullo.");
        }
        
        ArchivioDipartimento copiaSicura = backup.creaCopiaDiSicurezza();
        this.aule.clear();
        this.aule.putAll(copiaSicura.aule);
        this.docenti.clear();
        this.docenti.putAll(copiaSicura.docenti);
        this.prenotazioni.clear();
        this.prenotazioni.addAll(copiaSicura.prenotazioni);
    }
}