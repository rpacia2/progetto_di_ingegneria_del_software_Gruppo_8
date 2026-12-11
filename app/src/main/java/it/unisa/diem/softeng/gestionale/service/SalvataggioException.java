/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestionale.service;

import it.unisa.diem.softeng.gestionale.persistence.ArchivioException;

/**
 * @file SalvataggioException.java
 *
 * @brief Eccezione controllata per il fallimento della persistenza dopo rollback in memoria.
 *
 * Estende DominioException e segnala il fallimento del salvataggio su repository
 * a seguito del ripristino dello stato in memoria tramite snapshot (FI21.4). Incapsula
 * ArchivioException come causa accessibile tramite getCause(),
 * isolando i controller dallo strato di persistenza.
 *
 * @author Raffaele Pacia
 * @date 2026-12-07
 * @version 1.0
 *
 * @invariant getCause() è un'istanza di ArchivioException quando generata
 * da errore di persistenza.
 * @see DominioException
 * @see ArchivioException
 */
public class SalvataggioException extends DominioException {

    /**
     * @brief Costruisce una SalvataggioException incapsulando un'eccezione di archivio.
     *
     * @param[in] message Messaggio che descrive il fallimento del salvataggio e il rollback.
     * @param[in] cause Eccezione ArchivioException sollevata durante la persistenza.
     *
     * @pre message e cause non devono essere null.
     * @post L'istanza contiene il messaggio e conserva cause come causa radice.
     * @see ArchivioException
     * @see AuleService
     * @see DocentiService
     * @see PrenotazioniService
     */
    public SalvataggioException(String message, ArchivioException cause){
        super(message, cause);
    }
}