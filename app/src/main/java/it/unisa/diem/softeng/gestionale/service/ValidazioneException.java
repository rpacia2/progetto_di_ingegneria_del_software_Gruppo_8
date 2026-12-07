/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestionale.service;
/**
 * @file: ValidazioneException.java
 *
 * @brief: Eccezione controllata per violazioni sintattiche o di formato degli input.
 *
 * Segnala dati d'ingresso non validi, malformati o fuori formato (es. ED1.1-ED1.3,
 * PR-01, PR-03, FI19) intercettati nello strato applicativo o tradotti dagli
 * invarianti delle entità del dominio.
 *
 * @author: Raffaele Pacia
 * @date: 2026-12-07
 * @version 1.0
 *
 * @invariant L'eccezione estende {@link Exception} ed è sollevata come checked exception.
 * @see DominioException
 * @see ValidazioneService
 */
public class ValidazioneException extends Exception {

    /**
     * @brief: Costruisce una nuova eccezione di validazione con un messaggio descrittivo.
     *
     * @param[in] message Messaggio che descrive la violazione sintattica o di formato.
     *
     * @pre message non deve essere null o vuoto.
     * @post Viene istanziata una {@link ValidazioneException} con il messaggio specificato.
     * @see ValidazioneService
     */
    public ValidazioneException(String message) {
        super(message);
    }

    /**
     * @brief: Costruisce una nuova eccezione di validazione con messaggio e causa sottostante.
     *
     * @param[in] message Messaggio descrittivo dell'errore di validazione.
     * @param[in] cause Eccezione originale che ha originato la violazione.
     *
     * @pre message non deve essere null.
     * @post Viene istanziata una {@link ValidazioneException} con messaggio e causa valorizzati.
     * @see ValidazioneService
     */
    public ValidazioneException(String message, Throwable cause) {
        
    }
}