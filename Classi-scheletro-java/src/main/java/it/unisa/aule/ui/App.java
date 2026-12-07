package it.unisa.aule.ui;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * @brief Punto di avvio JavaFX: compone gli oggetti e mostra la schermata principale.
 *
 * Crea FileArchivioRepository, ContestoArchivio e i tre Service. Se l'archivio
 * non può essere caricato mostra l'errore e chiude l'applicazione senza scrivere (UC-01).
 */
public class App extends Application {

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
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Metodo principale.
     * @param[in] args argomenti della riga di comando (non usati).
     */
    public static void main(String[] args) {
        launch(args);
    }
}
