/**
 * @file AuleController.java
 * @brief Gestisce le aule (UC-01–UC-03).
 *
 * Dopo una scrittura riuscita aggiorna la vista e notifica l’esito. Intercetta SalvataggioException prima di DominioException. In caso di rollback mostra l’errore bloccante e invoca aggiorna() per eliminare selezioni e riferimenti precedenti.
 * @author Matteo Taiani
 * @date 07/12/2026
 */

package it.unisa.diem.softeng.gestionale.controller;

import it.unisa.diem.softeng.gestionale.model.Aula;
import it.unisa.diem.softeng.gestionale.service.AuleService;
import it.unisa.diem.softeng.gestionale.service.DominioException;
import it.unisa.diem.softeng.gestionale.service.SalvataggioException;
import it.unisa.diem.softeng.gestionale.service.ValidazioneException;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * @brief Gestisce le aule (UC-01–UC-03).
 *
 * Dopo una scrittura riuscita aggiorna la vista e notifica l’esito. Intercetta SalvataggioException prima di DominioException. In caso di rollback mostra l’errore bloccante e invoca aggiorna() per eliminare selezioni e riferimenti precedenti.
 * @invariant Il servizio iniettato resta associato al controller. In sola lettura la consultazione resta disponibile e le azioni di scrittura sono disabilitate.
 * @see MainController
 */
public class AuleController {
    private final ObservableList<Aula> auleObservable = FXCollections.observableArrayList();

    /**
     * @brief Servizio applicativo fornito dalla ControllerFactory.
     */
    private final AuleService auleService;

    /**
     * @brief Callback della finestra principale per gli esiti positivi.
     */
    private Consumer<String> notificaEsito = msg -> {};
    
    private boolean modificaAbilitata = true;
    private boolean avvisoVuotoMostrato = false;

    @FXML private TextField txtFiltroCodice;
    @FXML private TextField txtFiltroNome;
    @FXML private CheckBox chkSottostringaNome;
    @FXML private TextField txtFiltroCapienzaMin;
    @FXML private Button btnCerca;
    @FXML private Button btnReset;

    @FXML private TableView<Aula> tblAule;
    @FXML private TableColumn<Aula, String> colCodice;
    @FXML private TableColumn<Aula, String> colNome;
    @FXML private TableColumn<Aula, String> colEdificio;
    @FXML private TableColumn<Aula, Number> colPiano;
    @FXML private TableColumn<Aula, Number> colCapienza;

    @FXML private TextField txtCodice;
    @FXML private TextField txtNome;
    @FXML private TextField txtEdificio;
    @FXML private TextField txtPiano;
    @FXML private TextField txtCapienza;

    @FXML private Button btnInserisci;
    @FXML private Button btnModifica;
    @FXML private Button btnElimina;
    @FXML private Button btnPulisci;


    /**
     * @brief Riceve il servizio della scheda.
     * @param[in] auleService Servizio della scheda, diverso da null.
     * @pre Il servizio è disponibile.
     * @post Il controller conserva il riferimento ricevuto.
     */
    public AuleController(AuleService auleService) {
        this.auleService = Objects.requireNonNull(auleService, "auleService");
    }

    /**
     * @brief Configura colonne, selezione e azioni della scheda.
     * @pre FXMLLoader ha iniettato i controlli della vista.
     * @post La selezione delle righe è collegata al form.
     */
 

