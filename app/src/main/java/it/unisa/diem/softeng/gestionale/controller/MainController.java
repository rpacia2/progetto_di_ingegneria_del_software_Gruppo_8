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
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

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
    private AuleController auleViewController;

    /**
     * @brief Controller della vista inclusa docenti.fxml.
     */
    @FXML
    private DocentiController docentiViewController;

    /**
     * @brief Controller della vista inclusa prenotazioni.fxml.
     */
    @FXML
    private PrenotazioniController prenotazioniViewController;
    
    @FXML
    private TabPane tabPane;
    @FXML
    private Tab tabAule;
    @FXML
    private Tab tabDocenti;
    @FXML
    private Tab tabPrenotazioni;
    /**
     * @brief Collega gli esiti e configura il cambio scheda.
     * @pre FXMLLoader ha iniettato le etichette e i tre controller inclusi.
     * @post Ogni scheda notifica gli esiti ad aggiornaEsito(). Al cambio scheda viene aggiornato il controller attivo.
     */
    @FXML
    private void initialize() {
          if (lblStatoArchivio != null) {
            lblStatoArchivio.setText("Stato archivio: Operativo (Lettura/Scrittura)");
        }
        if (lblEsito != null) {
            lblEsito.setText("Esito: Pronto.");
        }

        if (auleViewController != null) {
            auleViewController.setNotificaEsito(this::aggiornaEsito);
        }
        if (docentiViewController != null) {
            docentiViewController.setNotificaEsito(this::aggiornaEsito);
        }
        if (prenotazioniViewController != null) {
            prenotazioniViewController.setNotificaEsito(this::aggiornaEsito);
        }

        if (tabPane != null) {
            tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
                if (newTab == tabAule && auleViewController != null) {
                    auleViewController.aggiorna();
                } else if (newTab == tabDocenti && docentiViewController != null) {
                    docentiViewController.aggiorna();
                } else if (newTab == tabPrenotazioni && prenotazioniViewController != null) {
                    prenotazioniViewController.aggiorna();
                }
            });
        }

    }

    /**
     * @brief Propaga la modalità operativa alle schede.
     * @param[in] bloccato true per impedire le scritture, false per abilitare la modalità operativa.
     * @pre Vista inizializzata e chiamata sul thread JavaFX.
     * @post Lo stato viene visualizzato e i tre controller ricevono setModificaAbilitata(!bloccato).
     */
    public void impostaModalitaSolaLettura(boolean solaLettura) {
         if (lblStatoArchivio != null) {
            if (solaLettura) {
                lblStatoArchivio.setText("Stato archivio: Modalità Sola Lettura");
            } else {
                lblStatoArchivio.setText("Stato archivio: Operativo (Lettura/Scrittura)");
            }
        }
        if (auleViewController != null) {
            auleViewController.setModificaAbilitata(!solaLettura);
        }
        if (docentiViewController != null) {
            docentiViewController.setModificaAbilitata(!solaLettura);
        }
        if (prenotazioniViewController != null) {
            prenotazioniViewController.setModificaAbilitata(!solaLettura);
        }
    }

    /**
     * @brief Mostra nella barra inferiore l’esito ricevuto.
     * @param[in] messaggio Testo dell’esito da mostrare.
     * @pre Vista inizializzata e chiamata sul thread JavaFX.
     * @post lblEsito contiene il messaggio ricevuto.
     */
    public void aggiornaEsito(String messaggio) {
         if (lblEsito != null) {
            lblEsito.setText("Esito: " + (messaggio != null ? messaggio : ""));
        }
    }
}
