/**
 * @file PrenotazioniController.java
 * @brief Gestisce le prenotazioni (UC-07–UC-10).
 *
 * Dopo una scrittura riuscita aggiorna la vista e notifica l’esito. Intercetta SalvataggioException prima di DominioException. In caso di rollback mostra l’errore bloccante e invoca aggiorna() per eliminare selezioni e riferimenti precedenti.
 * @author Matteo Taiani
 * @date 07/12/2026
 */

package it.unisa.diem.softeng.gestionale.controller;

import it.unisa.diem.softeng.gestionale.model.Aula;
import it.unisa.diem.softeng.gestionale.model.Docente;
import it.unisa.diem.softeng.gestionale.model.Prenotazione;
import it.unisa.diem.softeng.gestionale.model.TipoAttivita;
import it.unisa.diem.softeng.gestionale.service.AuleService;
import it.unisa.diem.softeng.gestionale.service.DocentiService;
import it.unisa.diem.softeng.gestionale.service.DominioException;
import it.unisa.diem.softeng.gestionale.service.PrenotazioniService;
import it.unisa.diem.softeng.gestionale.service.RichiestaPrenotazione;
import it.unisa.diem.softeng.gestionale.service.SalvataggioException;
import it.unisa.diem.softeng.gestionale.service.ValidazioneException;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;


/**
 * @brief Gestisce le prenotazioni (UC-07–UC-10).
 *
 * Dopo una scrittura riuscita aggiorna la vista e notifica l’esito. Intercetta SalvataggioException prima di DominioException. In caso di rollback mostra l’errore bloccante e invoca aggiorna() per eliminare selezioni e riferimenti precedenti.
 * @invariant Il servizio iniettato resta associato al controller. In sola lettura la consultazione resta disponibile e le azioni di scrittura sono disabilitate.
 * @see MainController
 */
public class PrenotazioniController {
    
    private static final DateTimeFormatter DATA_ORA_UI = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    /**
     * @brief Servizio applicativo fornito dalla ControllerFactory.
     */
    private final PrenotazioniService prenotazioniService;
    
    private final AuleService auleService;
    private final DocentiService docentiService;
    
    /**
     * @brief Callback della finestra principale per gli esiti positivi.
     */
    private Consumer<String> notificaEsito = msg -> {};
    
    private final ObservableList<Aula> auleDisponibiliObs = FXCollections.observableArrayList();
    private final ObservableList<Prenotazione> prenotazioniObs = FXCollections.observableArrayList();
    
    private boolean modificaAbilitata = true;
    private boolean aggiornandoFiltri = false;

    @FXML private DatePicker dpDataDisp;
    @FXML private TextField txtOraInizioDisp;
    @FXML private TextField txtOraFineDisp;
    @FXML private Button btnVerificaDisp;
    @FXML private TableView<Aula> tblAuleDisponibili;
    @FXML private TableColumn<Aula, String> colDispCodice;
    @FXML private TableColumn<Aula, String> colDispNome;
    @FXML private TableColumn<Aula, String> colDispEdificio;
    @FXML private TableColumn<Aula, Number> colDispCapienza;

    @FXML private ComboBox<Aula> cmbAula;
    @FXML private ComboBox<Docente> cmbDocente;
    @FXML private ComboBox<TipoAttivita> cmbTipoAttivita;
    @FXML private TextField txtDenominazione;
    @FXML private DatePicker dpDataInizio;
    @FXML private TextField txtOraInizio;
    @FXML private DatePicker dpDataFine;
    @FXML private TextField txtOraFine;
    @FXML private CheckBox chkRicorrente;
    @FXML private DatePicker dpTermineSerie;
    @FXML private Button btnInserisciPrenotazione;
    @FXML private Button btnPulisciForm;

    @FXML private ComboBox<Aula> cmbFiltroAula;
    @FXML private ComboBox<Docente> cmbFiltroDocente;
    @FXML private Button btnCercaPrenotazioni;
    @FXML private Button btnResetPrenotazioni;
    @FXML private TableView<Prenotazione> tblPrenotazioni;
    @FXML private TableColumn<Prenotazione, String> colPrenInizio;
    @FXML private TableColumn<Prenotazione, String> colPrenFine;
    @FXML private TableColumn<Prenotazione, String> colPrenAula;
    @FXML private TableColumn<Prenotazione, String> colPrenDocente;
    @FXML private TableColumn<Prenotazione, String> colPrenTipo;
    @FXML private TableColumn<Prenotazione, String> colPrenDenominazione;
    @FXML private TableColumn<Prenotazione, String> colPrenSerie;
    @FXML private Button btnCancellaSingola;
    @FXML private Button btnCancellaSerie;


