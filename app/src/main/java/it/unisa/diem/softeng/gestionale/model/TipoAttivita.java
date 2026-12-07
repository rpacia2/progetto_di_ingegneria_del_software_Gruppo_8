/**
 * @file TipoAttivita.java
 * @brief Definizione dell'enumerazione per le tipologie di attivita' prenotabili.
 *
 * Rappresenta le categorie ammesse per una prenotazione universitaria (ED1.3, PR-02),
 * garantendo per costruzione che la tipologia sia sempre valorizzata e serializzabile
 * tramite il nome esatto della costante.
 *
 * @author Luigi Russo
 * @date 07/12/2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gestionale.model;

/**
 * @brief Tipologia dell'attivita' associata a una prenotazione (ED1.3, PR-02).
 *
 * @invariant Ogni istanza corrisponde esclusivamente a una delle costanti definite:
 * LEZIONE, ESAME, SEMINARIO, ALTRA.
 * @see Prenotazione
 */
public enum TipoAttivita {
    LEZIONE,
    ESAME,
    SEMINARIO,
    ALTRA
}