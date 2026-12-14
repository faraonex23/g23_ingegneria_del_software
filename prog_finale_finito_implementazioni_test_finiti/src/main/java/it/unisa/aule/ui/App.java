package it.unisa.aule.ui;

import it.unisa.aule.persistence.FileArchivioRepository;
import it.unisa.aule.service.AulaService;
import it.unisa.aule.service.ContestoArchivio;
import it.unisa.aule.service.DocenteService;
import it.unisa.aule.service.GeneratoreRicorrenza;
import it.unisa.aule.service.PersistenzaException;
import it.unisa.aule.service.PrenotazioneService;
import it.unisa.aule.service.VerificaConflitti;
import java.nio.file.Path;
import java.nio.file.Paths;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * @brief Punto di avvio JavaFX: compone gli oggetti e mostra la schermata principale.
 *
 * Crea FileArchivioRepository, ContestoArchivio e i tre Service. Se l'archivio
 * non può essere caricato mostra l'errore e chiude l'applicazione senza scrivere (UC-01).
 */
public class App extends Application {

    /** Proprietà di sistema che permette di scegliere un altro file di archivio. */
    public static final String PROPRIETA_ARCHIVIO = "aule.archivio";
    /** File di archivio predefinito, nella cartella di lavoro. */
    public static final String ARCHIVIO_PREDEFINITO = "archivio.dat";

    private static final double LARGHEZZA = 1180;
    private static final double ALTEZZA = 720;

    /**
     * @brief Crea l'applicazione (invocato da JavaFX).
     */
    public App() {
    }

    /**
     * @brief Avvia l'applicazione (UC-01).
     * @param[in] stage finestra principale fornita da JavaFX.
     * @post la schermata principale è visibile, oppure l'applicazione è chiusa dopo un errore di caricamento.
     */
    @Override
    public void start(Stage stage) {
        Path file = Paths.get(System.getProperty(PROPRIETA_ARCHIVIO, ARCHIVIO_PREDEFINITO));
        ContestoArchivio contesto = new ContestoArchivio(new FileArchivioRepository(file));
        try {
            contesto.avvia();
        } catch (PersistenzaException e) {
            Dialoghi.mostraErrore("Impossibile caricare l'archivio " + file.toAbsolutePath() + ".\n"
                    + e.getMessage() + "\n\nL'applicazione verrà chiusa senza modificare il file.");
            Platform.exit();
            return;
        }
        AulaService aule = new AulaService(contesto);
        DocenteService docenti = new DocenteService(contesto);
        PrenotazioneService prenotazioni = new PrenotazioneService(contesto,
                new VerificaConflitti(), new GeneratoreRicorrenza());

        MainController principale = new MainController(new AuleController(aule),
                new DocentiController(docenti), new PrenotazioniController(aule, docenti, prenotazioni));
        Scene scena = new Scene(principale.getVista(), LARGHEZZA, ALTEZZA);
        scena.getStylesheets().add(Moduli.STILE);
        stage.setTitle("Gestione Prenotazione Aule");
        stage.setScene(scena);
        principale.mostraSezione(MainController.PRENOTAZIONI);
        stage.show();
    }

    /**
     * @brief Metodo principale.
     * @param[in] args argomenti della riga di comando (non usati).
     */
    public static void main(String[] args) {
        launch(args);
    }
}