    /**
     * @brief Riceve il servizio della scheda.
     * @param[in] prenotazioniService Servizio della scheda, diverso da null.
     * @pre Il servizio è disponibile.
     * @post Il controller conserva il riferimento ricevuto.
     */
    public PrenotazioniController(PrenotazioniService prenotazioniService,
                                  AuleService auleService,
                                  DocentiService docentiService) {
        
        this.prenotazioniService = Objects.requireNonNull(prenotazioniService, "prenotazioniService");
        this.auleService = Objects.requireNonNull(auleService, "auleService");
        this.docentiService = Objects.requireNonNull(docentiService, "docentiService");
    }


    /**
     * @brief Configura colonne, selezione e azioni della scheda.
     * @pre FXMLLoader ha iniettato i controlli della vista.
     * @post La selezione delle righe è collegata al form.
     */
    @FXML
    private void initialize() {
        
        colDispCodice.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodice()));
        colDispNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colDispEdificio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEdificio()));
        colDispCapienza.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCapienza()));
        tblAuleDisponibili.setItems(auleDisponibiliObs);

        tblAuleDisponibili.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cmbAula.setValue(newSel);
                if (dpDataDisp.getValue() != null) {
                    dpDataInizio.setValue(dpDataDisp.getValue());
                    dpDataFine.setValue(dpDataDisp.getValue());
                }
                if (txtOraInizioDisp.getText() != null && !txtOraInizioDisp.getText().trim().isEmpty()) {
                    txtOraInizio.setText(txtOraInizioDisp.getText().trim());
                }
                if (txtOraFineDisp.getText() != null && !txtOraFineDisp.getText().trim().isEmpty()) {
                    txtOraFine.setText(txtOraFineDisp.getText().trim());
                }
            }
        });

        cmbTipoAttivita.setItems(FXCollections.observableArrayList(TipoAttivita.values()));
        cmbTipoAttivita.getSelectionModel().select(TipoAttivita.LEZIONE);
        dpTermineSerie.setDisable(true);
        chkRicorrente.selectedProperty().addListener((obs, oldVal, newVal) -> {
            dpTermineSerie.setDisable(!modificaAbilitata || !newVal);
            if (!newVal) {
                dpTermineSerie.setValue(null);
            }
        });

        cmbFiltroAula.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (!aggiornandoFiltri && newVal != null) {
                aggiornandoFiltri = true;
                cmbFiltroDocente.setValue(null);
                aggiornandoFiltri = false;
            }
        });
        cmbFiltroDocente.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (!aggiornandoFiltri && newVal != null) {
                aggiornandoFiltri = true;
                cmbFiltroAula.setValue(null);
                aggiornandoFiltri = false;
            }
        });

        colPrenInizio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getInizio().format(DATA_ORA_UI)));
        colPrenFine.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFine().format(DATA_ORA_UI)));
        colPrenAula.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAula().getCodice()));
        colPrenDocente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDocente().getEmail()));
        colPrenTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoAttivita().name()));
        colPrenDenominazione.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDenominazione()));
        colPrenSerie.setCellValueFactory(c -> {
            String serie = c.getValue().getIdSerie();
            return new SimpleStringProperty(serie != null ? serie.substring(0, Math.min(8, serie.length())) : "-");
        });

        tblPrenotazioni.setItems(prenotazioniObs);
        tblPrenotazioni.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            aggiornaPulsantiCancellazione(newSel);
        });

        aggiorna();

    }

    /**
     * @brief Ricarica la vista anche dopo un rollback.
     *
     * Al cambio scheda, dopo una scrittura riuscita e dopo SalvataggioException, rilegge i dati e usa clearSelection() sul modello di selezione.
     * @pre Vista inizializzata e chiamata sul thread JavaFX.
     * @post Le liste riflettono i servizi, le selezioni delle TableView sono cancellate e il form torna allo stato iniziale senza riferimenti alle vecchie entità.
     */
    public void aggiorna() {
        List<Aula> aule = auleService.getTutteLeAule();
        List<Docente> docenti = docentiService.getDocentiOrdinati();

        cmbAula.setItems(FXCollections.observableArrayList(aule));
        cmbDocente.setItems(FXCollections.observableArrayList(docenti));

        aggiornandoFiltri = true;
        cmbFiltroAula.setItems(FXCollections.observableArrayList(aule));
        cmbFiltroDocente.setItems(FXCollections.observableArrayList(docenti));
        cmbFiltroAula.setValue(null);
        cmbFiltroDocente.setValue(null);
        aggiornandoFiltri = false;

        try {
            prenotazioniObs.setAll(prenotazioniService.getPrenotazioniOrdinate(null, null));
        } catch (ValidazioneException ignored) {
        }

        tblAuleDisponibili.getSelectionModel().clearSelection();
        tblPrenotazioni.getSelectionModel().clearSelection();
        pulisciCampiInserimento();
        aggiornaPulsantiCancellazione(null);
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
        cmbAula.setDisable(!abilitata);
        cmbDocente.setDisable(!abilitata);
        cmbTipoAttivita.setDisable(!abilitata);
        txtDenominazione.setDisable(!abilitata);
        dpDataInizio.setDisable(!abilitata);
        txtOraInizio.setDisable(!abilitata);
        dpDataFine.setDisable(!abilitata);
        txtOraFine.setDisable(!abilitata);
        chkRicorrente.setDisable(!abilitata);
        dpTermineSerie.setDisable(!abilitata || !chkRicorrente.isSelected());
        btnInserisciPrenotazione.setDisable(!abilitata);
        aggiornaPulsantiCancellazione(tblPrenotazioni.getSelectionModel().getSelectedItem());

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
    
    private void aggiornaPulsantiCancellazione(Prenotazione selezionata) {
        boolean sel = selezionata != null;
        btnCancellaSingola.setDisable(!modificaAbilitata || !sel);
        btnCancellaSerie.setDisable(!modificaAbilitata || !sel || !selezionata.appartieneASerie());
    }
    
    private void pulisciCampiInserimento() {
        cmbAula.setValue(null);
        cmbDocente.setValue(null);
        cmbTipoAttivita.getSelectionModel().select(TipoAttivita.LEZIONE);
        txtDenominazione.clear();
        dpDataInizio.setValue(null);
        txtOraInizio.clear();
        dpDataFine.setValue(null);
        txtOraFine.clear();
        chkRicorrente.setSelected(false);
        dpTermineSerie.setValue(null);
        dpTermineSerie.setDisable(true);
    }
    
    /**
     * @brief Cerca le aule libere nella fascia richiesta.
     * @pre Vista inizializzata e chiamata sul thread JavaFX.
     * @post Per una fascia valida la tabella contiene solo aule disponibili. Un risultato vuoto genera un avviso.
     */
    @FXML
    private void onVerificaDisponibilita() {
        try {
            LocalDate data = dpDataDisp.getValue();
            LocalTime oraInizio = InputParser.parseOra(txtOraInizioDisp.getText(), "Ora inizio disponibilità");
            LocalTime oraFine = InputParser.parseOra(txtOraFineDisp.getText(), "Ora fine disponibilità");

            List<Aula> libere = prenotazioniService.cercaAuleDisponibili(data, oraInizio, oraFine);
            auleDisponibiliObs.setAll(libere);
            if (libere.isEmpty()) {
                mostraAvvisoInformativo("Disponibilità Aule", "Nessuna aula disponibile nella fascia oraria richiesta.");
                notificaEsito.accept("Nessuna aula disponibile trovata.");
            } else {
                notificaEsito.accept("Trovate " + libere.size() + " aule disponibili.");
            }
        } catch (ValidazioneException e) {
            mostraErroreBloccante("Parametri non validi", e.getMessage());
        }

    }

    /**
     * @brief Richiede la registrazione di una prenotazione o di una serie.
     * @pre Vista inizializzata, modifiche abilitate e chiamata sul thread JavaFX.
     * @post In caso di successo tutte le occorrenze sono registrate con un unico salvataggio. Un conflitto rifiuta l’intera operazione.
     */
    @FXML
    private void onInserisciPrenotazione() {
        try {
            Aula aulaSel = cmbAula.getValue();
            Docente docenteSel = cmbDocente.getValue();
            if (aulaSel == null) {
                throw new ValidazioneException("Selezionare un'aula per la prenotazione.");
            }
            if (docenteSel == null) {
                throw new ValidazioneException("Selezionare un docente per la prenotazione.");
            }

            LocalTime oraInizio = InputParser.parseOra(txtOraInizio.getText(), "Ora inizio");
            LocalTime oraFine = InputParser.parseOra(txtOraFine.getText(), "Ora fine");
            LocalDateTime inizio = InputParser.componi(dpDataInizio.getValue(), oraInizio, "Inizio prenotazione");
            LocalDateTime fine = InputParser.componi(dpDataFine.getValue(), oraFine, "Fine prenotazione");

            RichiestaPrenotazione richiesta = new RichiestaPrenotazione(
                    aulaSel.getCodice(),
                    docenteSel.getEmail(),
                    cmbTipoAttivita.getValue(),
                    txtDenominazione.getText(),
                    inizio,
                    fine,
                    chkRicorrente.isSelected(),
                    dpTermineSerie.getValue()
            );

            prenotazioniService.inserisciPrenotazione(richiesta);
            auleDisponibiliObs.clear();
            aggiorna();
            notificaEsito.accept("Prenotazione inserita correttamente.");
        } catch (ValidazioneException e) {
            mostraErroreBloccante("Errore di validazione", e.getMessage());
        } catch (SalvataggioException e) {
            mostraErroreBloccante("Errore di salvataggio", e.getMessage());
            aggiorna();
        } catch (DominioException e) {
            mostraErroreBloccante("Impossibile inserire la prenotazione", e.getMessage());
        }

    }

    /**
     * @brief Ripristina il form di prenotazione.
     * @pre Vista inizializzata e chiamata sul thread JavaFX.
     * @post I campi e la scelta della ricorrenza tornano allo stato iniziale.
     */
    @FXML
    private void onPulisciForm() {
        tblAuleDisponibili.getSelectionModel().clearSelection();
        pulisciCampiInserimento();

    }

    /**
     * @brief Applica il filtro per aula o per docente.
     * @pre Vista inizializzata e chiamata sul thread JavaFX.
     * @post La tabella mantiene l’ordine cronologico e mostra le occorrenze del criterio attivo.
     */
    @FXML
    private void onApplicaFiltri() {
        try {
            String codiceAula = cmbFiltroAula.getValue() != null ? cmbFiltroAula.getValue().getCodice() : null;
            String emailDocente = cmbFiltroDocente.getValue() != null ? cmbFiltroDocente.getValue().getEmail() : null;
            List<Prenotazione> filtrate = prenotazioniService.getPrenotazioniOrdinate(codiceAula, emailDocente);
            prenotazioniObs.setAll(filtrate);
            tblPrenotazioni.getSelectionModel().clearSelection();
            aggiornaPulsantiCancellazione(null);

            if (filtrate.isEmpty()) {
                mostraAvvisoInformativo("Elenco Prenotazioni", "Nessuna prenotazione trovata per il filtro selezionato.");
                notificaEsito.accept("Trovate 0 prenotazioni.");
            } else {
                notificaEsito.accept("Trovate " + filtrate.size() + " prenotazioni.");
            }
        } catch (ValidazioneException e) {
            mostraErroreBloccante("Errore nei filtri", e.getMessage());
        }

    }

    /**
     * @brief Avvia la ricerca con il filtro attivo.
     * @pre Vista inizializzata e chiamata sul thread JavaFX.
     * @post La ricerca usa lo stesso comportamento di onApplicaFiltri().
     */
    @FXML
    private void onCerca() {
        onApplicaFiltri();
    }

    /**
     * @brief Rimuove il filtro corrente.
     * @pre Vista inizializzata e chiamata sul thread JavaFX.
     * @post Ricompare l’elenco completo in ordine cronologico.
     */
    @FXML
    private void onResetFiltri() {
        aggiorna();
        notificaEsito.accept("Filtri prenotazioni ripristinati.");
    }

    /**
     * @brief Richiede conferma per cancellare una singola occorrenza.
     * @pre Vista inizializzata, modifiche abilitate e chiamata sul thread JavaFX. È selezionata un’occorrenza.
     * @post Dopo conferma e successo viene rimossa soltanto l’occorrenza selezionata.
     */
    @FXML
    private void onCancellaSingola() {
        Prenotazione selezionata = tblPrenotazioni.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            mostraErroreBloccante("Selezione mancante", "Selezionare una prenotazione da cancellare.");
            return;
        }
        if (!chiediConferma("Conferma cancellazione",
                "Cancellare la singola occorrenza del " + selezionata.getInizio().format(DATA_ORA_UI)
                        + " per l'aula " + selezionata.getAula().getCodice() + "?")) {
            return;
        }
        try {
            prenotazioniService.cancellaSingolaOccorrenza(selezionata.getIdOccorrenza());
            aggiorna();
            notificaEsito.accept("Occorrenza cancellata.");
        } catch (ValidazioneException e) {
            mostraErroreBloccante("Errore di validazione", e.getMessage());
        } catch (SalvataggioException e) {
            mostraErroreBloccante("Errore di salvataggio", e.getMessage());
            aggiorna();
        } catch (DominioException e) {
            mostraErroreBloccante("Errore durante la cancellazione", e.getMessage());
        }

    }

    /**
     * @brief Richiede la cancellazione delle occorrenze di una serie.
     * @pre Vista inizializzata, modifiche abilitate e chiamata sul thread JavaFX. La selezione appartiene a una serie.
     * @post Dopo conferma sono rimosse le occorrenze con inizio dalla soglia inclusa. Con zero occorrenze eliminabili si mostra un avviso e si evita il salvataggio.
     */
    @FXML
    private void onCancellaSerie() {
        Prenotazione selezionata = tblPrenotazioni.getSelectionModel().getSelectedItem();
        if (selezionata == null || !selezionata.appartieneASerie()) {
            mostraErroreBloccante("Selezione non valida", "Selezionare una prenotazione appartenente a una serie.");
            return;
        }

        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Cancellazione Serie Prenotazioni");
        dialog.setHeaderText("Selezionare la modalità di cancellazione per la serie:");

        ButtonType btnConfermaType = new ButtonType("Conferma Cancellazione", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnAnnullaType = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(btnConfermaType, btnAnnullaType);

        ToggleGroup group = new ToggleGroup();
        RadioButton rbDaIstante = new RadioButton("Tutte le occorrenze dall'istante di conferma in poi (FI14.1)");
        rbDaIstante.setToggleGroup(group);
        rbDaIstante.setSelected(true);

        RadioButton rbDaData = new RadioButton("Tutte le occorrenze da una data specifica inclusa (FI14.2)");
        rbDaData.setToggleGroup(group);

        DatePicker dpDataSpecifica = new DatePicker();
        dpDataSpecifica.setDisable(true);
        rbDaData.selectedProperty().addListener((obs, oldVal, newVal) -> dpDataSpecifica.setDisable(!newVal));

        HBox boxData = new HBox(10, new Label("Data di inizio cancellazione:"), dpDataSpecifica);
        boxData.setPadding(new Insets(0, 0, 0, 24));

        VBox contenitore = new VBox(12, rbDaIstante, rbDaData, boxData);
        contenitore.setPadding(new Insets(15));
        dialog.getDialogPane().setContent(contenitore);

        dialog.setResultConverter(button -> button == btnConfermaType);
        Optional<Boolean> risultato = dialog.showAndWait();
        if (!risultato.isPresent() || !risultato.get()) {
            return;
        }

        try {
            int rimosse;
            if (rbDaIstante.isSelected()) {
                rimosse = prenotazioniService.cancellaSerieDaIstanteConferma(
                        selezionata.getIdSerie(), LocalDateTime.now());
            } else {
                rimosse = prenotazioniService.cancellaSerieDaData(
                        selezionata.getIdSerie(), dpDataSpecifica.getValue());
            }

            if (rimosse == 0) {
                aggiorna();
                mostraAvvisoInformativo("Cancellazione Serie", "Nessuna occorrenza eliminabile nel periodo indicato.");
                notificaEsito.accept("0 occorrenze rimosse.");
            } else {
                aggiorna();
                notificaEsito.accept("Cancellazione serie completata (" + rimosse + " occorrenze rimosse).");
            }
        } catch (ValidazioneException e) {
            mostraErroreBloccante("Errore di validazione", e.getMessage());
        } catch (SalvataggioException e) {
            mostraErroreBloccante("Errore di salvataggio", e.getMessage());
            aggiorna();
        } catch (DominioException e) {
            mostraErroreBloccante("Errore durante la cancellazione della serie", e.getMessage());
        }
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
