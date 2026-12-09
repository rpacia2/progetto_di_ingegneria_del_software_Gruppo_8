/**
 * @file MainController.java
 * @brief Coordina le tre schede e la barra di stato.
 *
 * FXMLLoader inietta i controller delle viste incluse in main.fxml. I sotto-controller notificano gli esiti tramite un Consumer.
 * @author Matteo Taiani
 * @date 07/12/2026
 */

package it.unisa.diem.softeng.gestionale.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * @brief Coordina le tre schede e la barra di stato.
 *
 * FXMLLoader inietta i controller delle viste incluse in main.fxml. I sotto-controller notificano gli esiti tramite un Consumer.
 * @invariant Le etichette di stato ed esito appartengono alla finestra principale.
 * @see AuleController
 */
public class MainController {

    /**
     * @brief Indicatore dello stato operativo dell’archivio.
     */
    @FXML
    private Label lblStatoArchivio;

    /**
     * @brief Messaggio di esito condiviso dalle schede.
     */
    @FXML
    private Label lblEsito;

    /**
     * @brief Controller della vista inclusa aule.fxml.
     */
    @FXML
    private AuleController auleController;

    /**
     * @brief Controller della vista inclusa docenti.fxml.
     */
    @FXML
    private DocentiController docentiController;

    /**
     * @brief Controller della vista inclusa prenotazioni.fxml.
     */
    @FXML
    private PrenotazioniController prenotazioniController;

    /**
     * @brief Collega gli esiti e configura il cambio scheda.
     * @pre FXMLLoader ha iniettato le etichette e i tre controller inclusi.
     * @post Ogni scheda notifica gli esiti ad aggiornaEsito(). Al cambio scheda viene aggiornato il controller attivo.
     */
    @FXML
    private void initialize() {
        auleController.setNotificaEsito(this::aggiornaEsito);
        docentiController.setNotificaEsito(this::aggiornaEsito);
        prenotazioniController.setNotificaEsito(this::aggiornaEsito);
    }

    /**
     * @brief Propaga la modalità operativa alle schede.
     * @param[in] bloccato true per impedire le scritture, false per abilitare la modalità operativa.
     * @pre Vista inizializzata e chiamata sul thread JavaFX.
     * @post Lo stato viene visualizzato e i tre controller ricevono setModificaAbilitata(!bloccato).
     */
    public void impostaModalitaSolaLettura(boolean bloccato) {
    }

    /**
     * @brief Mostra nella barra inferiore l’esito ricevuto.
     * @param[in] messaggio Testo dell’esito da mostrare.
     * @pre Vista inizializzata e chiamata sul thread JavaFX.
     * @post lblEsito contiene il messaggio ricevuto.
     */
    public void aggiornaEsito(String messaggio) {
        lblEsito.setText(messaggio);
    }
}
