/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestionale.app;

import it.unisa.diem.softeng.gestionale.controller.AuleController;
import it.unisa.diem.softeng.gestionale.controller.DocentiController;
import it.unisa.diem.softeng.gestionale.controller.MainController;
import it.unisa.diem.softeng.gestionale.controller.PrenotazioniController;
import it.unisa.diem.softeng.gestionale.model.ArchivioDipartimento;
import it.unisa.diem.softeng.gestionale.persistence.ArchivioException;
import it.unisa.diem.softeng.gestionale.persistence.ArchivioRepository;
import it.unisa.diem.softeng.gestionale.persistence.StreamArchivioRepository;
import it.unisa.diem.softeng.gestionale.service.AuleService;
import it.unisa.diem.softeng.gestionale.service.DocentiService;
import it.unisa.diem.softeng.gestionale.service.PianificatoreSerieEConflitti;
import it.unisa.diem.softeng.gestionale.service.PrenotazioniService;
import it.unisa.diem.softeng.gestionale.service.ValidazioneService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.Objects;


/**
 * @file MainApp.java
 * @brief Punto di ingresso e coordinatore del bootstrap dell'applicazione JavaFX (UC-11).
 *
 * Definisce la classe MainApp, responsabile dell'inizializzazione dei componenti
 * applicativi secondo la sequenza di bootstrap prevista dal caso d'uso UC-11
 * istanziazione del repository di persistenza, caricamento dell'archivio con eventuale
 * fallback sicuro in sola lettura senza alterare il disco, assemblaggio dei servizi,
 * caricamento dell'interfaccia grafica tramite FXML e ControllerFactory e
 * gestione della notifica bloccante in caso di errori di caricamento.
 *
 * @author Christian Raimo
 * @date 2026-12-07
 */

/**
 * @brief Classe principale dell'applicazione JavaFX incaricata del bootstrap (UC-11).
 *
 * Estende javafx.application.Application per gestire l'avvio del runtime grafico
 * e orchestrare il cablaggio delle dipendenze tra livello di persistenza, dominio,
 * servizi e interfaccia utente.
 *
 * Durante l'avvio:
 * - Istanzia StreamArchivioRepository e tenta il caricamento dell'archivio.
 * - In caso di ArchivioException, attiva ArchivioDipartimento.vuotoSolaLettura()
 *   senza effettuare alcuna operazione di scrittura o modifica sul disco.
 * - Assembla i servizi applicativi e carica la vista main.fxml configurando
 *   una ControllerFactory dedicata.
 * - Visualizza lo Stage principale e, qualora l'archivio sia in sola lettura,
 *   attiva la relativa modalità sul MainController mostrando un dialogo bloccante
 *   con il dettaglio specifico dell'eccezione catturata.
 *
 * @invariant Nessuna operazione di avvio o gestione di ArchivioException altera
 *            lo stato dei file di archivio presenti su disco.
 * @invariant Lo stato dell'interfaccia grafica riflette sempre la modalità operativa
 *            dell'archivio caricato (lettura/scrittura oppure sola lettura).
 *
 * @see javafx.application.Application
 * @see javafx.stage.Stage
 * @see StreamArchivioRepository
 * @see ArchivioDipartimento::vuotoSolaLettura()
 * @see ArchivioException
 * @see MainController::impostaModalitaSolaLettura(boolean)
 */
public class MainApp extends Application {
    
    private static final String MAIN_FXML_PATH = "/it/unisa/diem/softeng/gestionale/view/main.fxml";

    /**
     * @brief Punto di ingresso standard del programma Java.
     *
     * Avvia il ciclo di vita dell'applicazione JavaFX delegando l'inizializzazione
     * al metodo Application.launch(String...), che a sua volta istanzia
     * MainApp e invoca start(Stage) sul JavaFX Application Thread.
     *
     * @param[in] args Argomenti opzionali passati da riga di comando all'avvio della JVM.
     *
     * @pre L'ambiente di esecuzione dispone del runtime JavaFX correttamente configurato.
     * @pre args != null.
     *
     * @post Il runtime JavaFX viene avviato e il controllo viene trasferito al ciclo di
     *       vita di Application, culminando nell'invocazione di start(Stage).
     *
     * @see start(Stage)
     * @see javafx.application.Application::launch(String...)
     */
    public static void main(String[] args) {
        Objects.requireNonNull(args, "args");
        launch(args);

    }

