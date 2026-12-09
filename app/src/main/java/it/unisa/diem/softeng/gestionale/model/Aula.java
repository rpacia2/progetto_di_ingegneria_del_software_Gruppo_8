/**
 * @file Aula.java
 * @brief Definizione della classe di dominio Aula.
 *
 * Modella un'aula del dipartimento universitario applicando il principio di
 * Always-Valid Domain Model (ED1.1). Il codice identificativo e' immutabile e
 * case-sensitive (PR-01, Q1), mentre gli altri attributi sono mutabili solo
 * tramite metodi package-private invocati da ArchivioDipartimento.
 *
 * @author Luigi Russo
 * @date 07/12/2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gestionale.model;

import java.util.Objects;

/**
 * @brief Entita' di dominio che rappresenta un'aula del dipartimento (ED1.1).
 *
 * @invariant codice != null && !codice.trim().isEmpty() (immutabile, case-sensitive)
 * @invariant nome != null && !nome.trim().isEmpty()
 * @invariant edificio != null && !edificio.trim().isEmpty()
 * @invariant capienza > 0
 * @see ArchivioDipartimento
 * @see Prenotazione
 */
public class Aula {

    private final String codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;

    /**
     * @brief Normalizza il codice identificativo dell'aula preservando il case originale (PR-01).
     *
     * Rimuove gli spazi iniziali e finali tramite trim() e verifica che la stringa
     * risultante non sia vuota.
     *
     * @param[in] codice Codice grezzo da normalizzare.
     * @return Codice normalizzato con trim() e case originale preservato.
     * @pre codice != null && !codice.trim().isEmpty()
     * @post Il valore restituito e' privo di spazi iniziali/finali e non vuoto.
     * @throws IllegalArgumentException Se codice e' null o vuoto dopo il trim(),
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     */
    
    public static String normalizzaCodice(String codice) {
        if (codice == null) {
            throw new IllegalArgumentException("Il codice aula non può essere nullo.");
        }
        String norm = codice.trim();
        if (norm.isEmpty()) {
            throw new IllegalArgumentException("Il codice aula non può essere vuoto.");
        }
        return norm;
    }

    /**
     * @brief Costruttore principale di Aula (ED1.1).
     *
     * Inizializza una nuova istanza valida di Aula normalizzando i campi testuali
     * e verificando tutti gli invarianti di dominio.
     *
     * @param[in] codice   Codice identificativo univoco (non null, non vuoto, case-sensitive).
     * @param[in] nome     Denominazione dell'aula (non null, non vuoto).
     * @param[in] edificio Edificio in cui e' ubicata l'aula (non null, non vuoto).
     * @param[in] piano    Piano dell'edificio.
     * @param[in] capienza Capienza massima dell'aula (deve essere > 0).
     * @pre codice != null && !codice.trim().isEmpty()
     * @pre nome != null && !nome.trim().isEmpty()
     * @pre edificio != null && !edificio.trim().isEmpty()
     * @pre capienza > 0
     * @post Viene creata un'istanza di Aula coerente con tutti gli invarianti di classe.
     * @throws IllegalArgumentException Se uno dei parametri viola gli invarianti di dominio,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @see normalizzaCodice(String)
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        this.codice = normalizzaCodice(codice);
        setNome(nome);
        setEdificio(edificio);
        setPiano(piano);
        setCapienza(capienza);
    }

    /**
     * @brief Costruttore di copia per deep copy.
     *
     * Crea una nuova istanza di Aula copiando lo stato dell'oggetto sorgente.
     *
     * @param[in] altra Istanza di Aula da clonare.
     * @pre altra != null
     * @post La nuova istanza ha stato identico ad altra ma riferimento distinto in memoria.
     * @throws IllegalArgumentException Se altra e' null,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @see ArchivioDipartimento::creaCopiaDiSicurezza()
     */
    public Aula(Aula altra) {
        if (altra == null) {
            throw new IllegalArgumentException("L'aula da copiare non può essere nulla.");
        }
        this.codice = altra.codice;
        this.nome = altra.nome;
        this.edificio = altra.edificio;
        this.piano = altra.piano;
        this.capienza = altra.capienza;
    }

