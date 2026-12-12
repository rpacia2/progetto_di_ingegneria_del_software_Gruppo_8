/**
 * @file DocentiController.java
 * @brief Gestisce i docenti (UC-04–UC-06).
 *
 * Dopo una scrittura riuscita aggiorna la vista e notifica l’esito. Intercetta SalvataggioException prima di DominioException. In caso di rollback mostra l’errore bloccante e invoca aggiorna() per eliminare selezioni e riferimenti precedenti.
 * @author Matteo Taiani
 * @date 07/12/2026
 */

package it.unisa.diem.softeng.gestionale.controller;

import it.unisa.diem.softeng.gestionale.model.Docente;
import it.unisa.diem.softeng.gestionale.service.CriterioDocente;
import it.unisa.diem.softeng.gestionale.service.DocentiService;
import it.unisa.diem.softeng.gestionale.service.DominioException;
import it.unisa.diem.softeng.gestionale.service.SalvataggioException;
import it.unisa.diem.softeng.gestionale.persistence.ArchivioException;
import it.unisa.diem.softeng.gestionale.service.ValidazioneException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;


/**
 * @brief Gestisce i docenti (UC-04–UC-06).
 *
 * Dopo una scrittura riuscita aggiorna la vista e notifica l’esito. Intercetta SalvataggioException prima di DominioException. In caso di rollback mostra l’errore bloccante e invoca aggiorna() per eliminare selezioni e riferimenti precedenti.
 * @invariant Il servizio iniettato resta associato al controller. In sola lettura la consultazione resta disponibile e le azioni di scrittura sono disabilitate.
 * @see MainController
 */
public class DocentiController {

    /**
     * @brief Servizio applicativo fornito dalla ControllerFactory.
     */
    private final DocentiService docentiService;

    /**
     * @brief Callback della finestra principale per gli esiti positivi.
     */
    private Consumer<String> notificaEsito = msg -> {};
    private final ObservableList<Docente> docentiObservable = FXCollections.observableArrayList();
    private boolean modificaAbilitata = true;
    private boolean avvisoVuotoMostrato = false;
    
    
    @FXML private ComboBox<CriterioDocente> cmbCriterio;
    @FXML private TextField txtTestoFiltro;
    @FXML private CheckBox chkSottostringaCognome;
    @FXML private Button btnCerca;
    @FXML private Button btnReset;

    @FXML private TableView<Docente> tblDocenti;
    @FXML private TableColumn<Docente, String> colCognome;
    @FXML private TableColumn<Docente, String> colNome;
    @FXML private TableColumn<Docente, String> colEmail;

    @FXML private TextField txtEmail;
    @FXML private TextField txtNome;
    @FXML private TextField txtCognome;

    @FXML private Button btnInserisci;
    @FXML private Button btnModifica;
    @FXML private Button btnElimina;
    @FXML private Button btnPulisci;