    @FXML
    private void initialize() {
        colCodice.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodice()));
        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colEdificio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEdificio()));
        colPiano.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getPiano()));
        colCapienza.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCapienza()));

        tblAule.setItems(auleObservable);
        tblAule.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtCodice.setText(newSel.getCodice());
                txtNome.setText(newSel.getNome());
                txtEdificio.setText(newSel.getEdificio());
                txtPiano.setText(String.valueOf(newSel.getPiano()));
                txtCapienza.setText(String.valueOf(newSel.getCapienza()));
                txtCodice.setDisable(true);
                aggiornaStatoBottoni(true);
            } else {
                txtCodice.setDisable(!modificaAbilitata);
                aggiornaStatoBottoni(false);
            }
        });

        aggiorna();
        if (auleObservable.isEmpty() && !avvisoVuotoMostrato) {
            avvisoVuotoMostrato = true;
            mostraAvvisoInformativo("Elenco Aule", "Nessuna aula presente in archivio.");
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
        List<Aula> tutte = auleService.getTutteLeAule();
        auleObservable.setAll(tutte);
        tblAule.getSelectionModel().clearSelection();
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
        boolean selezionata = tblAule.getSelectionModel().getSelectedItem() != null;
        txtCodice.setDisable(!abilitata || selezionata);
        txtNome.setDisable(!abilitata);
        txtEdificio.setDisable(!abilitata);
        txtPiano.setDisable(!abilitata);
        txtCapienza.setDisable(!abilitata);
        aggiornaStatoBottoni(selezionata);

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
    
    private void aggiornaStatoBottoni(boolean rigaSelezionata) {
        btnInserisci.setDisable(!modificaAbilitata || rigaSelezionata);
        btnModifica.setDisable(!modificaAbilitata || !rigaSelezionata);
        btnElimina.setDisable(!modificaAbilitata || !rigaSelezionata);
    }
    
     private void pulisciCampiDettaglio() {
        txtCodice.clear();
        txtNome.clear();
        txtEdificio.clear();
        txtPiano.clear();
        txtCapienza.clear();
        txtCodice.setDisable(!modificaAbilitata);
    }
    
     /**
     * @brief Richiede l’inserimento dei dati del form.
     * @pre Vista inizializzata, modifiche abilitate e chiamata sul thread JavaFX.
     * @post Se i dati sono validi e la chiave è univoca, il nuovo elemento appare nella tabella.
     */
    
    
    @FXML
    private void onInserisci() {
        try {
            int piano = InputParser.parseIntero(txtPiano.getText(), "Piano");
            int capienza = InputParser.parseIntero(txtCapienza.getText(), "Capienza");
            auleService.inserisciAula(txtCodice.getText(), txtNome.getText(), txtEdificio.getText(), piano, capienza);
            aggiorna();
            notificaEsito.accept("Aula inserita correttamente.");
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
     * @post In caso di successo i dati sono aggiornati e la chiave (codice aula) resta invariata.
     */
    @FXML
    private void onModifica() {
        Aula selezionata = tblAule.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraErroreBloccante("Selezione mancante", "Selezionare un'aula dall'elenco prima di modificare.");
            return;
        }
        try {
            int piano = InputParser.parseIntero(txtPiano.getText(), "Piano");
            int capienza = InputParser.parseIntero(txtCapienza.getText(), "Capienza");
            auleService.modificaAula(selezionata.getCodice(), txtNome.getText(), txtEdificio.getText(), piano, capienza);
            aggiorna();
            notificaEsito.accept("Aula modificata correttamente.");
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
        Aula selezionata = tblAule.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraErroreBloccante("Selezione mancante", "Selezionare un'aula dall'elenco prima di eliminare.");
            return;
        }
        if (!chiediConferma("Conferma eliminazione", "Eliminare definitivamente l'aula '" + selezionata.getCodice() + "'?")) {
            return;
        }
        try {
            auleService.eliminaAula(selezionata.getCodice());
            aggiorna();
            notificaEsito.accept("Aula eliminata.");
        } catch (ValidazioneException e) {
            mostraErroreBloccante("Errore di validazione", e.getMessage());
        } catch (SalvataggioException e) {
            mostraErroreBloccante("Errore di salvataggio", e.getMessage());
            aggiorna();
        } catch (DominioException e) {
            mostraErroreBloccante("Impossibile eliminare l'aula", e.getMessage());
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
            Integer capMin = InputParser.parseInteroOpzionale(txtFiltroCapienzaMin.getText(), "Capienza minima");
            List<Aula> trovate = auleService.cercaAule(
                    txtFiltroNome.getText(),
                    txtFiltroCodice.getText(),
                    capMin,
                    chkSottostringaNome.isSelected()
            );
            auleObservable.setAll(trovate);
            tblAule.getSelectionModel().clearSelection();
            pulisciCampiDettaglio();
            aggiornaStatoBottoni(false);

            if (trovate.isEmpty()) {
                mostraAvvisoInformativo("Ricerca Aule", "Nessuna aula corrisponde ai criteri impostati.");
                notificaEsito.accept("Trovate 0 aule.");
            } else {
                notificaEsito.accept("Trovate " + trovate.size() + " aule.");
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
        txtFiltroCodice.clear();
        txtFiltroNome.clear();
        chkSottostringaNome.setSelected(false);
        txtFiltroCapienzaMin.clear();
        aggiorna();
        notificaEsito.accept("Filtri aule ripristinati.");
    }

    /**
     * @brief Prepara il form per un nuovo inserimento.
     * @pre Vista inizializzata e chiamata sul thread JavaFX.
     * @post La selezione e i campi di dettaglio sono vuoti.
     */
    @FXML
    private void onPulisci() {
        tblAule.getSelectionModel().clearSelection();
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