    /**
     * @brief Restituisce il codice identificativo immutabile dell'aula (Q1).
     * @return Il codice normalizzato dell'aula.
     * @post Il valore restituito non e' mai null ne' vuoto.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Il nome dell'aula.
     * @post Il valore restituito non e' mai null ne' vuoto.
     */
    public String getNome(){
        return nome;
    }

    /**
     * @brief Restituisce l'edificio dell'aula.
     * @return L'edificio in cui e' situata l'aula.
     * @post Il valore restituito non e' mai null ne' vuoto.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano dell'aula.
     * @return Il numero del piano.
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza dell'aula.
     * @return La capienza dell'aula.
     * @post Il valore restituito e' strettamente maggiore di 0.
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Imposta il nome dell'aula (visibilita' package-private).
     *
     * Invocabile esclusivamente da ArchivioDipartimento::modificaAula per garantire
     * il controllo centralizzato delle mutazioni.
     *
     * @param[in] nome Nuovo nome dell'aula.
     * @pre nome != null && !nome.trim().isEmpty()
     * @post this.nome e' aggiornato con nome.trim().
     * @throws IllegalArgumentException Se nome e' null o vuoto dopo il trim(),
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @see ArchivioDipartimento::modificaAula(String, String, String, int, int)
     */
    void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome dell'aula non può essere nullo o vuoto.");
        }
        this.nome = nome.trim();
    }

    /**
     * @brief Imposta l'edificio dell'aula (visibilita' package-private).
     *
     * Invocabile esclusivamente da ArchivioDipartimento::modificaAula.
     *
     * @param[in] edificio Nuovo edificio dell'aula.
     * @pre edificio != null && !edificio.trim().isEmpty()
     * @post this.edificio e' aggiornato con edificio.trim().
     * @throws IllegalArgumentException Se edificio e' null o vuoto dopo il trim(),
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @see ArchivioDipartimento::modificaAula(String, String, String, int, int)
     */
    void setEdificio(String edificio) {
        if (edificio == null || edificio.trim().isEmpty()) {
            throw new IllegalArgumentException("L'edificio dell'aula non può essere nullo o vuoto.");
        }
        this.edificio = edificio.trim();
    }

    /**
     * @brief Imposta il piano dell'aula (visibilita' package-private).
     *
     * Invocabile esclusivamente da ArchivioDipartimento::modificaAula.
     *
     * @param[in] piano Nuovo piano dell'aula.
     * @post this.piano == piano
     * @see ArchivioDipartimento::modificaAula(String, String, String, int, int)
     */ 
    void setPiano(int piano) {
        this.piano=piano;
    }

    /**
     * @brief Imposta la capienza dell'aula (visibilita' package-private).
     *
     * Invocabile esclusivamente da ArchivioDipartimento::modificaAula.
     *
     * @param[in] capienza Nuova capienza dell'aula.
     * @pre capienza > 0
     * @post this.capienza == capienza
     * @throws IllegalArgumentException Se capienza <= 0,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @see ArchivioDipartimento::modificaAula(String, String, String, int, int)
     */
    void setCapienza(int capienza) {
        if (capienza <= 0) {
            throw new IllegalArgumentException("La capienza dell'aula deve essere maggiore di zero.");
        }
        this.capienza = capienza;
    }

    /**
     * @brief Confronta due aule esclusivamente in base al codice case-sensitive (PR-01).
     * @param[in] o Oggetto da confrontare con l'istanza corrente.
     * @return true se o e' un'istanza di Aula con identico codice, false altrimenti.
     * @see hashCode()
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Aula)) return false;
        Aula aula = (Aula) o;
        return Objects.equals(codice, aula.codice);
    }

    /**
     * @brief Calcola l'hashCode esclusivamente sul codice case-sensitive (PR-01).
     * @return Valore hash calcolato sull'attributo codice.
     * @see equals(Object)
     */
    @Override
    public int hashCode() {
        return Objects.hash(codice);
    }
    
    /**
    * @brief Restituisce una stringa contenente nome e codice dell'aula.
    * return Stringa creata tramite concatenzaione di nome e codice
    * @see getNome()
    * @see getCodice()
    */
    public String toString() {
        return codice + " - " + nome;
    }
}