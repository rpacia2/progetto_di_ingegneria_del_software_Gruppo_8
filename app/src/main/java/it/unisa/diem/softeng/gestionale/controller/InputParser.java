/**
 * @file InputParser.java
 * @brief Converte i dati inseriti nei form JavaFX.
 *
 * I metodi statici segnalano gli errori con ValidazioneException e identificano il campo che richiede una correzione.
 * @author Matteo Taiani
 * @date 07/12/2026
 */

package it.unisa.diem.softeng.gestionale.controller;

import it.unisa.diem.softeng.gestionale.service.ValidazioneException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;


/**
 * @brief Converte i dati inseriti nei form JavaFX.
 *
 * I metodi statici segnalano gli errori con ValidazioneException e identificano il campo che richiede una correzione.
 * @invariant La classe è priva di stato e non modifica i dati ricevuti.
 * @see PrenotazioniController
 */
public final class InputParser {
    private static final DateTimeFormatter ORA_FMT = DateTimeFormatter.ofPattern("HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);


    /**
     * @brief Impedisce la costruzione della classe di utilità.
     */
    private InputParser() {
    }

    /**
     * @brief Converte un campo intero obbligatorio.
     * @param[in] testo Contenuto del campo da convertire.
     * @param[in] nomeCampo Etichetta da includere nel messaggio di errore.
     * @return Valore intero rappresentato dal testo.
     * @throws ValidazioneException Per campo mancante, vuoto, non intero o fuori dal dominio di int.
     * @pre nomeCampo identifica il campo nella vista.
     * @post In caso di successo il risultato segue il contratto di restituzione.
     */
    public static int parseIntero(String testo, String nomeCampo) throws ValidazioneException {
        if (testo == null || testo.trim().isEmpty()) {
            throw new ValidazioneException("Il campo '" + nomeCampo + "' è obbligatorio.");
        }
        try {
            return Integer.parseInt(testo.trim());
        } catch (NumberFormatException e) {
            throw new ValidazioneException("Il campo '" + nomeCampo + "' deve essere un numero intero valido.", e);
        }

    }

    /**
     * @brief Converte un campo intero facoltativo.
     * @param[in] testo Contenuto del campo da convertire.
     * @param[in] nomeCampo Etichetta da includere nel messaggio di errore.
     * @return null se il campo è assente o vuoto dopo trim, altrimenti il valore intero.
     * @throws ValidazioneException Per testo presente non intero o fuori dal dominio di int.
     * @pre nomeCampo identifica il campo nella vista.
     * @post In caso di successo il risultato segue il contratto di restituzione.
     */
    public static Integer parseInteroOpzionale(String testo, String nomeCampo) throws ValidazioneException {
         if (testo == null || testo.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(testo.trim());
        } catch (NumberFormatException e) {
            throw new ValidazioneException("Il campo '" + nomeCampo + "' deve essere un numero intero valido.", e);
        }

    }

    /**
     * @brief Converte un orario nel formato HH:mm.
     * @param[in] testo Contenuto del campo da convertire.
     * @param[in] nomeCampo Etichetta da includere nel messaggio di errore.
     * @return Orario locale corrispondente al testo.
     * @throws ValidazioneException Per testo assente o non conforme a un orario valido tra 00:00 e 23:59.
     * @pre nomeCampo identifica il campo nella vista.
     * @post In caso di successo il risultato segue il contratto di restituzione.
     */
    public static LocalTime parseOra(String testo, String nomeCampo) throws ValidazioneException {
        if (testo == null || testo.trim().isEmpty()) {
            throw new ValidazioneException("Il campo '" + nomeCampo + "' è obbligatorio (formato HH:mm).");
        }
        try {
            return LocalTime.parse(testo.trim(), ORA_FMT);
        } catch (DateTimeParseException e) {
            throw new ValidazioneException("Formato orario non valido per '" + nomeCampo + "'. Utilizzare HH:mm (es. 09:30).", e);
        }

    }

    /**
     * @brief Combina data e ora locali.
     * @param[in] data Data selezionata.
     * @param[in] ora Ora locale selezionata o convertita.
     * @param[in] nomeCampo Etichetta da includere nel messaggio di errore.
     * @return Istante locale composto dalla data e dall’ora fornite.
     * @throws ValidazioneException Se manca la data o l’ora.
     * @pre nomeCampo identifica il campo nella vista.
     * @post In caso di successo il risultato segue il contratto di restituzione.
     */
    public static LocalDateTime componi(LocalDate data, LocalTime ora, String nomeCampo) throws ValidazioneException {
         if (data == null) {
            throw new ValidazioneException("La data per '" + nomeCampo + "' è obbligatoria.");
        }
        if (ora == null) {
            throw new ValidazioneException("L'orario per '" + nomeCampo + "' è obbligatorio.");
        }
        return LocalDateTime.of(data, ora);
    }
}
