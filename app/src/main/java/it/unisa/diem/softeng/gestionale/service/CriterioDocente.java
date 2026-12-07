/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestionale.service;

/**
 * @file: CriterioDocente.java
 *
 * @brief: Enumerazione dei criteri di ricerca disponibili per i docenti.
 *
 * Definisce i campi utilizzabili per filtrare i docenti nella ricerca applicativa
 * (FI10): ricerca per cognome o per indirizzo e-mail.
 *
 * @author: Raffaele Pacia
 * @date: 2026-12-07
 * @version 1.0
 *
 * @invariant L'enumerazione contiene esattamente i valori COGNOME ed EMAIL.
 * @see DocentiService#cercaDocenti(CriterioDocente, String, boolean)
 */
public enum CriterioDocente {
    COGNOME,
    EMAIL
}