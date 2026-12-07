/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestionale.service;

/**
 * @file: DominioException.java
 *
 * @brief: Eccezione controllata per violazioni delle regole di business del dominio.
 *
 * Segnala anomalie semantiche e di stato quali duplicati, riferimenti inesistenti,
 * blocco di eliminazione per vincoli referenziali (FI3, FI8), tentativi di scrittura
 * in modalità sola lettura (FI21.3) e conflitti di prenotazione (FI15-FI17) con
 * indicazione della risorsa e dell'intervallo coinvolto.
 *
 * @author: Raffaele Pacia
 * @date: 2026-12-07
 * @version 1.0
 *
 * @invariant Estende {@link Exception} ed è una eccezione controllata del layer service.
 * @see SalvataggioException
 * @see PianificatoreSerieEConflitti
 */
public class DominioException extends Exception {

    /**
     * @brief: Costruisce una nuova eccezione di dominio con messaggio descrittivo.
     *
     * @param[in] message Descrizione della regola di business violata.
     *
     * @pre message non deve essere null o vuoto.
     * @post Viene creata una {@link DominioException} con il messaggio indicato.
     * @see AuleService
     * @see DocentiService
     * @see PrenotazioniService
     */
    public DominioException(String message) {
        super(message);
    }

    /**
     * @brief: Costruisce una nuova eccezione di dominio con messaggio e causa.
     *
     * @param[in] message Descrizione della regola di business violata.
     * @param[in] cause Eccezione sottostante che ha determinato l'errore.
     *
     * @pre message non deve essere null.
     * @post Viene creata una {@link DominioException} con messaggio e causa collegati.
     * @see SalvataggioException
     */
    public DominioException(String message, Throwable cause) {
        super(message, cause);
    }
}