    /**
     * @brief Esegue la sequenza di bootstrap UC-11 e avvia l'interfaccia grafica principale.
     *
     * Coordina in sequenza:
     * 1. Istanziazione di StreamArchivioRepository.
     * 2. Caricamento dell'archivio; in caso di ArchivioException, inizializzazione
     *    tramite ArchivioDipartimento.vuotoSolaLettura() senza toccare il disco
     *    e conservazione del dettaglio dell'eccezione.
     * 3. Assemblaggio dei servizi applicativi con l'archivio ottenuto.
     * 4. Caricamento di main.fxml tramite FXMLLoader configurato con
     *    ControllerFactory per l'iniezione delle dipendenze nel MainController.
     * 5. Impostazione della scena su primaryStage e sua visualizzazione.
     * 6. Se l'applicazione è in modalità sola lettura, invocazione di
     *    MainController.impostaModalitaSolaLettura(true) e apertura di un dialogo
     *    bloccante associato a primaryStage (initOwner(primaryStage),
     *    showAndWait()) riportante il messaggio specifico dell'eccezione.
     *
     * @param[inout] primaryStage Finestra principale fornita dal runtime JavaFX, che viene
     *                            configurata con la scena caricata da main.fxml,
     *                            mostrata a schermo e utilizzata come owner dell'eventuale
     *                            dialogo modale di errore.
     *
     * @throws Exception Se si verifica un errore irreversibile durante il caricamento
     *                   della risorsa FXML o l'inizializzazione della scena principale.
     *
     * @pre primaryStage != null.
     * @pre Il metodo è eseguito sul JavaFX Application Thread.
     * @pre La risorsa main.fxml è accessibile nel classpath dell'applicazione.
     *
     * @post primaryStage contiene la scena principale con i controller cablati
     *       tramite ControllerFactory ed è visibile (primaryStage.isShowing() == true).
     * @post Se il caricamento dell'archivio ha avuto successo, i servizi operano sui dati
     *       caricati in modalità normale.
     * @post Se si è verificata una ArchivioException, il disco non è stato modificato,
     *       l'archivio è in stato ArchivioDipartimento.vuotoSolaLettura(), il controller
     *       è stato impostato in sola lettura tramite impostaModalitaSolaLettura(true)
     *       e il dialogo bloccante con il dettaglio dell'eccezione è stato mostrato e confermato.
     *
     * @see main(String[])
     * @see StreamArchivioRepository
     * @see ArchivioDipartimento::vuotoSolaLettura()
     * @see ArchivioException
     * @see MainController::impostaModalitaSolaLettura(boolean)
     * @see javafx.stage.Stage
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        Objects.requireNonNull(primaryStage, "primaryStage");

        File fileArchivio = new File(System.getProperty("user.dir"), "archivio_dipartimento.txt");
        ArchivioRepository repository = new StreamArchivioRepository(fileArchivio);

        ArchivioDipartimento archivio;
        String erroreCaricamento = null;
        try {
            archivio = repository.carica();
        } catch (ArchivioException e) {
            archivio = ArchivioDipartimento.vuotoSolaLettura();
            erroreCaricamento = e.getMessage();
        }

        ValidazioneService validazioneService = new ValidazioneService();
        PianificatoreSerieEConflitti pianificatore = new PianificatoreSerieEConflitti();
        AuleService auleService = new AuleService(archivio, repository, validazioneService);
        DocentiService docentiService = new DocentiService(archivio, repository, validazioneService);
        PrenotazioniService prenotazioniService = new PrenotazioniService(
                archivio, repository, validazioneService, pianificatore);

        URL fxmlUrl = getClass().getResource(MAIN_FXML_PATH);
        if (fxmlUrl == null) {
            throw new IOException("Risorsa FXML non trovata nel classpath: " + MAIN_FXML_PATH);
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        loader.setControllerFactory(type -> {
            if (type == MainController.class) {
                return new MainController();
            }
            if (type == AuleController.class) {
                return new AuleController(auleService);
            }
            if (type == DocentiController.class) {
                return new DocentiController(docentiService);
            }
            if (type == PrenotazioniController.class) {
                return new PrenotazioniController(prenotazioniService, auleService, docentiService);
            }
            try {
                return type.getDeclaredConstructor().newInstance();
            } catch (Exception ex) {
                throw new RuntimeException("Impossibile istanziare il controller: " + type.getName(), ex);
            }
        });

        Parent root = loader.load();
        MainController mainController = loader.getController();

        Scene scene = new Scene(root, 1100, 760);
        primaryStage.setTitle("Gestionale Aule e Prenotazioni - DIEM");
        primaryStage.setScene(scene);
        primaryStage.show();

        if (archivio.isSolaLettura()) {
            if (mainController != null) {
                mainController.impostaModalitaSolaLettura(true);
            }
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.initOwner(primaryStage);
            alert.setTitle("Errore caricamento archivio - Modalità Sola Lettura");
            alert.setHeaderText("Impossibile leggere o validare il file di archivio locale.");
            alert.setContentText(
                    (erroreCaricamento != null ? erroreCaricamento + "\n\n" : "")
                            + "Il file su disco non è stato modificato né sovrascritto.\n"
                            + "Le liste mostrate sono vuote e non rappresentano il contenuto del file.\n\n"
                            + "Avvio in Modalità Sola Lettura: inserimento, modifica ed eliminazione sono disabilitati.");
            alert.showAndWait();
        }

    }
}