    /**
     * @brief Riceve il servizio della scheda.
     * @param[in] docentiService Servizio della scheda, diverso da null.
     * @pre Il servizio è disponibile.
     * @post Il controller conserva il riferimento ricevuto.
     */
    public DocentiController(DocentiService docentiService) {
        this.docentiService = Objects.requireNonNull(docentiService, "docentiService");
    }
    
    
    /**
     * @brief Configura colonne, selezione e azioni della scheda.
     * @pre FXMLLoader ha iniettato i controlli della vista.
     * @post La selezione delle righe è collegata al form.
     */
    @FXML
    private void initialize() {
         cmbCriterio.setItems(FXCollections.observableArrayList(CriterioDocente.values()));
        cmbCriterio.getSelectionModel().select(CriterioDocente.COGNOME);
        cmbCriterio.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean isCognome = newVal == CriterioDocente.COGNOME;
            chkSottostringaCognome.setDisable(!isCognome);
            if (!isCognome) {
                chkSottostringaCognome.setSelected(false);
            }
        });

        colCognome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCognome()));
        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));

        tblDocenti.setItems(docentiObservable);
        tblDocenti.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtEmail.setText(newSel.getEmail());
                txtNome.setText(newSel.getNome());
                txtCognome.setText(newSel.getCognome());
                txtEmail.setDisable(true);
                aggiornaStatoBottoni(true);
            } else {
                txtEmail.setDisable(!modificaAbilitata);
                aggiornaStatoBottoni(false);
            }
        });

        aggiorna();
        if (docentiObservable.isEmpty() && !avvisoVuotoMostrato) {
            avvisoVuotoMostrato = true;
            mostraAvvisoInformativo("Elenco Docenti", "Nessun docente presente in archivio.");
        }
    }

    /**
     * @brief Ricarica la vista anche dopo un rollback.
     *
     * Al cambio scheda, dopo una scrittura riuscita e dopo SalvataggioException, rilegge i dati e usa clearSelection() sul modello di selezione.
     * @pre Vista inizializzata e chiamata sul thread JavaFX.
     * @post Le liste riflettono i servizi, le selezioni delle TableView sono cancellate e il form torna allo stato iniziale senza riferimenti alle vecchie entità.
     */
    public void aggiorna() {
        List<Docente> ordinati = docentiService.getDocentiOrdinati();
        docentiObservable.setAll(ordinati);
        tblDocenti.getSelectionModel().clearSelection();
        pulisciCampiDettaglio();
        aggiornaStatoBottoni(false);
    }

    /**
     * @brief Regola i controlli di scrittura.
     * @param[in] abilitata true per consentire modifiche valide, false per la sola lettura.
     * @pre Vista inizializzata e chiamata sul thread JavaFX.
     * @post Le azioni di scrittura rispettano la modalità richiesta e la selezione corrente.
     * @see MainController.impostaModalitaSolaLettura(boolean)
     */
    public void setModificaAbilitata(boolean abilitata) {
        this.modificaAbilitata = abilitata;
        boolean selezionato = tblDocenti.getSelectionModel().getSelectedItem() != null;
        txtEmail.setDisable(!abilitata || selezionato);
        txtNome.setDisable(!abilitata);
        txtCognome.setDisable(!abilitata);
        aggiornaStatoBottoni(selezionato);

    }
    
    private void aggiornaStatoBottoni(boolean rigaSelezionata) {
        btnInserisci.setDisable(!modificaAbilitata || rigaSelezionata);
        btnModifica.setDisable(!modificaAbilitata || !rigaSelezionata);
        btnElimina.setDisable(!modificaAbilitata || !rigaSelezionata);
    }
    
    private void pulisciCampiDettaglio() {
        txtEmail.clear();
        txtNome.clear();
        txtCognome.clear();
        txtEmail.setDisable(!modificaAbilitata);
    }

    /**
     * @brief Collega la scheda alla barra degli esiti.
     * @param[in] notifica Destinatario del messaggio di esito.
     * @pre Il callback è diverso da null.
     * @post I successivi esiti positivi possono essere notificati al destinatario registrato.
     * @see MainController.aggiornaEsito(String)
     */
    public void setNotificaEsito(Consumer<String> notifica) {
        this.notificaEsito = Objects.requireNonNull(notifica, "notifica");
    }

    /**
     * @brief Richiede l’inserimento dei dati del form.
     * @pre Vista inizializzata, modifiche abilitate e chiamata sul thread JavaFX.
     * @post Se i dati sono validi e la chiave è univoca, il nuovo elemento appare nella tabella.
     * @throws ArchivioException
     */
    @FXML
    private void onInserisci() throws ArchivioException {
        try {
            docentiService.inserisciDocente(txtEmail.getText(), txtNome.getText(), txtCognome.getText());
            aggiorna();
            notificaEsito.accept("Docente inserito correttamente.");
        } catch (ValidazioneException e) {
            mostraErroreBloccante("Errore di validazione", e.getMessage());
        } catch (SalvataggioException e) {
            mostraErroreBloccante("Errore di salvataggio", e.getMessage());
            aggiorna();
        } catch (DominioException e) {
            mostraErroreBloccante("Operazione non consentita", e.getMessage());
        }

    }

    /**
     * @brief Richiede la modifica della riga selezionata.
     * @pre Vista inizializzata, modifiche abilitate e chiamata sul thread JavaFX. È selezionata una riga.
     * @post In caso di successo i dati sono aggiornati e la chiave (indirizzo e-mail) resta invariata.
     */
    @FXML
    private void onModifica(){
        Docente selezionato = tblDocenti.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            mostraErroreBloccante("Selezione mancante", "Selezionare un docente dall'elenco prima di modificare.");
            return;
        }
        try {
            docentiService.modificaDocente(selezionato.getEmail(), txtNome.getText(), txtCognome.getText());
            aggiorna();
            notificaEsito.accept("Docente modificato correttamente.");
        } catch (ValidazioneException e) {
            mostraErroreBloccante("Errore di validazione", e.getMessage());
        } catch (SalvataggioException e) {
            mostraErroreBloccante("Errore di salvataggio", e.getMessage());
            aggiorna();
        } catch (DominioException e) {
            mostraErroreBloccante("Operazione non consentita", e.getMessage());
        }
    }

    /**
     * @brief Richiede conferma per rimuovere la riga selezionata.
     * @pre Vista inizializzata, modifiche abilitate e chiamata sul thread JavaFX. È selezionata una riga.
     * @post La rimozione avviene solo dopo conferma e in assenza di prenotazioni associate, anche passate.
     */
    @FXML
    private void onElimina() {
        Docente selezionato = tblDocenti.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            mostraErroreBloccante("Selezione mancante", "Selezionare un docente dall'elenco prima di eliminare.");
            return;
        }
        if (!chiediConferma("Conferma eliminazione", "Eliminare definitivamente il docente '" + selezionato.getEmail() + "'?")) {
            return;
        }
        try {
            docentiService.eliminaDocente(selezionato.getEmail());
            aggiorna();
            notificaEsito.accept("Docente eliminato.");
        } catch (ValidazioneException e) {
            mostraErroreBloccante("Errore di validazione", e.getMessage());
        } catch (SalvataggioException e) {
            mostraErroreBloccante("Errore di salvataggio", e.getMessage());
            aggiorna();
        } catch (DominioException e) {
            mostraErroreBloccante("Impossibile eliminare il docente", e.getMessage());
        }
    }

    /**
     * @brief Applica i criteri di ricerca.
     * @pre Vista inizializzata e chiamata sul thread JavaFX.
     * @post La tabella mostra le righe corrispondenti ai filtri validi.
     */
    @FXML
    private void onCerca() {
        try {
            CriterioDocente criterio = cmbCriterio.getValue();
            List<Docente> trovati = docentiService.cercaDocenti(
                    criterio,
                    txtTestoFiltro.getText(),
                    chkSottostringaCognome.isSelected()
            );
            docentiObservable.setAll(trovati);
            tblDocenti.getSelectionModel().clearSelection();
            pulisciCampiDettaglio();
            aggiornaStatoBottoni(false);

            if (trovati.isEmpty()) {
                mostraAvvisoInformativo("Ricerca Docenti", "Nessun docente corrisponde ai criteri impostati.");
                notificaEsito.accept("Trovati 0 docenti.");
            } else {
                notificaEsito.accept("Trovati " + trovati.size() + " docenti.");
            }
        } catch (ValidazioneException e) {
            mostraErroreBloccante("Parametri di ricerca non validi", e.getMessage());
        }
    }

    /**
     * @brief Azzera i filtri di ricerca.
     * @pre Vista inizializzata e chiamata sul thread JavaFX.
     * @post La tabella mostra nuovamente l’elenco completo.
     */
    @FXML
    private void onResetFiltri() {
        cmbCriterio.getSelectionModel().select(CriterioDocente.COGNOME);
        txtTestoFiltro.clear();
        chkSottostringaCognome.setSelected(false);
        aggiorna();
        notificaEsito.accept("Filtri docenti ripristinati.");
    }

    /**
     * @brief Prepara il form per un nuovo inserimento.
     * @pre Vista inizializzata e chiamata sul thread JavaFX.
     * @post La selezione e i campi di dettaglio sono vuoti.
     */
    @FXML
    private void onPulisci() {
        tblDocenti.getSelectionModel().clearSelection();
        pulisciCampiDettaglio();
        aggiornaStatoBottoni(false);
    }

    /**
     * @brief Mostra un errore modale.
     * @param[in] messaggio Testo da visualizzare all’operatore.
     * @pre Vista inizializzata e chiamata sul thread JavaFX. Il messaggio è valorizzato.
     * @post Alla chiusura del dialogo Alert.ERROR il controllo torna al chiamante.
     */
    private void mostraErroreBloccante(String messaggio) {
        mostraErroreBloccante("Errore", messaggio);

    }
    
    private void mostraErroreBloccante(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    /**
     * @brief Richiede una decisione esplicita.
     * @param[in] messaggio Testo da visualizzare all’operatore.
     * @return true solo per una conferma esplicita, false per annullamento o chiusura.
     * @pre Vista inizializzata e chiamata sul thread JavaFX. Il messaggio è valorizzato.
     * @post Alla chiusura del dialogo Alert.CONFIRMATION il controllo torna al chiamante.
     */
    private boolean chiediConferma(String messaggio) {
        return chiediConferma("Conferma", messaggio);
    }
    
    private boolean chiediConferma(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        Optional<ButtonType> scelta = alert.showAndWait();
        return scelta.isPresent() && scelta.get() == ButtonType.OK;
    }
    
    /**
     * @brief Mostra un avviso informativo modale.
     * @param[in] messaggio Testo da visualizzare all’operatore.
     * @pre Vista inizializzata e chiamata sul thread JavaFX. Il messaggio è valorizzato.
     * @post Alla chiusura del dialogo Alert.INFORMATION il controllo torna al chiamante.
     */
    private void mostraAvvisoInformativo(String messaggio) {
        mostraAvvisoInformativo("Informazione", messaggio);
    }
    
    private void mostraAvvisoInformativo(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}
