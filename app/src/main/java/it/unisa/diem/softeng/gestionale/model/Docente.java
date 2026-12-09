/**
 * @file Docente.java
 * @brief Definizione della classe di dominio Docente.
 *
 * Modella un docente del dipartimento universitario secondo il principio di
 * Always-Valid Domain Model (ED1.2). L'indirizzo email costituisce la chiave
 * naturale immutabile normalizzata in minuscolo (PR-01, Q1).
 *
 * @author Luigi Russo
 * @date 07/12/2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gestionale.model;

import java.util.Locale;
import java.util.Objects;

/**
 * @brief Entita' di dominio che rappresenta un docente del dipartimento (ED1.2).
 *
 * @invariant email != null && sintatticamente valida secondo PR-01 (immutabile, minuscola)
 * @invariant nome != null && !nome.trim().isEmpty()
 * @invariant cognome != null && !cognome.trim().isEmpty()
 * @see ArchivioDipartimento
 * @see Prenotazione
 */
public class Docente {

    private final String email;
    private String nome;
    private String cognome;

    /**
     * @brief Normalizza e valida sintatticamente l'indirizzo email (PR-01).
     *
     * Applica trim().toLowerCase(Locale.ROOT) e verifica presenza di una sola '@',
     * parte locale non vuota, assenza di spazi e dominio con almeno un punto.
     *
     * @param[in] email Indirizzo email grezzo da validare e normalizzare.
     * @return Email normalizzata in minuscolo e priva di spazi esterni.
     * @pre email != null && rispetta la sintassi email prevista da PR-01.
     * @post L'email restituita e' in minuscolo, priva di spazi e sintatticamente valida.
     * @throws IllegalArgumentException Se l'email e' null o sintatticamente non valida,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     */
    public static String normalizzaEmail(String email) {
         if (email == null) {
            throw new IllegalArgumentException("L'indirizzo e-mail non può essere nullo.");
        }
        String norm = email.trim().toLowerCase(Locale.ROOT);
        if (norm.isEmpty()) {
            throw new IllegalArgumentException("L'indirizzo e-mail non può essere vuoto.");
        }
        for (int i = 0; i < norm.length(); i++) {
            if (Character.isWhitespace(norm.charAt(i))) {
                throw new IllegalArgumentException("L'indirizzo e-mail non può contenere spazi.");
            }
        }
        int atIndex = norm.indexOf('@');
        if (atIndex <= 0 || atIndex != norm.lastIndexOf('@') || atIndex == norm.length() - 1) {
            throw new IllegalArgumentException("Formato e-mail non valido: sintassi '@' errata.");
        }
        String dominio = norm.substring(atIndex + 1);
        if (!dominio.contains(".") || dominio.startsWith(".") || dominio.endsWith(".") || dominio.contains("..")) {
            throw new IllegalArgumentException("Formato e-mail non valido: dominio non valido.");
        }
        return norm;
    }

    /**
     * @brief Costruttore principale di Docente (ED1.2).
     *
     * Costruisce un docente garantendo validazione dell'email e normalizzazione
     * di nome e cognome.
     *
     * @param[in] email   Indirizzo email univoco del docente.
     * @param[in] nome    Nome del docente (non null, non vuoto).
     * @param[in] cognome Cognome del docente (non null, non vuoto).
     * @pre email != null && sintatticamente valida
     * @pre nome != null && !nome.trim().isEmpty()
     * @pre cognome != null && !cognome.trim().isEmpty()
     * @post Viene creata un'istanza di Docente conforme a tutti gli invarianti di dominio.
     * @throws IllegalArgumentException Se uno dei parametri viola gli invarianti di dominio,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @see normalizzaEmail(String)
     */
    public Docente(String email, String nome, String cognome) {
        this.email = normalizzaEmail(email);
        setNome(nome);
        setCognome(cognome);
    }

    /**
     * @brief Costruttore di copia per deep copy.
     *
     * Crea una nuova istanza di Docente clonando gli attributi dell'istanza sorgente.
     *
     * @param[in] altro Istanza di Docente da clonare.
     * @pre altro != null
     * @post La nuova istanza ha stato identico ad altro ma riferimento distinto in memoria.
     * @throws IllegalArgumentException Se altro e' null,
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @see ArchivioDipartimento::creaCopiaDiSicurezza()
     */
    public Docente(Docente altro) {
        if (altro == null) {
            throw new IllegalArgumentException("Il docente da copiare non può essere nullo.");
        }
        this.email = altro.email;
        this.nome = altro.nome;
        this.cognome = altro.cognome;
    }

    /**
     * @brief Restituisce l'email normalizzata immutabile del docente (Q1).
     * @return L'indirizzo email normalizzato.
     * @post Il valore restituito non e' mai null ed e' in minuscolo.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Restituisce il nome del docente.
     * @return Il nome del docente.
     * @post Il valore restituito non e' mai null ne' vuoto.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce il cognome del docente.
     * @return Il cognome del docente.
     * @post Il valore restituito non e' mai null ne' vuoto.
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Imposta il nome del docente (visibilita' package-private).
     *
     * Invocabile esclusivamente da ArchivioDipartimento::modificaDocente.
     *
     * @param[in] nome Nuovo nome del docente.
     * @pre nome != null && !nome.trim().isEmpty()
     * @post this.nome e' aggiornato con nome.trim().
     * @throws IllegalArgumentException Se nome e' null o vuoto dopo il trim(),
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @see ArchivioDipartimento::modificaDocente(String, String, String)
     */
    void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome del docente non può essere nullo o vuoto.");
        }
        this.nome = nome.trim();
    }

    /**
     * @brief Imposta il cognome del docente (visibilita' package-private).
     *
     * Invocabile esclusivamente da ArchivioDipartimento::modificaDocente.
     *
     * @param[in] cognome Nuovo cognome del docente.
     * @pre cognome != null && !cognome.trim().isEmpty()
     * @post this.cognome e' aggiornato con cognome.trim().
     * @throws IllegalArgumentException Se cognome e' null o vuoto dopo il trim(),
     * non e' necessario dichiarare l'eccezione nella firma poiche' e' non controllata.
     * @see ArchivioDipartimento::modificaDocente(String, String, String)
     */
    void setCognome(String cognome) {
        if (cognome == null || cognome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il cognome del docente non può essere nullo o vuoto.");
        }
        this.cognome = cognome.trim();
    }

    /**
     * @brief Confronta due docenti esclusivamente in base all'email normalizzata.
     * @param[in] o Oggetto da confrontare con l'istanza corrente.
     * @return true se o e' un'istanza di Docente con la stessa email normalizzata, false altrimenti.
     * @see hashCode()
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Docente)) return false;
        Docente docente = (Docente) o;
        return Objects.equals(email, docente.email);
    }

    /**
     * @brief Calcola l'hashCode esclusivamente sull'email normalizzata.
     * @return Valore hash calcolato sull'attributo email.
     * @see equals(Object)
     */
    @Override
    public int hashCode() {
        return Objects.hash(email);
    }
    /**
    @brief Restituisce una stringa contenente nome, cognome e email del docente.
    * return Stringa creata tramite concatenazione di email, nome e cognome
    * @see getNome()
    * @see getEmail()
    * @see getCognome()
    */
    @Override
    public String toString() {
        return email + " (" + cognome + " " + nome + ")";
    }
}