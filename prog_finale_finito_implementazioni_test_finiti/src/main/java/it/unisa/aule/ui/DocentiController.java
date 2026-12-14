package it.unisa.aule.ui;

import it.unisa.aule.model.Docente;
import it.unisa.aule.model.ValidazioneException;
import it.unisa.aule.service.DocenteService;
import it.unisa.aule.service.PersistenzaException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/**
 * @brief Gestisce la sezione Docenti della GUI (UC-06 – UC-09).
 *
 * La tabella è ordinata per cognome e nome (FI-DOC-06).
 * La vista è descritta in Docenti.fxml; i controlli sono iniettati nei campi annotati con @FXML.
 */
public class DocentiController {

    private final DocenteService docenteService;

    private final Parent vista;

    // Controlli dichiarati in Docenti.fxml
    @FXML
    private TableView<Docente> tabella;
    @FXML
    private TableColumn<Docente, String> colonnaCognome;
    @FXML
    private TableColumn<Docente, String> colonnaNome;
    @FXML
    private TableColumn<Docente, String> colonnaEmail;
    @FXML
    private TextField filtroCognome;
    @FXML
    private TextField filtroEmail;
    @FXML
    private Button modifica;
    @FXML
    private Button elimina;

    /**
     * @brief Crea il controller.
     * @param[in] docenteService servizio dei docenti, non nullo.
     */
    public DocentiController(DocenteService docenteService) {
        this.docenteService = docenteService;
        this.vista = Moduli.caricaVista("Docenti.fxml", this);
    }

    /**
     * @brief Restituisce il contenuto grafico della sezione.
     * @return il nodo radice della sezione Docenti.
     */
    public Node getVista() {
        return vista;
    }

    /**
     * @brief Ricarica la tabella applicando i filtri correnti.
     * @post la tabella riflette l'archivio; l'archivio non è modificato.
     */
    public void aggiorna() {
        onCerca();
    }

    /**
     * @brief Apre il modulo di inserimento e aggiunge il docente (UC-06).
     * @pre la sezione Docenti è visibile.
     * @post se i dati sono validi il docente è aggiunto e la tabella aggiornata; altrimenti viene mostrato l'errore e l'archivio resta invariato.
     */
    public void onAggiungi() {
        apriModulo(null);
    }

    /**
     * @brief Modifica il docente selezionato (UC-07).
     * @pre un docente è selezionato nella tabella.
     * @post se i dati sono validi il docente è aggiornato; altrimenti l'archivio resta invariato.
     */
    public void onModifica() {
        Docente selezionato = tabella.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            Dialoghi.mostraErrore("Seleziona un docente nella tabella.");
            return;
        }
        apriModulo(selezionato);
    }

    /**
     * @brief Elimina il docente selezionato dopo conferma (UC-08).
     * @pre un docente è selezionato nella tabella.
     * @post il docente e le sue prenotazioni sono rimossi solo se l'utente conferma.
     */
    public void onElimina() {
        Docente d = tabella.getSelectionModel().getSelectedItem();
        if (d == null) {
            Dialoghi.mostraErrore("Seleziona un docente nella tabella.");
            return;
        }
        int n = docenteService.contaPrenotazioni(d.getEmail());
        String messaggio = "Eliminare il docente " + d + "?"
                + (n > 0 ? "\nVerranno eliminate anche " + n + " prenotazioni collegate." : "");
        if (Dialoghi.confermaEliminazione(messaggio)) {
            try {
                docenteService.elimina(d.getEmail());
            } catch (PersistenzaException | ValidazioneException e) {
                Dialoghi.mostraErrore(e.getMessage());
            }
            aggiorna();
        }
    }

    /**
     * @brief Applica i filtri di ricerca alla tabella dei docenti (UC-09).
     * @pre la sezione Docenti è visibile.
     * @post la tabella mostra solo i docenti che soddisfano i filtri; l'archivio non è modificato.
     */
    public void onCerca() {
        Predicate<Docente> filtro = d -> true;
        if (!filtroCognome.getText().trim().isEmpty()) {
            filtro = filtro.and(docenteService.perCognome(filtroCognome.getText()));
        }
        if (!filtroEmail.getText().trim().isEmpty()) {
            filtro = filtro.and(docenteService.perEmail(filtroEmail.getText()));
        }
        tabella.setItems(FXCollections.observableArrayList(docenteService.cerca(filtro)));
    }

    /**
     * @brief Mostra il modulo di un docente, nuovo o da modificare.
     * @param[in] esistente docente da modificare, oppure null per un nuovo docente.
     */
    private void apriModulo(Docente esistente) {
        TextField email = Moduli.campo(esistente == null ? null : esistente.getEmail(), "nome.cognome@unisa.it");
        TextField nome = Moduli.campo(esistente == null ? null : esistente.getNome(), "Nome");
        TextField cognome = Moduli.campo(esistente == null ? null : esistente.getCognome(), "Cognome");
        email.setPrefColumnCount(22);
        email.setDisable(esistente != null); // l'e-mail identifica il docente e non si modifica

        Map<String, Node> campi = new LinkedHashMap<>();
        campi.put("email", email);
        campi.put("nome", nome);
        campi.put("cognome", cognome);
        GridPane g = Moduli.griglia();
        Moduli.riga(g, 0, "E-mail", email);
        Moduli.riga(g, 1, "Nome", nome);
        Moduli.riga(g, 2, "Cognome", cognome);
        Label errore = Moduli.etichettaErrore();
        g.add(errore, 0, 3, 2, 1);

        Moduli.apriModulo(esistente == null ? "Nuovo docente" : "Modifica docente", g, campi, errore, () -> {
            Docente d = new Docente(email.getText(), nome.getText(), cognome.getText());
            if (esistente == null) {
                docenteService.aggiungi(d);
            } else {
                docenteService.modifica(d);
            }
        });
        aggiorna();
    }

    /**
     * @brief Svuota i filtri e mostra tutti i docenti (pulsante "Mostra tutti").
     */
    @FXML
    private void azzeraFiltri() {
        filtroCognome.clear();
        filtroEmail.clear();
        onCerca();
    }

    /**
     * @brief Completa la vista dopo il caricamento di Docenti.fxml.
     *
     * Invocato da FXMLLoader quando i campi @FXML sono già stati iniettati: configura
     * le colonne, il doppio clic sulle righe e l'abilitazione dei pulsanti.
     */
    @FXML
    private void initialize() {
        Moduli.valori(colonnaCognome, d -> d.getCognome());
        Moduli.valori(colonnaNome, d -> d.getNome());
        Moduli.valori(colonnaEmail, d -> d.getEmail());
        tabella.setRowFactory(t -> {
            TableRow<Docente> r = new TableRow<>();
            r.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !r.isEmpty()) {
                    onModifica();
                }
            });
            return r;
        });

        modifica.disableProperty().bind(tabella.getSelectionModel().selectedItemProperty().isNull());
        elimina.disableProperty().bind(tabella.getSelectionModel().selectedItemProperty().isNull());
    }
}
