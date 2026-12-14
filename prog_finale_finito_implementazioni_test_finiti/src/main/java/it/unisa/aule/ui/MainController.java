package it.unisa.aule.ui;

import java.util.LinkedHashMap;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

/**
 * @brief Schermata principale: navigazione tra le sezioni Aule, Docenti e Prenotazioni (IU-GEN-02).
 *
 * Ogni sezione è una scheda; quando viene mostrata i suoi dati sono ricaricati,
 * così che le modifiche fatte in un'altra sezione (es. un'aula eliminata) siano subito visibili.
 * Le schede sono dichiarate in Principale.fxml.
 */
public class MainController {

    /** Nome della sezione Prenotazioni, mostrata all'avvio (IU-GEN-03). */
    public static final String PRENOTAZIONI = "Prenotazioni";
    /** Nome della sezione Aule. */
    public static final String AULE = "Aule";
    /** Nome della sezione Docenti. */
    public static final String DOCENTI = "Docenti";

    private final AuleController auleController;
    private final DocentiController docentiController;
    private final PrenotazioniController prenotazioniController;

    private final Map<String, Tab> sezioni = new LinkedHashMap<>();

    // Controlli dichiarati in Principale.fxml
    @FXML
    private TabPane schede;
    @FXML
    private Tab schedaPrenotazioni;
    @FXML
    private Tab schedaAule;
    @FXML
    private Tab schedaDocenti;

    /**
     * @brief Crea il controller principale.
     * @param[in] auleController controller della sezione Aule.
     * @param[in] docentiController controller della sezione Docenti.
     * @param[in] prenotazioniController controller della sezione Prenotazioni.
     */
    public MainController(AuleController auleController, DocentiController docentiController,
                          PrenotazioniController prenotazioniController) {
        this.auleController = auleController;
        this.docentiController = docentiController;
        this.prenotazioniController = prenotazioniController;
        Moduli.caricaVista("Principale.fxml", this);
    }

    /**
     * @brief Restituisce la schermata principale.
     * @return il nodo radice della schermata.
     */
    public Parent getVista() {
        return schede;
    }

    /**
     * @brief Mostra una sezione della schermata principale.
     * @param[in] nome nome della sezione ("Aule", "Docenti" o "Prenotazioni").
     * @pre nome è "Aule", "Docenti" o "Prenotazioni".
     * @post la sezione richiesta è visibile.
     * @throws IllegalArgumentException se la sezione non esiste.
     */
    public void mostraSezione(String nome) {
        Tab scheda = sezioni.get(nome);
        if (scheda == null) {
            throw new IllegalArgumentException("Sezione inesistente: " + nome);
        }
        schede.getSelectionModel().select(scheda);
        aggiornaSezione(nome);
    }

    /**
     * @brief Completa la schermata dopo il caricamento di Principale.fxml.
     *
     * Invocato da FXMLLoader quando i campi @FXML sono già stati iniettati: inserisce nelle
     * schede la vista dei tre controller e ricarica i dati della scheda scelta dall'utente.
     */
    @FXML
    private void initialize() {
        aggiungiSezione(PRENOTAZIONI, schedaPrenotazioni, prenotazioniController.getVista());
        aggiungiSezione(AULE, schedaAule, auleController.getVista());
        aggiungiSezione(DOCENTI, schedaDocenti, docentiController.getVista());
        schede.getSelectionModel().selectedItemProperty().addListener((oss, prima, scheda) -> {
            if (scheda != null) {
                aggiornaSezione(scheda.getText());
            }
        });
    }

    /**
     * @brief Registra una scheda e ne imposta il contenuto.
     * @param[in] nome titolo della scheda.
     * @param[in] scheda scheda dichiarata in Principale.fxml.
     * @param[in] contenuto contenuto della scheda.
     */
    private void aggiungiSezione(String nome, Tab scheda, javafx.scene.Node contenuto) {
        scheda.setContent(contenuto);
        sezioni.put(nome, scheda);
    }

    /**
     * @brief Ricarica i dati della sezione indicata.
     * @param[in] nome nome della sezione.
     */
    private void aggiornaSezione(String nome) {
        if (AULE.equals(nome)) {
            auleController.aggiorna();
        } else if (DOCENTI.equals(nome)) {
            docentiController.aggiorna();
        } else {
            prenotazioniController.aggiorna();
        }
    }
}
